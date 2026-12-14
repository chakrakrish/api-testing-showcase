package io.github.chakrakrish.conduit.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;

import io.github.chakrakrish.conduit.Config;
import io.github.chakrakrish.conduit.api.ConduitClient;
import io.github.chakrakrish.conduit.model.Login;
import io.github.chakrakrish.conduit.model.NewUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Users and authentication")
class UsersApiTest {

    private final ConduitClient api = new ConduitClient();

    @Test
    @DisplayName("API-U01 Registering returns a token and matches the user schema")
    void registerReturnsTokenAndProfile() {
        NewUser user = NewUser.unique(Config.PASSWORD);
        api.register(user).then()
                .statusCode(anyOf(is(200), is(201)))
                .body(matchesJsonSchemaInClasspath("schemas/user.json"))
                .body("user.username", equalTo(user.username()))
                .body("user.email", equalTo(user.email()));
    }

    @Test
    @DisplayName("API-U02 An email already in use is rejected with 422")
    void duplicateEmailIsRejected() {
        NewUser first = NewUser.unique(Config.PASSWORD);
        api.registerAndGetToken(first);
        api.register(first.withEmail(first.email())).then()
                .statusCode(422)
                .body("errors", hasKey("email"));
    }

    @Test
    @DisplayName("API-U03 Valid credentials log in")
    void loginWithValidCredentials() {
        NewUser user = NewUser.unique(Config.PASSWORD);
        api.registerAndGetToken(user);
        api.login(new Login(user.email(), user.password())).then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/user.json"));
    }

    @Test
    @DisplayName("API-U04 A wrong password is refused")
    void loginWithWrongPasswordFails() {
        NewUser user = NewUser.unique(Config.PASSWORD);
        api.registerAndGetToken(user);
        api.login(new Login(user.email(), user.password() + "-wrong")).then()
                .statusCode(anyOf(is(401), is(403), is(422)));
    }

    @Test
    @DisplayName("API-U05 The current-user endpoint needs a valid token")
    void currentUserNeedsToken() {
        NewUser user = NewUser.unique(Config.PASSWORD);
        String token = api.registerAndGetToken(user);
        api.currentUser(token).then().statusCode(200).body("user.username", equalTo(user.username()));
        api.currentUser(null).then().statusCode(401);
        api.currentUser("not-a-real-token").then().statusCode(401);
    }
}
