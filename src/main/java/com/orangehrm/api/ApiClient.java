package com.orangehrm.api;

import com.orangehrm.config.ConfigReader;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.cookie.CookieFilter;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

/**
 * Rest Assured client for the OrangeHRM v2 API.
 * <p>
 * OrangeHRM authenticates API calls with the same {@code orangehrm} session cookie the
 * browser uses, so the client logs in through the web form (CSRF token + credentials)
 * and keeps the cookie jar in a {@link CookieFilter}. One instance per scenario.
 */
public class ApiClient {

    private static final Logger LOG = LogManager.getLogger(ApiClient.class);
    private static final Pattern TOKEN_PATTERN = Pattern.compile(":token=\"(?:&quot;|\\\\\")?([A-Za-z0-9._\\-]+)(?:&quot;|\\\\\")?\"");

    private final CookieFilter cookieJar = new CookieFilter();
    private boolean authenticated;

    public RequestSpecification spec() {
        return given()
                .spec(new RequestSpecBuilder()
                        .setBaseUri(ConfigReader.baseUrl())
                        .addFilter(cookieJar)
                        .addFilter(new AllureRestAssured())
                        .log(LogDetail.URI)
                        .build())
                .relaxedHTTPSValidation();
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    @Step("Authenticate API session as '{username}'")
    public boolean login(String username, String password) {
        Response loginPage = spec().get(Endpoints.LOGIN_PAGE);
        if (loginPage.statusCode() != 200) {
            throw new IllegalStateException("Login page returned HTTP " + loginPage.statusCode());
        }
        String token = extractCsrfToken(loginPage.asString());

        Response validate = spec()
                .contentType(ContentType.URLENC)
                .formParam("_token", token)
                .formParam("username", username)
                .formParam("password", password)
                .redirects().follow(false)
                .post(Endpoints.LOGIN_VALIDATE);

        String location = String.valueOf(validate.getHeader("Location"));
        authenticated = validate.statusCode() == 302 && !location.contains("/auth/login");
        LOG.info("API login as {} -> {} (redirect to {})", username, authenticated ? "success" : "failed", location);
        return authenticated;
    }

    public void loginAsAdmin() {
        if (!login(ConfigReader.adminUsername(), ConfigReader.adminPassword())) {
            throw new IllegalStateException("API login as admin failed");
        }
    }

    static String extractCsrfToken(String html) {
        Matcher matcher = TOKEN_PATTERN.matcher(html);
        if (!matcher.find()) {
            throw new IllegalStateException("CSRF token not found on login page");
        }
        return matcher.group(1);
    }

    public Response get(String path, Map<String, ?> queryParams) {
        return spec().queryParams(queryParams).get(path);
    }

    public Response get(String path) {
        return spec().get(path);
    }

    public Response getByPath(String pathTemplate, Object pathValue) {
        return spec().get(pathTemplate, pathValue);
    }

    public Response post(String path, Object body) {
        return spec().contentType(ContentType.JSON).body(body).post(path);
    }

    public Response put(String pathTemplate, Object body, Object... pathValues) {
        return spec().contentType(ContentType.JSON).body(body).put(pathTemplate, pathValues);
    }

    public Response delete(String path, Object body) {
        return spec().contentType(ContentType.JSON).body(body).delete(path);
    }
}
