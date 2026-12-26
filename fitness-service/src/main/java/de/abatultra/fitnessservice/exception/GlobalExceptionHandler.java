package de.abatultra.fitnessservice.exception;

import de.abatultra.fitnessservice.exercise.ExerciseAlreadyExistsException;
import de.abatultra.fitnessservice.exercise.ExerciseNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ExerciseAlreadyExistsException.class)
    public ProblemDetail handleExerciseAlreadyExists(ExerciseAlreadyExistsException ex,
                                                     HttpServletRequest request) {
        log.warn("Conflict (409): {}", ex.getMessage());
        return buildProblem(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(ExerciseNotFoundException.class)
    public ProblemDetail handleExerciseNotFound (ExerciseNotFoundException ex,
                                                 HttpServletRequest request) {
        log.warn("Not found (404): {}", ex.getMessage());
        return buildProblem(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }


    // -------------------------------------------------------------------------
    // Helper Methods
    // -------------------------------------------------------------------------

    private ProblemDetail buildProblem (HttpStatus status, String detail, HttpServletRequest request) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(status.getReasonPhrase());
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }


}
