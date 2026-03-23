package com.xsyz.modules.generator.exception;

import lombok.Data;

@Data
public class ObjectsEntityException extends RuntimeException {
    private String uploadId;
    public ObjectsEntityException(String message) {
        super(message);
    }
}
