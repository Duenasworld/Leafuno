package com.duenasworld.leafuno.infrastructure.web;

import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.LeafunoException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.server.ResponseStatusException;

/** Maps application exceptions to safe, machine-readable RFC 9457 responses. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(LeafunoException.class)
    public ResponseEntity<ProblemDetail> handleLeafunoException(LeafunoException exception) {
        HttpStatus status = statusFor(exception);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status,
                "The request could not be completed.");
        problem.setTitle(status.getReasonPhrase());
        problem.setProperty("errorCodes", exception.getErrorCodes().stream().map(Enum::name).toList());
        if (exception.getCause() != null) {
            System.getLogger(ApiExceptionHandler.class.getName())
                    .log(System.Logger.Level.ERROR, "Application operation failed.", exception);
        }
        if (exception instanceof ValidationException validation) {
            problem.setProperty("fieldErrors", validation.getValidationErrors().stream()
                    .map(error -> new FieldError(error.field(), error.code().name()))
                    .toList());
        }
        if (exception instanceof ConflictException conflict && !conflict.getRelatedItems().isEmpty()) {
            problem.setProperty("relatedItems", conflict.getRelatedItems());
        }
        return ResponseEntity.status(status).body(problem);
    }

    /** Missing static resources are ordinary 404 responses. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> handleMissingResource() {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Resource not found.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    /** Preserve HTTP statuses raised by controllers, such as unsupported languages. */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleResponseStatus(ResponseStatusException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(exception.getStatusCode());
        return ResponseEntity.status(exception.getStatusCode()).body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception exception) {
        System.getLogger(ApiExceptionHandler.class.getName())
                .log(System.Logger.Level.ERROR, "Unexpected web request failure.", exception);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred.");
        problem.setTitle("Internal Server Error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

    private HttpStatus statusFor(LeafunoException exception) {
        if (exception instanceof ValidationException) return HttpStatus.BAD_REQUEST;
        if (exception instanceof NotFoundException) return HttpStatus.NOT_FOUND;
        if (exception instanceof ConflictException) return HttpStatus.CONFLICT;
        if (exception instanceof StorageException) return HttpStatus.INTERNAL_SERVER_ERROR;
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private record FieldError(String field, String code) { }
}
