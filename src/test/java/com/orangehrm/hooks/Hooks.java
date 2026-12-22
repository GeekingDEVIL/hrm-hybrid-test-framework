package com.orangehrm.hooks;

import com.orangehrm.config.ConfigReader;
import com.orangehrm.context.TestContext;
import com.orangehrm.driver.DriverFactory;
import com.orangehrm.utils.ScreenshotUtil;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class Hooks {

    private static final Logger LOG = LogManager.getLogger(Hooks.class);
    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    /** Writes environment.properties so the Allure report shows what was tested. */
    @BeforeAll
    public static void writeAllureEnvironment() {
        Path dir = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        Properties props = new Properties();
        props.setProperty("Application", "OrangeHRM 5 (open source demo)");
        props.setProperty("Base URL", ConfigReader.baseUrl());
        props.setProperty("Browser", ConfigReader.getOrDefault("browser", "chrome"));
        props.setProperty("Headless", ConfigReader.getOrDefault("headless", "true"));
        props.setProperty("Java", System.getProperty("java.version"));
        props.setProperty("OS", System.getProperty("os.name"));
        try {
            Files.createDirectories(dir);
            try (var out = Files.newBufferedWriter(dir.resolve("environment.properties"))) {
                props.store(out, "Allure environment");
            }
        } catch (IOException e) {
            LOG.warn("Could not write Allure environment.properties", e);
        }
    }

    @Before(value = "@ui or @hybrid", order = 0)
    public void startBrowser(Scenario scenario) {
        LOG.info("==> Scenario: {}", scenario.getName());
        DriverFactory.initDriver();
    }

    @Before(value = "not (@ui or @hybrid)", order = 0)
    public void logApiScenario(Scenario scenario) {
        LOG.info("==> Scenario: {}", scenario.getName());
    }

    @AfterStep("@ui or @hybrid")
    public void screenshotOnStepFailure(Scenario scenario) {
        if (scenario.isFailed() && DriverFactory.hasDriver()) {
            byte[] png = ScreenshotUtil.capture(DriverFactory.getDriver());
            scenario.attach(png, "image/png", "failure-" + scenario.getName());
            Allure.addAttachment("Page URL on failure", DriverFactory.getDriver().getCurrentUrl());
        }
    }

    @After(order = 10)
    public void cleanupTestData() {
        boolean cleanup = Boolean.parseBoolean(ConfigReader.getOrDefault("api.cleanup", "true"));
        if (cleanup && !context.createdEmpNumbers().isEmpty()) {
            try {
                if (!context.api().isAuthenticated()) {
                    context.api().loginAsAdmin();
                }
                context.employees().delete(context.createdEmpNumbers());
                LOG.info("Cleaned up employees {}", context.createdEmpNumbers());
            } catch (Exception e) {
                LOG.warn("Test data cleanup failed: {}", e.getMessage());
            }
        }
    }

    @After(order = 0)
    public void stopBrowser(Scenario scenario) {
        LOG.info("<== Scenario {} : {}", scenario.getName(), scenario.getStatus());
        DriverFactory.quitDriver();
    }
}
