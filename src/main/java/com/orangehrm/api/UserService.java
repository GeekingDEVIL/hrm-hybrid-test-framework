package com.orangehrm.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

/** Admin > User Management endpoints. */
public class UserService {

    private final ApiClient client;

    public UserService(ApiClient client) {
        this.client = client;
    }

    @Step("GET system users (limit={limit})")
    public Response list(int limit) {
        return client.get(Endpoints.USERS, Map.of("limit", limit, "offset", 0));
    }

    @Step("GET system users filtered by username={username}")
    public Response searchByUsername(String username) {
        return client.get(Endpoints.USERS, Map.of("username", username));
    }

    @Step("GET user {id}")
    public Response getById(int id) {
        return client.getByPath(Endpoints.USER, id);
    }
}
