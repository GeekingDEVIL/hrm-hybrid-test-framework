package com.orangehrm.context;

import com.orangehrm.api.ApiClient;
import com.orangehrm.api.EmployeeService;
import com.orangehrm.api.UserService;
import com.orangehrm.api.models.EmployeeRequest;
import com.orangehrm.driver.DriverFactory;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.PimPage;
import io.restassured.response.Response;
import org.openqa.selenium.WebDriver;

import java.util.ArrayList;
import java.util.List;

/**
 * Scenario-scoped state shared between step definition classes.
 * PicoContainer creates one instance per scenario and injects it into every step class.
 */
public class TestContext {

    private final ApiClient apiClient = new ApiClient();
    private final EmployeeService employeeService = new EmployeeService(apiClient);
    private final UserService userService = new UserService(apiClient);

    private Response lastResponse;
    private EmployeeRequest employee;
    private Integer employeeEmpNumber;
    private final List<Integer> createdEmpNumbers = new ArrayList<>();

    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private PimPage pimPage;

    public ApiClient api() {
        return apiClient;
    }

    public EmployeeService employees() {
        return employeeService;
    }

    public UserService users() {
        return userService;
    }

    public Response lastResponse() {
        if (lastResponse == null) {
            throw new IllegalStateException("No API response has been recorded yet in this scenario");
        }
        return lastResponse;
    }

    public void setLastResponse(Response response) {
        this.lastResponse = response;
    }

    public EmployeeRequest employee() {
        if (employee == null) {
            throw new IllegalStateException("No employee has been prepared in this scenario");
        }
        return employee;
    }

    public void setEmployee(EmployeeRequest employee) {
        this.employee = employee;
    }

    public Integer employeeEmpNumber() {
        if (employeeEmpNumber == null) {
            throw new IllegalStateException("No empNumber has been recorded in this scenario");
        }
        return employeeEmpNumber;
    }

    public void setEmployeeEmpNumber(Integer empNumber) {
        this.employeeEmpNumber = empNumber;
        if (empNumber != null) {
            createdEmpNumbers.add(empNumber);
        }
    }

    public List<Integer> createdEmpNumbers() {
        return createdEmpNumbers;
    }

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    public LoginPage loginPage() {
        if (loginPage == null) {
            loginPage = new LoginPage(driver());
        }
        return loginPage;
    }

    public DashboardPage dashboardPage() {
        if (dashboardPage == null) {
            dashboardPage = new DashboardPage(driver());
        }
        return dashboardPage;
    }

    public PimPage pimPage() {
        if (pimPage == null) {
            pimPage = new PimPage(driver());
        }
        return pimPage;
    }
}
