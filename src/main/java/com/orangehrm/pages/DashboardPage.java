package com.orangehrm.pages;

import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class DashboardPage extends BasePage {

    private static final By WIDGET_NAMES = By.cssSelector(".orangehrm-dashboard-widget-name p");
    private static final By USER_DROPDOWN = By.cssSelector(".oxd-userdropdown-tab");
    private static final By USER_DROPDOWN_NAME = By.cssSelector("p.oxd-userdropdown-name");
    private static final By LOGOUT_LINK = By.xpath("//a[@role='menuitem' and normalize-space()='Logout']");
    private static final By MENU_SEARCH = By.cssSelector(".oxd-main-menu-search input");
    private static final By MENU_ITEMS = By.cssSelector("a.oxd-main-menu-item span");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    @Step("Wait for the dashboard to load")
    public DashboardPage waitForDashboard() {
        WaitUtils.urlContains(driver, "/dashboard");
        find(TOPBAR_MODULE_TITLE);
        return this;
    }

    public boolean isDashboardDisplayed() {
        return getCurrentUrl().contains("/dashboard") && "Dashboard".equals(getModuleTitle());
    }

    @Step("Read dashboard widget names")
    public List<String> getWidgetNames() {
        WaitUtils.loaderGone(driver);
        return findAll(WIDGET_NAMES).stream().map(WebElement::getText).map(String::trim).toList();
    }

    @Step("Read the logged-in user's display name")
    public String getLoggedInUserName() {
        return textOf(USER_DROPDOWN_NAME);
    }

    @Step("Open the '{moduleName}' module from the side menu")
    public void openModule(String moduleName) {
        By item = By.xpath("//a[contains(@class,'oxd-main-menu-item')]//span[normalize-space()='" + moduleName + "']");
        click(item);
        WaitUtils.loaderGone(driver);
    }

    @Step("Search the main menu for '{query}'")
    public void searchMenu(String query) {
        type(MENU_SEARCH, query);
    }

    @Step("Read the visible main menu items")
    public List<String> getVisibleMenuItems() {
        return driver.findElements(MENU_ITEMS).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }

    @Step("Log out")
    public void logout() {
        click(USER_DROPDOWN);
        click(LOGOUT_LINK);
    }
}
