package com.sdet.api.tests;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

public abstract class BaseApiTest {

    protected static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    /** Thread-local spec so parallel test threads don't share mutable state. */
    private static final ThreadLocal<RequestSpecification> requestSpec = new ThreadLocal<>();

    @BeforeClass
    public void setupBaseUri() {
        // Do NOT set RestAssured.baseURI (static, not thread-safe).
        // Build a per-thread spec instead and add logging filters.
        requestSpec.set(new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build());
    }

    protected RequestSpecification givenJsonRequest() {
        return RestAssured.given(requestSpec.get())
                .contentType("application/json")
                .accept("application/json");
    }
}
