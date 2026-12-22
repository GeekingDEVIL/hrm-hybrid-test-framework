package com.orangehrm.api;

import com.orangehrm.api.models.Employee;
import com.orangehrm.api.models.EmployeeRequest;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

/** Business-level wrapper over the PIM employees endpoints. */
public class EmployeeService {

    private final ApiClient client;

    public EmployeeService(ApiClient client) {
        this.client = client;
    }

    @Step("GET employee list (limit={limit}, offset={offset})")
    public Response list(int limit, int offset) {
        return client.get(Endpoints.EMPLOYEES, Map.of("limit", limit, "offset", offset,
                "includeEmployees", "onlyCurrent", "sortField", "employee.firstName", "sortOrder", "ASC"));
    }

    @Step("GET employees filtered by employeeId={employeeId}")
    public Response searchByEmployeeId(String employeeId) {
        return client.get(Endpoints.EMPLOYEES, Map.of("employeeId", employeeId, "includeEmployees", "onlyCurrent"));
    }

    @Step("POST create employee")
    public Response create(EmployeeRequest request) {
        return client.post(Endpoints.EMPLOYEES, request);
    }

    @Step("GET employee {empNumber}")
    public Response getByEmpNumber(int empNumber) {
        return client.getByPath(Endpoints.EMPLOYEE, empNumber);
    }

    @Step("PUT personal details of employee {empNumber}")
    public Response updatePersonalDetails(int empNumber, EmployeeRequest request) {
        return client.put(Endpoints.EMPLOYEE_PERSONAL_DETAILS, request, empNumber);
    }

    @Step("DELETE employees {empNumbers}")
    public Response delete(List<Integer> empNumbers) {
        return client.delete(Endpoints.EMPLOYEES, Map.of("ids", empNumbers));
    }

    public Employee toEmployee(Response response) {
        return response.jsonPath().getObject("data", Employee.class);
    }
}
