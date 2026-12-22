package com.orangehrm.api.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.orangehrm.utils.DataGenerator;

/** Request body for POST /pim/employees and PUT /pim/employees/{empNumber}/personal-details. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record EmployeeRequest(String firstName, String middleName, String lastName, String employeeId) {

    public static EmployeeRequest random() {
        return new EmployeeRequest(DataGenerator.firstName(), "", DataGenerator.lastName(), DataGenerator.employeeId());
    }

    public EmployeeRequest withLastName(String newLastName) {
        return new EmployeeRequest(firstName, middleName, newLastName, employeeId);
    }

    public EmployeeRequest withFirstName(String newFirstName) {
        return new EmployeeRequest(newFirstName, middleName, lastName, employeeId);
    }

    public String fullName() {
        return (firstName + " " + lastName).trim();
    }
}
