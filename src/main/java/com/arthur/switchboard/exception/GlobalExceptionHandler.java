package com.arthur.switchboard.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarErroValidacao(MethodArgumentNotValidException e) {

        Map<String, String> erros = new HashMap<>();

        e.getBindingResult().getFieldErrors().forEach(erroCampo -> {
            erros.put(erroCampo.getField(), erroCampo.getDefaultMessage());
        });

        return erros;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String tratarErroLeituraJson(HttpMessageNotReadableException e) {
        return "JSON inválido ou valor incompatível com o tipo esperado.";
    }

    @ExceptionHandler(FeatureFlagNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String tratarFeatureFlagNaoEncontrada(FeatureFlagNotFoundException e) {
        return e.getMessage();
    }

    @ExceptionHandler(FeatureFlagAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String tratarFeatureFlagExistente(FeatureFlagAlreadyExistsException e) {
        return e.getMessage();
    }

    @ExceptionHandler(ApplicationAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String tratarApplicationExistente(ApplicationAlreadyExistsException e) {
        return e.getMessage();
    }

    @ExceptionHandler(ApplicationNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String tratarApplicationNaoEncontrada(ApplicationNotFoundException e) {
        return e.getMessage();
    }

    @ExceptionHandler(AdminAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String tratarAdminExistente(AdminAlreadyExistsException e) {
        return e.getMessage();
    }

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String tratarCredenciaisInvalidas(BadCredentialsException e) {
        return e.getMessage();
    }
}

