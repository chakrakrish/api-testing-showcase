package io.github.chakrakrish.conduit.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

import io.github.chakrakrish.conduit.Config;
import io.github.chakrakrish.conduit.api.ConduitClient;
import io.github.chakrakrish.conduit.model.NewArticle;
import io.github.chakrakrish.conduit.model.NewUser;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Articles")
class ArticlesApiTest {

    private final ConduitClient api = new ConduitClient();
    private String token;
    private String slug;

    @BeforeEach
    void createAuthorAndArticle() {
        token = api.registerAndGetToken(NewUser.unique(Config.PASSWORD));
        slug = api.createArticle(token, NewArticle.unique()).then()
                .statusCode(anyOf(is(200), is(201)))
                .extract().path("article.slug");
    }

    @AfterEach
    void cleanUp() {
        if (slug != null) api.deleteArticle(token, slug); // 404 here means the test already deleted it
    }

    @Test
    @DisplayName("API-A01 A created article returns every field and matches the schema")
    void createArticleReturnsAllFields() {
        NewArticle article = NewArticle.unique();
        String created = api.createArticle(token, article).then()
                .statusCode(anyOf(is(200), is(201)))
                .body(matchesJsonSchemaInClasspath("schemas/article.json"))
                .body("article.title", equalTo(article.title()))
                .body("article.body", equalTo(article.body()))
                .body("article.tagList", containsInAnyOrder(article.tagList().toArray()))
                .extract().path("article.slug");
        api.deleteArticle(token, created);
    }

    @Test
    @DisplayName("API-A02 Creating an article without a token is refused with 401")
    void createWithoutTokenIs401() {
        api.createArticle(null, NewArticle.unique()).then().statusCode(401);
    }

    @ParameterizedTest(name = "API-A03 An empty {0} is rejected with 422")
    @ValueSource(strings = {"title", "description", "body"})
    void requiredFieldsAreValidated(String field) {
        NewArticle a = NewArticle.unique();
        NewArticle invalid = switch (field) {
            case "title" -> a.withTitle("");
            case "description" -> new NewArticle(a.title(), "", a.body(), a.tagList());
            default -> new NewArticle(a.title(), a.description(), "", a.tagList());
        };
        api.createArticle(token, invalid).then().statusCode(422);
    }

    @Test
    @DisplayName("API-A05 The author can update the body")
    void authorCanUpdate() {
        api.updateArticle(token, slug, Map.of("body", "Updated by REST Assured")).then()
                .statusCode(200)
                .body("article.body", equalTo("Updated by REST Assured"));
    }

    @Test
    @DisplayName("API-A09 Another user cannot update or delete the article")
    void otherUserIsForbidden() {
        String other = api.registerAndGetToken(NewUser.unique(Config.PASSWORD));
        // 401/403 on a shared backend; 404 on the hosted demo, where accounts cannot see each other's data
        api.updateArticle(other, slug, Map.of("body", "Hijacked")).then().statusCode(anyOf(is(401), is(403), is(404)));
        api.deleteArticle(other, slug).then().statusCode(anyOf(is(401), is(403), is(404)));
        // Whatever the status, the author's article must be unchanged and still there
        api.getArticle(token, slug).then().statusCode(200).body("article.body", not(equalTo("Hijacked")));
    }

    @Test
    @DisplayName("API-A08 A deleted article returns 404")
    void deletedArticleIsGone() {
        api.deleteArticle(token, slug).then().statusCode(anyOf(is(200), is(204)));
        api.getArticle(token, slug).then().statusCode(404);
        slug = null;
    }
}
