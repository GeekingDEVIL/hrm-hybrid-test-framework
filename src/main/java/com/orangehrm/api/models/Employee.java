package com.orangehrm.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Subset of the employee resource returned under {@code data} by the PIM API. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Employee(Integer empNumber, String employeeId, String firstName, String middleName, String lastName) {
}
