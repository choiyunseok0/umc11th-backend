package com.umc.study.favorite;

import com.umc.study.common.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = FavoriteController.class)
public class FavoriteExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> validation(MethodArgumentNotValidException error) {
        var field = error.getBindingResult().getFieldError();
        return ApiResponse.failure("INVALID_INPUT",
            field == null ? "잘못된 입력입니다." : field.getField() + ": " + field.getDefaultMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> malformed() {
        return ApiResponse.failure("INVALID_INPUT", "요청 값을 확인해주세요.");
    }

}
