package com.orangehrm.pages;

import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class LoginPage extends BasePage {

    public static final String PATH = "/web/index.php/auth/login";

    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By LOGIN_TITLE = By.cssSelector("h5.orangehrm-login-title");
    private static final By INVALID_CREDENTIALS_ALERT = By.cssSelector(".oxd-alert-content-text");
    private static final By FIELD_ERRORS = By.cssSelector(".oxd-input-field-error-message");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the OrangeHRM login page")
    public LoginPage openLoginPage() {
        open(PATH);
        find(USERNAME);
        return this;
    }

    @Step("Log in with username '{username}'")
    public void loginAs(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
    }

    @Step("Submit the login form without entering credentials")
    public void submitEmptyForm() {
        click(LOGIN_BUTTON);
    }

    @Step("Read the login error alert")
    public String getErrorAlertText() {
        return textOf(INVALID_CREDENTIALS_ALERT);
    }

    @Step("Read field validation messages")
    public List<String> getFieldValidationMessages() {
        return findAll(FIELD_ERRORS).stream().map(WebElement::getText).map(String::trim).toList();
    }

    public boolean isLoginPageDisplayed() {
        WaitUtils.urlContains(driver, "/auth/login");
        return isDisplayed(LOGIN_TITLE) && isDisplayed(USERNAME);
    }
}
