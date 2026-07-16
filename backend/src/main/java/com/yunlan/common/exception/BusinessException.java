package com.yunlan.common.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(com.yunlan.common.result.Result.FAIL, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
