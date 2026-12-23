package com.hcltraining;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.*;
import io.swagger.v3.oas.models.responses.ApiResponse;
import java.util.*;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BookDocumentation {
    // Springdoc reads the controller first. Add shared examples in one place.
    @Bean
    OpenApiCustomizer bookExamples() {
        return api -> {
            api.setInfo(new Info().title("Books API").version("1.0")
                    .description("Create a book first, then use its id and authorId in the other requests."));
            api.getPaths().forEach((path, item) -> item.readOperationsMap().forEach((method, operation) -> {
                if (path.startsWith("/loans")) return; // Loan operations declare their own responses.
                var responses = operation.getResponses();
                String verb = method.name();
                boolean list = path.endsWith("/books") && verb.equals("GET");
                String title = verb.equals("PATCH") ? "Sea" : "River";
                if (operation.getRequestBody() != null) {
                    var json = operation.getRequestBody().getContent().get("application/json");
                    if (verb.equals("PATCH")) {
                        json.setSchema(new ObjectSchema().minProperties(1).additionalProperties(false)
                                .addProperty("title", new StringSchema().maxLength(200))
                                .addProperty("author", new StringSchema().maxLength(100))
                                .addProperty("isbn", new StringSchema().nullable(true)));
                        json.setExample(Map.of("title", title));
                    } else {
                        json.setExample(Map.of("title", title, "author", "Sam", "isbn", "9780306406157"));
                    }
                    responses.addApiResponse("415", new ApiResponse().description("Use Content-Type application/json."));
                }

                // DELETE has a path example but deliberately returns no content.
                if (verb.equals("DELETE")) {
                    responses.get("204").setContent(null);
                } else {
                    var success = responses.get(verb.equals("POST") ? "201" : "200");
                    success.setContent(bookContent(title, list));
                }
                responses.addApiResponse("406", new ApiResponse().description("Request JSON or XML in Accept."));
                if (path.contains("{id}") || operation.getRequestBody() != null || list) {
                    responses.addApiResponse("400", problem(path, 400, operation.getRequestBody() != null));
                }
                if (path.contains("{id}")) {
                    responses.addApiResponse("404", problem(path, 404, false));
                }
            }));
        };
    }

    // The XML converter wraps collections in a books element.
    private Content bookContent(String title, boolean list) {
        var book = Map.of("id", 1, "title", title, "author", "Sam", "authorId", 1, "isbn", "9780306406157");
        String xml = "<book><id>1</id><title>" + title + "</title><author>Sam</author>"
                + "<authorId>1</authorId><isbn>9780306406157</isbn></book>";
        var schema = new Schema<>().$ref("#/components/schemas/BookResponse");
        return new Content()
                .addMediaType("application/json", new MediaType()
                        .schema(list ? new ArraySchema().items(schema) : schema)
                        .example(list ? List.of(book) : book))
                .addMediaType("application/xml", new MediaType().schema(new StringSchema())
                        .example(list ? "<books>" + xml + "</books>" : xml));
    }

    private ApiResponse problem(String path, int status, boolean hasBody) {
        var example = new LinkedHashMap<String, Object>();
        example.put("type", "about:blank");
        example.put("title", status == 400 ? "Bad Request" : "Not Found");
        example.put("status", status);
        example.put("instance", path.replace("{id}", status == 404 ? "999" : hasBody ? "1" : "abc"));
        if (status == 400) {
            example.put("detail", "Check the fields listed in errors.");
            example.put("errors", List.of(path.equals("/books") && !hasBody
                    ? Map.of("field", "sort", "message", "Use id or title")
                    : hasBody
                    ? Map.of("field", "title", "message", "must not be blank")
                    : Map.of("field", "id", "message", "must be a whole number")));
        } else {
            example.put("detail", "Resource not found.");
        }
        return new ApiResponse().description(status == 400 ? "Invalid input" : "Unknown ID")
                .content(new Content().addMediaType("application/problem+json",
                        new MediaType().schema(new ObjectSchema()).example(example)));
    }
}
