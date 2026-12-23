package com.hcltraining;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

// HTTP data stays separate from persistent entities.
public final class BookDtos {
    private BookDtos() {}
    public record BookRequest(@Schema(example = "River") @NotBlank @Size(max = 200) String title,
                       @Schema(example = "Sam") @NotBlank @Size(max = 100) String author,
                       @Schema(example = "9780306406157", nullable = true, description = "Optional ISBN-10 or ISBN-13")
                       @ValidIsbn String isbn) {}
    public record BookResponse(long id, String title, String author, long authorId, @Schema(nullable = true) String isbn) {}

}
