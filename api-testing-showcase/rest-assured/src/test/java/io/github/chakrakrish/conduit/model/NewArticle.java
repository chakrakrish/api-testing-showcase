package io.github.chakrakrish.conduit.model;

import java.util.List;
import java.util.UUID;

public record NewArticle(String title, String description, String body, List<String> tagList) {

    public static NewArticle unique() {
        String id = UUID.randomUUID().toString().substring(0, 10);
        return new NewArticle("REST Assured article " + id, "About " + id, "Body " + id, List.of("restassured", id));
    }

    public NewArticle withTitle(String newTitle) {
        return new NewArticle(newTitle, description, body, tagList);
    }
}
