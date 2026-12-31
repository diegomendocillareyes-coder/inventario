package com.inventario.error;

import java.util.Map;
import java.util.TreeMap;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte las excepciones de Java en respuestas claras para quien usa la API. */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(NoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> noEncontrado(NoEncontradoException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(NoAutorizadoException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> noAutorizado(NoAutorizadoException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(ConflictoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> conflicto(ConflictoException e) {
        return Map.of("error", e.getMessage());
    }

    /** Devuelve cada campo inválido con su motivo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> datosInvalidos(MethodArgumentNotValidException e) {
        Map<String, String> errores = new TreeMap<>();
        e.getFieldErrors().forEach(c -> errores.put(c.getField(), c.getDefaultMessage()));
        return errores;
    }
}
