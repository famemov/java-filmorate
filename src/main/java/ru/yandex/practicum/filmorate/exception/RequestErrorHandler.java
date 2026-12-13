package ru.yandex.practicum.filmorate.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class RequestErrorHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public void handleUnreadableBody(HttpServletRequest request, HttpMessageNotReadableException exception) {
        String reason = exception.getCause() == null
                ? "тело запроса отсутствует"
                : "тело запроса не соответствует ожидаемому формату";
        log.warn("{} {} — {}", request.getMethod(), request.getRequestURI(), reason);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public void handleInvalidBody(HttpServletRequest request, MethodArgumentNotValidException exception) {
        for (var error : exception.getBindingResult().getAllErrors()) {
            log.warn("{} {} — {}", request.getMethod(), request.getRequestURI(), error.getDefaultMessage());
        }
    }
}
