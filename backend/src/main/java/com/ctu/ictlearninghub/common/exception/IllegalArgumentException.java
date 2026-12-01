package com.ctu.ictlearninghub.common.exception;

import java.util.Map;

public class IllegalArgumentException extends RuntimeException{
    private final int errorId;
    private final String errorMessage;
    private final Map<String, Object> errorDetails;

    public IllegalArgumentException(
            int errorId,
            String errorMessage,
            Map<String, Object> errorDetails
    ){
        this.errorId = errorId;
        this.errorMessage = errorMessage;
        this.errorDetails = errorDetails;
    }

    public Map<String, Object> getErrorDetails() {
        return errorDetails;
    }

    public int getErrorId() {
        return errorId;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    @Override
    public String getMessage() {
        return errorMessage;
    }
}
