package com.orangehrm.driver;

import com.orangehrm.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

/**
 * Thread-safe WebDriver factory. One driver per scenario thread so scenarios
 * can run in parallel through the TestNG data provider.
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver has not been initialised for this thread. Is the scenario tagged @ui or @hybrid?");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void initDriver() {
        if (DRIVER.get() != null) {
            return;
        }
        String browser = ConfigReader.getOrDefault("browser", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(ConfigReader.getOrDefault("headless", "true"));
        String remoteUrl = ConfigReader.getOrDefault("remote.url", "");

        AbstractDriverOptions<?> options = buildOptions(browser, headless);
        WebDriver driver = remoteUrl.isBlank() ? createLocal(browser, options) : createRemote(remoteUrl, options);

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Integer.parseInt(ConfigReader.getOrDefault("page.load.timeout", "60"))));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
        if (!headless) {
            driver.manage().window().maximize();
        }
        DRIVER.set(driver);
        LOG.info("Started {} driver (headless={}, remote={})", browser, headless, !remoteUrl.isBlank());
    }

    private static AbstractDriverOptions<?> buildOptions(String browser, boolean headless) {
        switch (browser) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                options.addArguments("--width=1920", "--height=1080");
                return options;
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--window-size=1920,1080");
                return options;
            }
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--window-size=1920,1080", "--disable-gpu", "--no-sandbox",
                        "--disable-dev-shm-usage", "--disable-notifications", "--disable-infobars");
                if (headless) {
                    options.addArguments("--headless=new");
                }
                String binary = ConfigReader.getOrDefault("chrome.binary", "");
                if (!binary.isBlank()) {
                    options.setBinary(binary);
                }
                proxyServer().ifPresent(proxy -> options.addArguments("--proxy-server=" + proxy));
                return options;
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
    }

    /** Corporate / CI egress proxy taken from HTTPS_PROXY or HTTP_PROXY, if set. */
    private static java.util.Optional<String> proxyServer() {
        String proxy = System.getenv("HTTPS_PROXY");
        if (proxy == null || proxy.isBlank()) {
            proxy = System.getenv("HTTP_PROXY");
        }
        return proxy == null || proxy.isBlank() ? java.util.Optional.empty() : java.util.Optional.of(proxy.trim());
    }

    private static WebDriver createLocal(String browser, AbstractDriverOptions<?> options) {
        // Selenium Manager (bundled with Selenium 4.6+) resolves the matching driver binary automatically.
        return switch (browser) {
            case "firefox" -> new FirefoxDriver((FirefoxOptions) options);
            case "edge" -> new EdgeDriver((EdgeOptions) options);
            default -> new ChromeDriver((ChromeOptions) options);
        };
    }

    private static WebDriver createRemote(String remoteUrl, AbstractDriverOptions<?> options) {
        try {
            return new RemoteWebDriver(URI.create(remoteUrl).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid remote.url: " + remoteUrl, e);
        }
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
                LOG.info("Driver closed");
            } finally {
                DRIVER.remove();
            }
        }
    }
}
