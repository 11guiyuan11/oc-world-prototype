package com.ocreate.common.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final int code;
    private final String bizCode;

    public BusinessException(int code, String bizCode, String message) {
        super(message);
        this.code = code;
        this.bizCode = bizCode;
    }

    public BusinessException(String message) {
        this(400, "BIZ_4000", message);
    }
}
