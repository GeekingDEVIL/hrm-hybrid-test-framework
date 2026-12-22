package com.orangehrm.pages;

import com.orangehrm.config.ConfigReader;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Common page behaviour. Every page object extends this class and never talks to the driver directly. */
public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final WebDriver driver;

    // Shared OrangeHRM 5 locators
    protected static final By TOPBAR_MODULE_TITLE = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");
    protected static final By TOAST_MESSAGE = By.cssSelector(".oxd-toast-content .oxd-text--toast-message");
    protected static final By TOAST_TITLE = By.cssSelector(".oxd-toast-content .oxd-text--toast-title");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected void open(String path) {
        String url = ConfigReader.baseUrl() + path;
        log.info("Opening {}", url);
        driver.get(url);
    }

    protected WebElement find(By locator) {
        return WaitUtils.visible(driver, locator);
    }

    protected List<WebElement> findAll(By locator) {
        return WaitUtils.allVisible(driver, locator);
    }

    protected void click(By locator) {
        WaitUtils.clickable(driver, locator).click();
    }

    /**
     * Types into a field and verifies the value stuck. OrangeHRM forms show a loader
     * ({@code .oxd-form-loader}) shortly after they render and re-render when it finishes,
     * which wipes anything typed in between, so the input is re-checked and retried.
     */
    protected void type(By locator, String text) {
        final int attempts = 3;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                WaitUtils.loaderGone(driver);
                WebElement element = find(locator);
                element.click();
                element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
                element.sendKeys(text);
                WaitUtils.loaderGone(driver);
                if (text.equals(find(locator).getDomProperty("value"))) {
                    return;
                }
                log.warn("Value typed into {} was reset by a form re-render, retrying ({}/{})", locator, attempt, attempts);
            } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
                log.warn("Field {} not ready ({}), retrying ({}/{})", locator, e.getClass().getSimpleName(), attempt, attempts);
            }
        }
        throw new IllegalStateException("Could not type '" + text + "' into " + locator + " after " + attempts + " attempts");
    }

    protected String textOf(By locator) {
        return find(locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return find(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    @Step("Read the module title from the top bar")
    public String getModuleTitle() {
        return textOf(TOPBAR_MODULE_TITLE);
    }

    @Step("Read toast message")
    public String getToastMessage() {
        return textOf(TOAST_MESSAGE);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
