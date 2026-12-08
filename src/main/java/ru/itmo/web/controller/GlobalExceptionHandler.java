package ru.itmo.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.itmo.web.service.PointService;


@ControllerAdvice
public class GlobalExceptionHandler {

    private final PointService pointService;

    public GlobalExceptionHandler(PointService pointService) {
        this.pointService = pointService;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleInvalidPoint(IllegalArgumentException e, Model model) {
        return renderErrorPage(model, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception e, Model model) {
        return renderErrorPage(model, "Внутренняя ошибка сервера");
    }

    private String renderErrorPage(Model model, String message) {
        model.addAttribute("serverError", message);
        model.addAttribute("results", pointService.getResults());
        return "main";
    }
}
