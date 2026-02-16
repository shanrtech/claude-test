package com.bos.t24.exception;

import com.bos.t24.constants.ErrorCode;
import lombok.Getter;

@Getter
public class BaseException extends RuntimeException {
    protected final ErrorCode errorCode;

    public BaseException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
    }

    public BaseException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getDefaultMessage(), cause);
        this.errorCode = errorCode;
    }
}
