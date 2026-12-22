package com.orangehrm.stepdefinitions;

import com.orangehrm.context.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.List;

public class DashboardSteps {

    private final TestContext context;

    public DashboardSteps(TestContext context) {
        this.context = context;
    }

    @Then("the dashboard should be displayed")
    public void theDashboardShouldBeDisplayed() {
        context.dashboardPage().waitForDashboard();
        Assert.assertTrue(context.dashboardPage().isDashboardDisplayed(), "Dashboard should be displayed");
    }

    @Then("the top bar should show the module {string}")
    public void theTopBarShouldShowTheModule(String module) {
        Assert.assertEquals(context.dashboardPage().getModuleTitle(), module, "Top bar module title");
    }

    @Then("the following widgets should be visible on the dashboard:")
    public void theFollowingWidgetsShouldBeVisible(List<String> expectedWidgets) {
        List<String> actual = context.dashboardPage().getWidgetNames();
        for (String widget : expectedWidgets) {
            Assert.assertTrue(actual.contains(widget), "Widget '" + widget + "' missing. Visible widgets: " + actual);
        }
    }

    @When("the user opens the {string} module from the side menu")
    public void theUserOpensTheModuleFromTheSideMenu(String module) {
        context.dashboardPage().openModule(module);
    }

    @When("the user searches the side menu for {string}")
    public void theUserSearchesTheSideMenuFor(String query) {
        context.dashboardPage().searchMenu(query);
    }

    @Then("every visible menu item should contain {string}")
    public void everyVisibleMenuItemShouldContain(String fragment) {
        List<String> items = context.dashboardPage().getVisibleMenuItems();
        Assert.assertFalse(items.isEmpty(), "Menu search returned no items");
        for (String item : items) {
            Assert.assertTrue(item.toLowerCase().contains(fragment.toLowerCase()),
                    "Menu item '" + item + "' does not contain '" + fragment + "'");
        }
    }
}
