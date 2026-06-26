package com.sdet.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;

import static io.restassured.RestAssured.given;

/**
 * Cucumber step definitions for the Posts API feature.
 *
 * Cucumber creates a fresh instance of this class per scenario, so the
 * instance fields (spec, response) are naturally isolated between scenarios.
 * No ThreadLocal needed here — but we also avoid touching any global
 * RestAssured statics so this class is safe when scenarios run in parallel.
 */
public class ApiPostsSteps {

    private static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    /** Per-scenario request spec — built in the Background step. */
    private RequestSpecification spec;

    /** Holds the last HTTP response within the current scenario. */
    private Response response;

    // ── Background ────────────────────────────────────────────────────────────

    @Given("the Posts API base URI is configured")
    public void the_posts_api_base_uri_is_configured() {
        spec = new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType("application/json")
                .setAccept("application/json")
                .build();
    }

    // ── When — HTTP actions ───────────────────────────────────────────────────

    @When("I send a GET request to {string}")
    public void i_send_a_get_request_to(String endpoint) {
        response = given(spec)
                .when().get(endpoint)
                .then().extract().response();
    }

    @When("I create a post with userId {int}, title {string}, and body {string}")
    public void i_create_a_post(int userId, String title, String body) {
        String payload = String.format(
                "{\"userId\":%d,\"title\":\"%s\",\"body\":\"%s\"}", userId, title, body);
        response = given(spec)
                .body(payload)
                .when().post("/posts")
                .then().extract().response();
    }

    @When("I send a PUT request to {string} with title {string} and body {string}")
    public void i_send_a_put_request(String endpoint, String title, String body) {
        String payload = String.format(
                "{\"id\":1,\"userId\":1,\"title\":\"%s\",\"body\":\"%s\"}", title, body);
        response = given(spec)
                .body(payload)
                .when().put(endpoint)
                .then().extract().response();
    }

    @When("I send a DELETE request to {string}")
    public void i_send_a_delete_request(String endpoint) {
        response = given(spec)
                .when().delete(endpoint)
                .then().extract().response();
    }

    // ── Then — assertions ─────────────────────────────────────────────────────

    @Then("the response status code should be {int}")
    public void the_response_status_code_should_be(int expected) {
        Assert.assertEquals(response.getStatusCode(), expected,
                "Expected status " + expected + " but got " + response.getStatusCode());
    }

    @Then("the response should contain exactly {int} items")
    public void the_response_should_contain_exactly_items(int count) {
        int actual = response.jsonPath().getList("$").size();
        Assert.assertEquals(actual, count, "Expected " + count + " items but got " + actual);
    }

    @Then("the response Content-Type should contain {string}")
    public void the_response_content_type_should_contain(String expected) {
        String actual = response.getHeader("Content-Type");
        Assert.assertTrue(actual != null && actual.contains(expected),
                "Content-Type was: " + actual);
    }

    @Then("the response time should be under {int} milliseconds")
    public void the_response_time_should_be_under(int ms) {
        long actual = response.getTime();
        Assert.assertTrue(actual < ms,
                "Response time " + actual + "ms exceeded threshold of " + ms + "ms");
    }

    @Then("the integer field {string} should equal {int}")
    public void the_integer_field_should_equal(String field, int expected) {
        int actual = response.jsonPath().getInt(field);
        Assert.assertEquals(actual, expected,
                "Field '" + field + "' expected " + expected + " but was " + actual);
    }

    @Then("the string field {string} should equal {string}")
    public void the_string_field_should_equal(String field, String expected) {
        String actual = response.jsonPath().getString(field);
        Assert.assertEquals(actual, expected,
                "Field '" + field + "' expected '" + expected + "' but was '" + actual + "'");
    }

    @Then("the string field {string} should not be empty")
    public void the_string_field_should_not_be_empty(String field) {
        String actual = response.jsonPath().getString(field);
        Assert.assertNotNull(actual, "Field '" + field + "' was null");
        Assert.assertFalse(actual.isEmpty(), "Field '" + field + "' was empty");
    }

    @Then("the response body should contain a non-null {string}")
    public void the_response_body_should_contain_a_non_null(String field) {
        Assert.assertNotNull(response.jsonPath().get(field),
                "Expected field '" + field + "' to be present and non-null");
    }
}
