package com.hcltraining;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.*;

// Jackson assigns only supplied fields. Explicit null is invalid.
public class StudentPatch {
    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?s).*\\S.*")
    private String name;

    @JsonSetter(nulls = Nulls.FAIL)
    @Email
    @Size(min = 1)
    private String email;

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    @AssertTrue(message = "requires a name or email")
    public boolean isUpdatePresent() {
        return name != null || email != null;
    }
}
