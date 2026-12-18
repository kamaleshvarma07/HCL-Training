package com.hcltraining;

import jakarta.validation.constraints.*;

public record StudentRequest(@NotBlank String name, @NotBlank @Email String email) {}
