package com.orangehrm.stepdefinitions;

import com.orangehrm.api.models.EmployeeRequest;
import com.orangehrm.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.List;

public class PimSteps {

    private final TestContext context;

    public PimSteps(TestContext context) {
        this.context = context;
    }

    @Given("the user opens the PIM employee list")
    public void theUserOpensThePimEmployeeList() {
        context.pimPage().openEmployeeList();
    }

    @When("the user adds a new employee with generated details")
    public void theUserAddsANewEmployeeWithGeneratedDetails() {
        EmployeeRequest employee = EmployeeRequest.random();
        context.setEmployee(employee);
        context.pimPage().clickAdd()
                .fillEmployeeForm(employee.firstName(), employee.middleName(), employee.lastName(), employee.employeeId())
                .save();
    }

    @Then("the personal details page should show the new employee's name")
    public void thePersonalDetailsPageShouldShowTheNewEmployeesName() {
        String header = context.pimPage().getPersonalDetailsHeaderName();
        Assert.assertEquals(header, context.employee().fullName(), "Employee name on personal details page");
    }

    @When("the user searches the employee list by employee id {string}")
    public void theUserSearchesTheEmployeeListByEmployeeId(String employeeId) {
        context.pimPage().searchByEmployeeId(employeeId);
    }

    @When("the user searches the employee list by the created employee's id")
    public void theUserSearchesTheEmployeeListByTheCreatedEmployeesId() {
        context.pimPage().searchByEmployeeId(context.employee().employeeId());
    }

    @Then("the employee list should show {string}")
    public void theEmployeeListShouldShow(String expectedLabel) {
        Assert.assertEquals(context.pimPage().getRecordsFoundText(), expectedLabel, "Records label");
    }

    @Then("the employee list should show exactly {int} record(s)")
    public void theEmployeeListShouldShowExactlyRecords(int expected) {
        Assert.assertEquals(context.pimPage().getRecordsFoundCount(), expected, "Records found");
    }

    @Then("the employee list should contain the created employee's first and last name")
    public void theEmployeeListShouldContainTheCreatedEmployee() {
        List<List<String>> rows = context.pimPage().getTableRows();
        EmployeeRequest employee = context.employee();
        boolean present = rows.stream().anyMatch(cells ->
                cells.stream().anyMatch(c -> c.contains(employee.firstName()))
                        && cells.stream().anyMatch(c -> c.contains(employee.lastName())));
        Assert.assertTrue(present, "Employee " + employee.fullName() + " not found in rows " + rows);
    }
}
