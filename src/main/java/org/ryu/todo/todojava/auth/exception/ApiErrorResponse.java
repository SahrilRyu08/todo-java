package org.ryu.todo.todojava.auth.exception;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ApiErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String code;
    private String message;
    private String path;
    private List<String> details;

    public ApiErrorResponse() {
    }

    public ApiErrorResponse(LocalDateTime timestamp,
                            int status,
                            String error,
                            String code,
                            String message,
                            String path,
                            List<String> details) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.code = code;
        this.message = message;
        this.path = path;
        this.details = details;
    }
}
