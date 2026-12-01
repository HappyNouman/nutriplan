package com.nutriplan.backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns errors into clear JSON responses (RFC 7807 "problem details"), e.g.
 * 400 {"detail": "Please check the highlighted fields.", "errors": {"email": "must be a well-formed email address"}}
 * 409 {"detail": "Email is already registered"}
 *
 * The services throw message KEYS (e.g. "error.email.taken"). Here each key is translated into the
 * user's language with messages.properties / messages_cs.properties.
 */
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        // The field messages ("must not be blank", ...) are already in the user's language,
        // because Spring's validator uses the same language as the request
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, translate("error.validation"));
        problem.setProperty("errors", errors);
        return problem;
    }

    /** Business errors thrown as ResponseStatusException, e.g. 409 "error.email.taken". */
    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail handleResponseStatus(ResponseStatusException ex) {
        return ProblemDetail.forStatusAndDetail(ex.getStatusCode(), translate(ex.getReason()));
    }

    /**
     * Key → text in the language of the current request (from the Accept-Language header).
     * If the key is not in the files, the key itself is returned, so nothing is ever lost.
     */
    private String translate(String key) {
        if (key == null) {
            return null;
        }
        return messageSource.getMessage(key, null, key, LocaleContextHolder.getLocale());
    }
}
