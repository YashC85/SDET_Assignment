package com.sdet.api.tests;

import com.sdet.api.models.Post;
import com.sdet.utils.CsvDataReader;
import io.restassured.http.ContentType;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

/**
 * 5 tests covering every HTTP method: GET (list), GET (single + schema),
 * POST (data-driven), PUT (full update), DELETE.
 */
public class PostsApiTest extends BaseApiTest {

    private static final String POSTS_ENDPOINT = "/posts";

    // 1. GET /posts 

    @Test(description = "GET /posts → 200, 100 items, JSON content-type, response within 3 s")
    public void getAllPosts_returns200_withFullListAndHeaders() {
        givenJsonRequest()
            .when().get(POSTS_ENDPOINT)
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .header("Content-Type", containsString("application/json"))
                .body("$", hasSize(100))
                .time(lessThan(3000L));
    }

    // 2. GET /posts/{id}

    @Test(description = "GET /posts/1 → 200, correct fields and valid JSON schema; GET /posts/99999 → 404")
    public void getSinglePost_returns200_andInvalidIdReturns404() {
        // valid id
        givenJsonRequest()
            .when().get(POSTS_ENDPOINT + "/1")
            .then()
                .statusCode(200)
                .body("id",     equalTo(1))
                .body("userId", equalTo(1))
                .body("title",  not(emptyOrNullString()))
                .body("body",   not(emptyOrNullString()))
                .body(matchesJsonSchemaInClasspath("testdata/post_schema.json"));

        // non-existent id
        givenJsonRequest()
            .when().get(POSTS_ENDPOINT + "/99999")
            .then()
                .statusCode(404);
    }

    // 3. POST /posts (data-driven via CSV) 

    @Test(dataProvider = "postData",
          description = "POST /posts → 201, echoes back userId/title/body from CSV payload")
    public void createPost_dataDriven_returns201(String userId, String title, String body) {
        Post post = new Post(Integer.parseInt(userId), title, body);

        givenJsonRequest()
                .body(post)
            .when().post(POSTS_ENDPOINT)
            .then()
                .statusCode(201)
                .body("userId", equalTo(Integer.parseInt(userId)))
                .body("title",  equalTo(title))
                .body("body",   equalTo(body))
                .body("id",     notNullValue());
    }

    // 4. PUT /posts/{id} 

    @Test(description = "PUT /posts/1 → 200, fully replaces title and body, echoes correct id")
    public void updatePost_withPut_returns200AndUpdatedFields() {
        Post updated = new Post(1, "Updated Title via PUT", "Updated body via PUT");
        updated.setId(1);

        givenJsonRequest()
                .body(updated)
            .when().put(POSTS_ENDPOINT + "/1")
            .then()
                .statusCode(200)
                .body("id",    equalTo(1))
                .body("title", equalTo("Updated Title via PUT"))
                .body("body",  equalTo("Updated body via PUT"));
    }

    // 5. DELETE /posts/{id}

    @Test(description = "DELETE /posts/1 → 200 (simulated deletion confirmed)")
    public void deletePost_returns200() {
        givenJsonRequest()
            .when().delete(POSTS_ENDPOINT + "/1")
            .then()
                .statusCode(200);
    }

    // Data provider

    @DataProvider(name = "postData")
    public static Object[][] postData() {
        return CsvDataReader.readCsv("src/test/resources/testdata/posts_data.csv");
    }
}
