package com.orangehrm.api;

/** All OrangeHRM 5 routes used by the framework, relative to base.url. */
public final class Endpoints {

    private Endpoints() {
    }

    public static final String LOGIN_PAGE = "/web/index.php/auth/login";
    public static final String LOGIN_VALIDATE = "/web/index.php/auth/validate";
    public static final String DASHBOARD = "/web/index.php/dashboard/index";

    public static final String API_V2 = "/web/index.php/api/v2";

    public static final String EMPLOYEES = API_V2 + "/pim/employees";
    public static final String EMPLOYEE = EMPLOYEES + "/{empNumber}";
    public static final String EMPLOYEE_PERSONAL_DETAILS = EMPLOYEE + "/personal-details";

    public static final String USERS = API_V2 + "/admin/users";
    public static final String USER = USERS + "/{id}";

    public static final String DASHBOARD_TIME_AT_WORK = API_V2 + "/dashboard/employees/time-at-work";
}
