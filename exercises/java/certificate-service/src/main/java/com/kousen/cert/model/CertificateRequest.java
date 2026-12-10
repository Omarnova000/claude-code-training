package com.kousen.cert.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Optional;

/**
 * Request object for certificate generation.
 * <p>
 * Note: The validation annotations include explicit message attributes which
 * improve the clarity of error messages for API users. While some IDE inspections
 * may flag these as redundant (since they match the default messages), they
 * provide value by making the validation requirements more explicit.
 * </p>
 */
public record CertificateRequest(
        @NotBlank(message = "Purchaser name is required")
        @Size(max = 100, message = "Purchaser name must be at most 100 characters")
        @Pattern(regexp = "^[^\\p{Cc}\\p{Cf}\\p{Cn}\\p{Co}]*$", message = "Purchaser name must not contain control characters")
        String purchaserName,
        
        @NotBlank(message = "Book title is required")
        @ValidBookTitle(message = "Invalid book title")
        String bookTitle,
        
        Optional<@Email(message = "Invalid email format") @Size(max = 254, message = "Email must be at most 254 characters") String> purchaserEmail
) {
    // List of allowed book titles
    public static final List<String> ALLOWED_BOOK_TITLES = List.of(
            "Gradle Recipes for Android",
            "Help Your Boss Help You",
            "Kotlin Cookbook",
            "Making Java Groovy",
            "Mockito Made Clear",
            "Modern Java Recipes"
    );
    
    // Custom validation exception that tracks the field name
    // Keeping this for backward compatibility with existing code
    public static class ValidationException extends IllegalArgumentException {
        private final String field;
        
        public ValidationException(String field, String message) {
            super(message);
            this.field = field;
        }
        
        public String getField() {
            return field;
        }
    }
}
