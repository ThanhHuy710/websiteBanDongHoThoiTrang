package com.stu.edu.vn.Backend.domain.exception;

//được ném ra khi 1 quy tắc nghiệp vụ vi phạm
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    //constructor
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCode errorCode, String customMessage) {
        super(customMessage);
        this.errorCode = errorCode;
    }

    public BusinessException(String message) {
        super(message);
        this.errorCode = ErrorCode.VALIDATION_ERROR;
    }

    public ErrorCode getErrorCode() {

        return errorCode;
    }
}
