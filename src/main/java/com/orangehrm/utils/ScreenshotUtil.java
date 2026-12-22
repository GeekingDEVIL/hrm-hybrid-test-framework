package com.orangehrm.utils;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;

public final class ScreenshotUtil {

    private ScreenshotUtil() {
    }

    public static byte[] capture(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public static void attachToAllure(WebDriver driver, String name) {
        Allure.addAttachment(name, "image/png", new ByteArrayInputStream(capture(driver)), ".png");
    }
}
