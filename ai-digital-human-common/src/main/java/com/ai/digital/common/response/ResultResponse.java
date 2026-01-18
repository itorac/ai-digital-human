package com.ai.digital.common.response;

import com.ai.digital.common.constants.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultResponse<T> {

    private int code;

    private String message;

    private T data;

    public static <T> ResultResponse<T> success(T data) {
        return new ResultResponse<>(Constants.HTTP_SUCCESS, Constants.SUCCESS, data);
    }

    public static <T> ResultResponse<T> fail(String message) {
        return new ResultResponse<>(Constants.HTTP_FAIL, message, null);
    }

    public static <T> ResultResponse<T> fail(String message, T data) {
        return new ResultResponse<>(Constants.HTTP_FAIL, message, data);
    }

    public static <T> ResultResponse<T> fail(int code, String message) {
        return new ResultResponse<>(code, message, null);
    }

}
