package com.futurehome.dto;

public class ApiResponse<T> {

    private boolean success;
    private T data;
    private String message;
    private String error;

    public ApiResponse(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        if (success) {
            this.message = message;
        } else {
            this.error = message;
        }
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    public String getError() {
        return error;
    }
}
