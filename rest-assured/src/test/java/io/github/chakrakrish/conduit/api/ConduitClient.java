package io.github.chakrakrish.conduit.api;

import static io.restassured.RestAssured.given;

import io.github.chakrakrish.conduit.Config;
import io.github.chakrakrish.conduit.model.Envelope;
import io.github.chakrakrish.conduit.model.Login;
import io.github.chakrakrish.conduit.model.NewArticle;
import io.github.chakrakrish.conduit.model.NewUser;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/** One method per endpoint. Tests read as steps; the HTTP details live here. */
public class ConduitClient {

    private final RequestSpecification base = new RequestSpecBuilder()
            .setBaseUri(Config.API_URL)
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .log(LogDetail.METHOD)
            .log(LogDetail.URI)
            .build();

    private RequestSpecification as(String token) {
        RequestSpecification spec = given().spec(base);
        return token == null ? spec : spec.header("Authorization", "Token " + token);
    }

    public Response register(NewUser user) {
        return as(null).body(Envelope.of("user", user)).post("/users");
    }

    public Response login(Login login) {
        return as(null).body(Envelope.of("user", login)).post("/users/login");
    }

    public Response currentUser(String token) {
        return as(token).get("/user");
    }

    /** Registers a fresh user and returns its JWT. */
    public String registerAndGetToken(NewUser user) {
        return register(user).then().statusCode(org.hamcrest.Matchers.anyOf(
                org.hamcrest.Matchers.is(200), org.hamcrest.Matchers.is(201)))
                .extract().path("user.token");
    }

    public Response createArticle(String token, NewArticle article) {
        return as(token).body(Envelope.of("article", article)).post("/articles");
    }

    /** The hosted demo isolates accounts, so reads send the reader's token. */
    public Response getArticle(String token, String slug) {
        return as(token).get("/articles/{slug}", slug);
    }

    public Response updateArticle(String token, String slug, Map<String, Object> fields) {
        return as(token).body(Envelope.of("article", fields)).put("/articles/{slug}", slug);
    }

    public Response deleteArticle(String token, String slug) {
        return as(token).delete("/articles/{slug}", slug);
    }
}
