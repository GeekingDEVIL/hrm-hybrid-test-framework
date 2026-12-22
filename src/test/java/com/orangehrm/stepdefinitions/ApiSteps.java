package com.orangehrm.stepdefinitions;

import com.orangehrm.api.models.EmployeeRequest;
import com.orangehrm.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.Arrays;
import java.util.List;

public class ApiSteps {

    private final TestContext context;

    public ApiSteps(TestContext context) {
        this.context = context;
    }

    // ---------- session ----------

    @Given("an authenticated admin API session")
    public void anAuthenticatedAdminApiSession() {
        context.api().loginAsAdmin();
    }

    @Given("no API session is established")
    public void noApiSessionIsEstablished() {
        Assert.assertFalse(context.api().isAuthenticated(), "API client should not be authenticated");
    }

    // ---------- employees ----------

    @When("the client requests the employee list with limit {int}")
    public void theClientRequestsTheEmployeeList(int limit) {
        context.setLastResponse(context.employees().list(limit, 0));
    }

    @When("the client creates an employee with generated details")
    public void theClientCreatesAnEmployeeWithGeneratedDetails() {
        createEmployee(EmployeeRequest.random());
    }

    @Given("an employee has been created through the API")
    public void anEmployeeHasBeenCreatedThroughTheApi() {
        createEmployee(EmployeeRequest.random());
        Assert.assertEquals(context.lastResponse().statusCode(), 200, "Employee creation status");
    }

    @When("the client creates an employee with an empty first name")
    public void theClientCreatesAnEmployeeWithAnEmptyFirstName() {
        context.setLastResponse(context.employees().create(EmployeeRequest.random().withFirstName("")));
    }

    private void createEmployee(EmployeeRequest request) {
        context.setEmployee(request);
        Response response = context.employees().create(request);
        context.setLastResponse(response);
        if (response.statusCode() == 200) {
            context.setEmployeeEmpNumber(response.jsonPath().getInt("data.empNumber"));
        }
    }

    @When("the client fetches the created employee by empNumber")
    public void theClientFetchesTheCreatedEmployeeByEmpNumber() {
        context.setLastResponse(context.employees().getByEmpNumber(context.employeeEmpNumber()));
    }

    @When("the client fetches the employee with empNumber {int}")
    public void theClientFetchesTheEmployeeWithEmpNumber(int empNumber) {
        context.setLastResponse(context.employees().getByEmpNumber(empNumber));
    }

    @When("the client updates the created employee's last name to {string}")
    public void theClientUpdatesTheCreatedEmployeesLastName(String lastName) {
        EmployeeRequest updated = context.employee().withLastName(lastName);
        context.setEmployee(updated);
        context.setLastResponse(context.employees().updatePersonalDetails(context.employeeEmpNumber(), updated));
    }

    @When("the client deletes the created employee")
    public void theClientDeletesTheCreatedEmployee() {
        context.setLastResponse(context.employees().delete(List.of(context.employeeEmpNumber())));
        context.createdEmpNumbers().clear();
    }

    @When("the client searches employees by the created employee's id")
    public void theClientSearchesEmployeesByTheCreatedEmployeesId() {
        context.setLastResponse(context.employees().searchByEmployeeId(context.employee().employeeId()));
    }

    // ---------- users ----------

    @When("the client requests the system user list with limit {int}")
    public void theClientRequestsTheSystemUserList(int limit) {
        context.setLastResponse(context.users().list(limit));
    }

    @Then("the response should include a user with username {string}")
    public void theResponseShouldIncludeAUserWithUsername(String username) {
        List<String> usernames = context.lastResponse().jsonPath().getList("data.userName", String.class);
        Assert.assertTrue(usernames.contains(username), "Expected user '" + username + "' in " + usernames);
    }

    // ---------- generic assertions ----------

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expected) {
        Response response = context.lastResponse();
        Assert.assertEquals(response.statusCode(), expected,
                "Unexpected status code. Body: " + abbreviate(response.asString()));
    }

    @Then("the response status code should be one of {string}")
    public void theResponseStatusCodeShouldBeOneOf(String codes) {
        List<Integer> allowed = Arrays.stream(codes.split(",")).map(String::trim).map(Integer::parseInt).toList();
        int actual = context.lastResponse().statusCode();
        Assert.assertTrue(allowed.contains(actual), "Status " + actual + " not in " + allowed);
    }

    @Then("the response should contain at most {int} employees")
    public void theResponseShouldContainAtMostEmployees(int max) {
        int size = context.lastResponse().jsonPath().getList("data").size();
        Assert.assertTrue(size <= max, "Expected at most " + max + " employees but got " + size);
    }

    @Then("the response should contain {int} employees")
    public void theResponseShouldContainEmployees(int expected) {
        int size = context.lastResponse().jsonPath().getList("data").size();
        Assert.assertEquals(size, expected, "Number of employees in response");
    }

    @Then("every employee in the response should have an {string}")
    public void everyEmployeeInTheResponseShouldHaveA(String field) {
        List<Object> values = context.lastResponse().jsonPath().getList("data." + field);
        Assert.assertFalse(values.isEmpty(), "Response contained no employees");
        Assert.assertTrue(values.stream().allMatch(v -> v != null), "Some employees are missing '" + field + "'");
    }

    @Then("the response should echo the employee's first and last name")
    public void theResponseShouldEchoTheEmployeesName() {
        EmployeeRequest employee = context.employee();
        Response response = context.lastResponse();
        Assert.assertEquals(response.jsonPath().getString("data.firstName"), employee.firstName(), "firstName");
        Assert.assertEquals(response.jsonPath().getString("data.lastName"), employee.lastName(), "lastName");
    }

    @Then("the response field {string} should be {string}")
    public void theResponseFieldShouldBe(String path, String expected) {
        Assert.assertEquals(context.lastResponse().jsonPath().getString(path), expected, "Field " + path);
    }

    @Then("the response field {string} should equal the created employee's id")
    public void theResponseFieldShouldEqualTheCreatedEmployeesId(String path) {
        Assert.assertEquals(context.lastResponse().jsonPath().getString(path), context.employee().employeeId(), "Field " + path);
    }

    @Then("the response field {string} should equal the created employee's first name")
    public void theResponseFieldShouldEqualTheCreatedEmployeesFirstName(String path) {
        Assert.assertEquals(context.lastResponse().jsonPath().getString(path), context.employee().firstName(), "Field " + path);
    }

    @Then("the response should match the JSON schema {string}")
    public void theResponseShouldMatchTheJsonSchema(String schemaFile) {
        context.lastResponse().then().assertThat()
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/" + schemaFile));
    }

    private static String abbreviate(String text) {
        return text == null ? "" : text.length() > 500 ? text.substring(0, 500) + "..." : text;
    }
}
