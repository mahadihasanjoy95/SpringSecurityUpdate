package com.shadhinlab.springsecurityjwt.dto;// src/main/java/com/shadhinlab/springsecurityjwt/api/ApiResponse.java


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommonResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private Map<String, ?> meta;
    private Instant timestamp;
    private String path;

    public static <T> CommonResponse<T> ok(T data, String message, String path, Map<String,Object> meta) {
        return CommonResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .meta(meta)
                .timestamp(Instant.now())
                .path(path)
                .build();
    }
    public static <T> CommonResponse<T> ok(T data, String message, String path) { return ok(data, message, path, null); }
    public static <T> CommonResponse<T> fail(String message, String path, Map<String, ?> meta)
    {
        return CommonResponse.<T>builder()
                .success(false)
                .message(message)
                .meta(meta)
                .timestamp(Instant.now())
                .path(path)
                .build();
    }
}
