package com.orangehrm.utils;

import com.orangehrm.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Explicit-wait helpers; no implicit waits are used anywhere in the framework. */
public final class WaitUtils {

    private WaitUtils() {
    }

    private static Duration timeout() {
        return Duration.ofSeconds(Integer.parseInt(ConfigReader.getOrDefault("explicit.wait", "20")));
    }

    public static WebDriverWait waiter(WebDriver driver) {
        WebDriverWait wait = new WebDriverWait(driver, timeout());
        wait.ignoring(StaleElementReferenceException.class);
        return wait;
    }

    public static WebElement visible(WebDriver driver, By locator) {
        return waiter(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement clickable(WebDriver driver, By locator) {
        return waiter(driver).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static List<WebElement> allVisible(WebDriver driver, By locator) {
        return waiter(driver).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static boolean invisible(WebDriver driver, By locator) {
        return waiter(driver).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static boolean urlContains(WebDriver driver, String fragment) {
        return waiter(driver).until(ExpectedConditions.urlContains(fragment));
    }

    public static <T> T until(WebDriver driver, ExpectedCondition<T> condition) {
        return waiter(driver).until(condition);
    }

    /** OrangeHRM shows a full-page spinner while loading; wait for it to disappear. */
    public static void loaderGone(WebDriver driver) {
        invisible(driver, By.cssSelector(".oxd-loading-spinner"));
    }
}
