package de.abatultra.fitnessservice.exception;

import de.abatultra.fitnessservice.exercise.ExerciseAlreadyExistsException;
import de.abatultra.fitnessservice.exercise.ExerciseNotFoundException;
import de.abatultra.fitnessservice.workout.WorkoutNotFoundException;
import de.abatultra.fitnessservice.workout.WorkoutStateException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ExerciseAlreadyExistsException.class)
    public ProblemDetail handleExerciseAlreadyExists(ExerciseAlreadyExistsException ex,
                                                     HttpServletRequest request) {
        log.debug("Conflict (409): {}", ex.getMessage());
        return buildProblem(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(ExerciseNotFoundException.class)
    public ProblemDetail handleExerciseNotFound (ExerciseNotFoundException ex,
                                                 HttpServletRequest request) {
        log.debug("Not found (404): {}", ex.getMessage());
        return buildProblem(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(WorkoutNotFoundException.class)
    public ProblemDetail handleWorkoutNotFound (WorkoutNotFoundException ex,
                                                HttpServletRequest request) {
        log.debug("Not found (404): {}", ex.getMessage());
        return buildProblem(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(WorkoutStateException.class)
    public ProblemDetail handleWorkoutStateException (WorkoutStateException ex,
                                                      HttpServletRequest request) {
        log.debug("Conflict (409): {}", ex.getMessage());
        return buildProblem(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation (DataIntegrityViolationException ex,
                                                       HttpServletRequest request) {

        log.warn("Data integrity violation (409): {}", ex.getMostSpecificCause().getMessage());
        return buildProblem(HttpStatus.CONFLICT,
                "Request conflicts with existing data or database constraints",
                request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException ex,
                                                               HttpServletRequest request) {
        String message = ex.getBindingResult().getAllErrors().stream()
                .map(this::formatValidationError)
                .collect(Collectors.joining(", "));

        log.debug("Bad Request (400): {}", message);
        return buildProblem(HttpStatus.BAD_REQUEST, message, request);
    }


    /******************************************************************
     * Private Helper Methods
     *****************************************************************/

    private ProblemDetail buildProblem (HttpStatus status, String detail, HttpServletRequest request) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(status.getReasonPhrase());
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }

    private String formatValidationError(ObjectError error) {
        if (error instanceof FieldError fieldError) {
            return fieldError.getField() + ": " + fieldError.getDefaultMessage();
        }
        return error.getDefaultMessage();
    }


}
