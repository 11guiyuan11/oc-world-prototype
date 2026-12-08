package com.ocreate.common.result;

import lombok.Data;

@Data
public class Result<T> {

    private int code;
    private String bizCode;
    private String message;
    private T data;
    private String traceId;

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("success");
        r.setData(data);
        return r;
    }

    public static Result<Void> ok() {
        return ok(null);
    }

    public static <T> Result<T> fail(int code, String bizCode, String message) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setBizCode(bizCode);
        r.setMessage(message);
        return r;
    }
}
