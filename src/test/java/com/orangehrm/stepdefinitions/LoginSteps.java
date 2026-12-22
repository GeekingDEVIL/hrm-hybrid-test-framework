package com.orangehrm.stepdefinitions;

import com.orangehrm.config.ConfigReader;
import com.orangehrm.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.List;

public class LoginSteps {

    private final TestContext context;

    public LoginSteps(TestContext context) {
        this.context = context;
    }

    @Given("the user is on the OrangeHRM login page")
    public void theUserIsOnTheLoginPage() {
        context.loginPage().openLoginPage();
    }

    @When("the user logs in with valid admin credentials")
    public void theUserLogsInWithValidAdminCredentials() {
        context.loginPage().loginAs(ConfigReader.adminUsername(), ConfigReader.adminPassword());
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsInWith(String username, String password) {
        context.loginPage().loginAs(username, password);
    }

    @When("the user submits the login form without credentials")
    public void theUserSubmitsTheLoginFormWithoutCredentials() {
        context.loginPage().submitEmptyForm();
    }

    @When("the user logs out")
    public void theUserLogsOut() {
        context.dashboardPage().logout();
    }

    @Then("the error alert {string} should be displayed")
    public void theErrorAlertShouldBeDisplayed(String expected) {
        Assert.assertEquals(context.loginPage().getErrorAlertText(), expected, "Login error alert");
    }

    @Then("the {string} validation message should be shown for {int} fields")
    public void theValidationMessageShouldBeShownForFields(String message, int count) {
        List<String> messages = context.loginPage().getFieldValidationMessages();
        Assert.assertEquals(messages.size(), count, "Number of validation messages: " + messages);
        messages.forEach(m -> Assert.assertEquals(m, message, "Validation message"));
    }

    @Then("the login page should be displayed")
    public void theLoginPageShouldBeDisplayed() {
        Assert.assertTrue(context.loginPage().isLoginPageDisplayed(), "Login page should be displayed");
    }
}
