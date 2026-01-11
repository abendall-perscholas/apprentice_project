# STORY-030: Create Custom Exceptions and Global Error Handling

**Module:** Java EE / Spring Boot (307)  
**Date Range:** 3/23 - 4/3  
**Story Points:** 3

---

## What You're Building

Custom exceptions for business errors and a global exception handler that returns consistent JSON error responses. This ensures the frontend always receives predictable error formats.

---

## Deliverables

| File | Purpose |
|------|---------|
| `exception/ResourceNotFoundException.java` | 404 errors |
| `exception/DuplicateEmailException.java` | Registration conflicts |
| `exception/InsufficientPointsException.java` | Not enough points |
| `exception/InvalidOperationException.java` | Invalid state transitions |
| `exception/GlobalExceptionHandler.java` | Central error handling |
| `dto/ErrorResponse.java` | Error response structure |

---

## Error Response Format

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "User with id 123 not found",
  "path": "/api/users/123"
}
```

This matches what the frontend expects in STORY-008's error handling.

---

## Acceptance Criteria

```gherkin
Given a resource is not found
When a ResourceNotFoundException is thrown
Then the response should have status 404
And the message should describe what wasn't found

Given a user registers with an existing email
When a DuplicateEmailException is thrown
Then the response should have status 409 (Conflict)

Given a user tries to order with insufficient points
When an InsufficientPointsException is thrown
Then the response should have status 400
And the message should show required vs available points

Given validation fails on a request
When the validation exception is caught
Then the response should have status 400
And list all validation errors
```

---

## Your Task

### Step 1: Create ErrorResponse DTO

**File:** `dto/ErrorResponse.java`

```java
package com.company.engagement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * Standard error response format for all API errors.
 * Matches what the frontend expects.
 */
public record ErrorResponse(
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    LocalDateTime timestamp,
    
    int status,
    
    String error,
    
    String message,
    
    String path
) {
    // Factory method for convenience
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, path);
    }
}
```

### Step 2: Create Custom Exceptions

**File:** `exception/ResourceNotFoundException.java`

```java
package com.company.engagement.exception;

/**
 * Thrown when a requested resource (user, reward, order) is not found.
 * Results in HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String resourceType, Long id) {
        super(resourceType + " not found with id: " + id);
    }
}
```

**File:** `exception/DuplicateEmailException.java`

```java
package com.company.engagement.exception;

/**
 * Thrown when trying to register with an email that already exists.
 * Results in HTTP 409 Conflict.
 */
public class DuplicateEmailException extends RuntimeException {
    
    public DuplicateEmailException(String message) {
        super(message);
    }
}
```

**File:** `exception/InsufficientPointsException.java`

```java
package com.company.engagement.exception;

/**
 * Thrown when a user doesn't have enough points for a transaction.
 * Results in HTTP 400 Bad Request.
 */
public class InsufficientPointsException extends RuntimeException {
    
    private final int required;
    private final int available;
    
    public InsufficientPointsException(String message) {
        super(message);
        this.required = 0;
        this.available = 0;
    }
    
    public InsufficientPointsException(int required, int available) {
        super("Insufficient points. Required: " + required + ", Available: " + available);
        this.required = required;
        this.available = available;
    }
    
    public int getRequired() {
        return required;
    }
    
    public int getAvailable() {
        return available;
    }
}
```

**File:** `exception/InvalidOperationException.java`

```java
package com.company.engagement.exception;

/**
 * Thrown when an operation is invalid in the current state.
 * Examples: invalid order status transition, ordering out-of-stock item.
 * Results in HTTP 400 Bad Request.
 */
public class InvalidOperationException extends RuntimeException {
    
    public InvalidOperationException(String message) {
        super(message);
    }
}
```

### Step 3: Create Global Exception Handler

**File:** `exception/GlobalExceptionHandler.java`

```java
package com.company.engagement.exception;

import com.company.engagement.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Global exception handler for consistent error responses.
 * 
 * @RestControllerAdvice applies to all @RestController classes
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle ResourceNotFoundException -> 404
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex, 
            HttpServletRequest request) {
        
        ErrorResponse error = ErrorResponse.of(
            HttpStatus.NOT_FOUND.value(),
            "Not Found",
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Handle DuplicateEmailException -> 409
     */
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEmail(
            DuplicateEmailException ex,
            HttpServletRequest request) {
        
        ErrorResponse error = ErrorResponse.of(
            HttpStatus.CONFLICT.value(),
            "Conflict",
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * Handle InsufficientPointsException -> 400
     */
    @ExceptionHandler(InsufficientPointsException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientPoints(
            InsufficientPointsException ex,
            HttpServletRequest request) {
        
        ErrorResponse error = ErrorResponse.of(
            HttpStatus.BAD_REQUEST.value(),
            "Insufficient Points",
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Handle InvalidOperationException -> 400
     */
    @ExceptionHandler(InvalidOperationException.class)
    public ResponseEntity<ErrorResponse> handleInvalidOperation(
            InvalidOperationException ex,
            HttpServletRequest request) {
        
        ErrorResponse error = ErrorResponse.of(
            HttpStatus.BAD_REQUEST.value(),
            "Invalid Operation",
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Handle validation errors -> 400
     * Collects all field validation errors into one message.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        
        // TODO: Collect all validation error messages
        String message = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining(", "));
        
        ErrorResponse error = ErrorResponse.of(
            HttpStatus.BAD_REQUEST.value(),
            "Validation Failed",
            message,
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Handle bad credentials -> 401
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request) {
        
        ErrorResponse error = ErrorResponse.of(
            HttpStatus.UNAUTHORIZED.value(),
            "Unauthorized",
            "Invalid email or password",
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * Handle access denied -> 403
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {
        
        ErrorResponse error = ErrorResponse.of(
            HttpStatus.FORBIDDEN.value(),
            "Forbidden",
            "You don't have permission to access this resource",
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    /**
     * Handle all other exceptions -> 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception ex,
            HttpServletRequest request) {
        
        // Log the full exception for debugging
        ex.printStackTrace(); // TODO: Use proper logging
        
        ErrorResponse error = ErrorResponse.of(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error",
            "An unexpected error occurred",
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
```

---

## How This Connects to Frontend

The frontend's error handling in STORY-008 expects this format:

```typescript
// Frontend: services/api.ts
async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const error = await response.json();
    // error has: { timestamp, status, error, message, path }
    throw new ApiError(error.message, error.status);
  }
  return response.json();
}
```

---

## Verification

- [ ] All 4 custom exceptions compile
- [ ] ErrorResponse record has correct fields
- [ ] GlobalExceptionHandler has @RestControllerAdvice
- [ ] Each exception type maps to correct HTTP status
- [ ] Validation errors collect all field messages

---

## Test Your Handler

```java
@WebMvcTest
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn404ForNotFound() throws Exception {
        // Given a controller that throws ResourceNotFoundException
        
        // When calling the endpoint
        mockMvc.perform(get("/api/users/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.error").value("Not Found"))
            .andExpect(jsonPath("$.message").exists());
    }
}
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Custom exception design
- [ ] @RestControllerAdvice for global handling
- [ ] @ExceptionHandler method mapping
- [ ] HTTP status code semantics (400, 401, 403, 404, 409, 500)
- [ ] Java records for DTOs
- [ ] Validation error aggregation
