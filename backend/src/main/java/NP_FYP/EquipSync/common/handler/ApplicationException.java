package NP_FYP.EquipSync.common.handler;

import NP_FYP.EquipSync.common.exception.BusinessException;
import NP_FYP.EquipSync.common.exception.ErrorCode;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


/*
The class that intercepts those errors before they reach the client and turns them into clean, structured JSON error responses.
*/

@RestControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class ApplicationException {

    // catch our custom error
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(final BusinessException ex) {
        final ErrorResponse body = ErrorResponse.builder()
                .code(ex.getErrorCode()
                        .getCode())
                .message(ex.getMessage())
                .build();
        log.info("Business Exception: {}", body);
        log.debug(ex.getMessage(), ex);
        return ResponseEntity.status(ex.getErrorCode()
                        .getStatus() != null ? ex.getErrorCode()
                        .getStatus() : HttpStatus.BAD_REQUEST)
                .body(body);
    }






    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(UsernameNotFoundException exp) {
        log.debug(exp.getMessage(), exp);
        final ErrorResponse res = ErrorResponse.builder()
                .message(ErrorCode.UsernameNotFound.getDefaultMessage())
                .code(ErrorCode.UsernameNotFound.getCode())
                .build();
        return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
    }






    // Registers this method to handle Spring Security AccessDeniedException globally
    @ExceptionHandler(AccessDeniedException.class)
// Accepts the thrown AccessDeniedException and an optional HandlerMethod representing the target controller method
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            final AccessDeniedException exp,
            final HandlerMethod handlerMethod
    ) {
        // Logs the exception message and stack trace at DEBUG level
        log.debug(exp.getMessage(), exp);
        // Retrieves the ACCESS_DENIED enum constant containing code, default message, and HTTP status
        ErrorCode errorCode = ErrorCode.ACCESS_DENIED;

        // Extracts the raw @PreAuthorize SpEL string from the invoked method or controller class
        String rawExpr = resolvePreAuthorizeValue(handlerMethod);
        // Formats the raw SpEL expression into clean, human-readable role/authority names
        String formattedAccess = formatRequiredAccess(rawExpr);

        // Injects formattedAccess into the default message format when available, or falls back to the raw default message
        String message = formattedAccess != null
                ? String.format(errorCode.getDefaultMessage(), formattedAccess)
                : errorCode.getDefaultMessage();

        // Builds the standardized ErrorResponse payload with the error code and final message
        final ErrorResponse body = ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(message)
                .build();

        // Returns the ErrorResponse body with the HTTP status defined on ErrorCode.ACCESS_DENIED
        return ResponseEntity.status(errorCode.getStatus()).body(body);
    }



    // Helper method to find the @PreAuthorize expression for the invoked handler method or its class
    private String resolvePreAuthorizeValue(HandlerMethod handlerMethod) {
        // Return null safely if no HandlerMethod context is available
        if (handlerMethod == null) {
            return null;
        }

        // Check method-level @PreAuthorize first, then class-level
        // Searches the controller method for a @PreAuthorize annotation (including meta-annotations)
        PreAuthorize preAuthorize = AnnotationUtils.findAnnotation(handlerMethod.getMethod(), PreAuthorize.class);
        if (preAuthorize == null) {
            preAuthorize = AnnotationUtils.findAnnotation(handlerMethod.getBeanType(), PreAuthorize.class);
        }

        // Return the SpEL expression value if an annotation was found, otherwise return null
        return preAuthorize != null ? preAuthorize.value() : null;
    }







    /**
     * Handles request body validation failures (e.g., {@code @NotBlank} or {@code @Pattern}
     * violations on {@code @Valid} DTO arguments) and returns a structured 400 Bad Request
     * response containing field-level error details.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(final MethodArgumentNotValidException ex) {
        // Extract each field error from BindingResult and map it to ErrorResponse.ValidationError
        List<ErrorResponse.ValidationError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> ErrorResponse.ValidationError.builder()
                        .field(err.getField())
                        .code(err.getCode())
                        .message(err.getDefaultMessage())
                        .build())
                .toList();

        // Build the standardized error payload with all field validation errors
        final ErrorResponse body = ErrorResponse.builder()
                .code("VALIDATION_FAILED")
                .message("Validation failed")
                .validationErrors(errors)
                .build();

        log.debug("Validation failed: {}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }








    /**
     * Handles method parameter validation failures (e.g., {@code @Positive} or {@code @NotNull}
     * placed directly on {@code @PathVariable} or raw {@code @RequestBody} parameters).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(final ConstraintViolationException ex) {
        // Convert the set of constraint violations into a list of ErrorResponse.ValidationError objects
        List<ErrorResponse.ValidationError> errors = ex.getConstraintViolations()
                .stream()
                .map(violation -> {
                    // Convert the full property path into a string (e.g., "methodName.paramName")
                    String path = violation.getPropertyPath().toString();
                    // Extracts param name (e.g., "removeRole.userId" -> "userId")
                    String field = path.contains(".")
                            ? path.substring(path.lastIndexOf('.') + 1)
                            : path;

                    // Build a ValidationError entry with field name, constraint annotation name, and violation message
                    return ErrorResponse.ValidationError.builder()
                            .field(field)
                            .code(violation.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName())
                            .message(violation.getMessage())
                            .build();
                })
                // Collect the mapped validation errors into an immutable list
                .toList();

        // Build the standardized ErrorResponse with a general validation failure code, message, and error list
        final ErrorResponse body = ErrorResponse.builder()
                .code("VALIDATION_FAILED")
                .message("Validation failed")
                .validationErrors(errors)
                .build();

        // Log the extracted validation errors at DEBUG level
        log.debug("Constraint violation: {}", errors);
        // Return the error response with HTTP 400 Bad Request
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }




    // Compiled regex pattern to extract single-quoted strings (such as role or authority names) from SpEL expressions
    private static final Pattern QUOTED_TOKEN = Pattern.compile("'([^']+)'");




    // Converts a raw @PreAuthorize SpEL expression into a human-readable role/authority label string
    private String formatRequiredAccess(String preAuthorizeExpr) {
        // Return null if the expression is null or empty/whitespace-only
        if (preAuthorizeExpr == null || preAuthorizeExpr.isBlank()) {
            return null;
        }

        // Create a regex matcher to scan for single-quoted tokens inside preAuthorizeExpr
        Matcher matcher = QUOTED_TOKEN.matcher(preAuthorizeExpr);
        // Collect formatted role/authority labels in order of appearance
        List<String> labels = new java.util.ArrayList<>();

        // Iterate over every single-quoted match found in the expression
        while (matcher.find()) {
            // Strip a leading "ROLE_" prefix, replace underscores with spaces, and lowercase the token
            String raw = matcher.group(1)
                    .replaceFirst("^ROLE_", "")   // ROLE_ENGINEER -> ENGINEER
                    .replace('_', ' ')             // OVEN_MANAGER -> OVEN MANAGER
                    .toLowerCase();

            // Split into words, skip blank parts, capitalize each word's first letter, and join with spaces
            String formatted = Arrays.stream(raw.split("\\s+"))
                    .filter(part -> !part.isBlank())
                    .map(part -> Character.toUpperCase(part.charAt(0)) + part.substring(1))
                    .collect(Collectors.joining(" "));

            // Add the formatted label to the list if it is non-blank
            if (!formatted.isBlank()) {
                labels.add(formatted);
            }
        }

        // Fall back to the original expression if no single-quoted tokens were matched
        if (labels.isEmpty()) {
            return preAuthorizeExpr; // fallback if custom SpEL has no single-quoted role/authority
        }

        // Join multiple roles/authorities with " or " (e.g., "Engineer or Oven Manager")
        return String.join(" or ", labels);
    }










    /**
     * Handles JPA entity lookup failures when an entity ID is missing in the database.
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(final EntityNotFoundException exp) {
        log.debug(exp.getMessage(), exp);
        final ErrorResponse errorResponse = ErrorResponse.builder()
                .code("TBD")
                .message("Invalid format")
                .build();
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }






    // Catches invalid JSON types like "name": [] or malformed JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableJson(HttpMessageNotReadableException ex) {
        String fieldName = "request body";

        // Look at the message of the root cause, which is Jackson's own
        Throwable cause = ex.getMostSpecificCause();
        String msg = String.valueOf(cause.getMessage());

        // Find the last ["something"] in the reference chain
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("\\[\"([^\"]+)\"\\]")
                .matcher(msg);
        while (m.find()) {
            fieldName = m.group(1);
        }

        log.warn("unreadable json: {}", msg);   // temporary, to see the real message

        return ResponseEntity.badRequest().body(
                new ErrorResponse(
                        "Field '" + fieldName + "' has an invalid type or format",
                        "BAD_REQUEST",
                        List.of()));
    }


    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFoundRoute(Exception ex) {
//        ErrorResponse body = new ErrorResponse(
//                HttpStatus.NOT_FOUND.value(),
//                "Route not found",
//                ex.getMessage()
//        );
//        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);

        final ErrorResponse res = ErrorResponse.builder()
                .message(ex.getMessage())
                .code(ErrorCode.INTERNAL_EXCEPTION.getCode())
                .build();
        return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
    }


    // to catch any exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception exp) {
        log.error(exp.getMessage(), exp);
        final ErrorResponse res = ErrorResponse.builder()
                .message(ErrorCode.INTERNAL_EXCEPTION.getDefaultMessage())
                .code(ErrorCode.INTERNAL_EXCEPTION.getCode())
                .build();
        return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
