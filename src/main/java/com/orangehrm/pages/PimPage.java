package com.orangehrm.pages;

import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** PIM module: employee list, employee search and the Add Employee form. */
public class PimPage extends BasePage {

    public static final String EMPLOYEE_LIST_PATH = "/web/index.php/pim/viewEmployeeList";

    private static final By ADD_BUTTON = By.xpath("//button[normalize-space()='Add']");
    private static final By FIRST_NAME = By.name("firstName");
    private static final By MIDDLE_NAME = By.name("middleName");
    private static final By LAST_NAME = By.name("lastName");
    private static final By EMPLOYEE_ID_INPUT = By.xpath("//label[normalize-space()='Employee Id']/../following-sibling::div//input");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");
    private static final By PERSONAL_DETAILS_HEADER = By.cssSelector(".orangehrm-edit-employee-name h6");

    private static final By SEARCH_EMPLOYEE_NAME = By.xpath("//label[normalize-space()='Employee Name']/../following-sibling::div//input");
    private static final By SEARCH_EMPLOYEE_ID = By.xpath("//label[normalize-space()='Employee Id']/../following-sibling::div//input");
    private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");
    private static final By RESET_BUTTON = By.xpath("//button[normalize-space()='Reset']");
    private static final By RECORDS_FOUND_LABEL = By.cssSelector(".orangehrm-horizontal-padding span.oxd-text--span");
    private static final By TABLE_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card");
    private static final By TABLE_CELLS = By.cssSelector(".oxd-table-cell");

    public PimPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the PIM employee list")
    public PimPage openEmployeeList() {
        open(EMPLOYEE_LIST_PATH);
        WaitUtils.loaderGone(driver);
        find(ADD_BUTTON);
        return this;
    }

    @Step("Click Add employee")
    public PimPage clickAdd() {
        click(ADD_BUTTON);
        WaitUtils.loaderGone(driver);
        find(FIRST_NAME);
        return this;
    }

    @Step("Fill the Add Employee form: {firstName} {lastName} ({employeeId})")
    public PimPage fillEmployeeForm(String firstName, String middleName, String lastName, String employeeId) {
        type(FIRST_NAME, firstName);
        if (middleName != null && !middleName.isBlank()) {
            type(MIDDLE_NAME, middleName);
        }
        type(LAST_NAME, lastName);
        type(EMPLOYEE_ID_INPUT, employeeId);
        return this;
    }

    @Step("Save the employee")
    public PimPage save() {
        click(SAVE_BUTTON);
        WaitUtils.urlContains(driver, "/pim/viewPersonalDetails");
        WaitUtils.loaderGone(driver);
        return this;
    }

    @Step("Read the employee name shown on the personal details page")
    public String getPersonalDetailsHeaderName() {
        return WaitUtils.until(driver, d -> {
            WebElement header = d.findElement(PERSONAL_DETAILS_HEADER);
            String text = header.getText().trim();
            return text.isEmpty() ? null : text;
        });
    }

    @Step("Search employees by id '{employeeId}'")
    public PimPage searchByEmployeeId(String employeeId) {
        WaitUtils.loaderGone(driver);
        type(SEARCH_EMPLOYEE_ID, employeeId);
        click(SEARCH_BUTTON);
        WaitUtils.loaderGone(driver);
        return this;
    }

    @Step("Search employees by name '{name}'")
    public PimPage searchByEmployeeName(String name) {
        WaitUtils.loaderGone(driver);
        type(SEARCH_EMPLOYEE_NAME, name);
        click(SEARCH_BUTTON);
        WaitUtils.loaderGone(driver);
        return this;
    }

    @Step("Read the 'Records Found' label")
    public String getRecordsFoundText() {
        return WaitUtils.until(driver, ExpectedConditions.visibilityOfElementLocated(RECORDS_FOUND_LABEL)).getText().trim();
    }

    /** Number of records announced by the "(n) Record(s) Found" label; 0 when "No Records Found". */
    public int getRecordsFoundCount() {
        String label = getRecordsFoundText();
        if (label.toLowerCase().startsWith("no ")) {
            return 0;
        }
        return Integer.parseInt(label.replaceAll("\\D+", ""));
    }

    @Step("Read the employee table rows")
    public List<List<String>> getTableRows() {
        return driver.findElements(TABLE_ROWS).stream()
                .map(row -> row.findElements(TABLE_CELLS).stream().map(WebElement::getText).map(String::trim).toList())
                .toList();
    }

    public void resetSearch() {
        click(RESET_BUTTON);
        WaitUtils.loaderGone(driver);
    }
}
