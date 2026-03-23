package com.xsyz.modules.generator.advice;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.xsyz.common.utils.R;
import com.xsyz.modules.generator.exception.*;
import com.xsyz.modules.generator.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ExceptionAdvice {

    @ExceptionHandler(MD5Exception.class)
    public R MD5ExceptionHandler(MD5Exception e) {
        e.printStackTrace();
        return R.error(e.getMessage());
    }

    @ExceptionHandler(MultipartUploadsEntityNotExistEsception.class)
    public R MultipartUploadsEntityNotExistEsceptionHandler(MultipartUploadsEntityNotExistEsception e) {
        e.printStackTrace();
        return R.error(e.getMessage());
    }

    @ExceptionHandler(UploadException.class)
    public R UploadPartsEntityExceptionHandler(UploadException e) {
        e.printStackTrace();
        return R.error(e.getMessage());
    }

    @ExceptionHandler(FileException.class)
    public R FileNotExistExceptionHandler(FileException e) {
        e.printStackTrace();
        return R.error(e.getMessage());
    }

    @ExceptionHandler(BucketsException.class)
    public R BucketsEntityNotExistExceptionHandler(BucketsException e) {
        e.printStackTrace();
        return R.error(e.getMessage());
    }

    @Autowired
    private FileService fileService;

    @ExceptionHandler(ObjectsEntityException.class)
    public R ObjectsEntityNotExistExceptionHandler(ObjectsEntityException e) {
        fileService.deletePart(e.getUploadId());
        e.printStackTrace();
        return R.error(e.getMessage());
    }

    @ExceptionHandler(UserException.class)
    public R UserExceptionHandler(UserException e) {
        e.printStackTrace();
        return R.error(e.getMessage());
    }

    @ExceptionHandler(AclRulesException.class)
    public R AclRulesExceptionHandler(AclRulesException e) {
        e.printStackTrace();
        return R.error(e.getMessage());
    }

    @ExceptionHandler(AccessException.class)
    public R AccessExceptionHandler(AccessException e) {
        e.printStackTrace();
        return R.error(e.getMessage());
    }

    @ExceptionHandler(JsonProcessingException.class)
    public R JsonProcessingExceptionHandler(JsonProcessingException e) {
        e.printStackTrace();
        return R.error(e.getMessage() + "JSON解析异常");
    }

    @ExceptionHandler(CorsConfigsException.class)
    public R CorsConfigsExceptionHandler(CorsConfigsException e) {
        e.printStackTrace();
        return R.error(e.getMessage() + "JSON解析异常");
    }

    @ExceptionHandler(CompleteException.class)
    public R CompleteExceptionHandler(CompleteException e) {
        e.printStackTrace();
        return R.error(e.getMessage() + "JSON解析异常");
    }
    @ExceptionHandler(Exception.class)
    public R ExceptionHandler(Exception e) {
        e.printStackTrace();
        return R.error("服务器异常");
    }

}
