package com.xsyz.modules.generator.controller;

import com.xsyz.modules.generator.entity.MultipartUploadsEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MultipartUploadsControllerTest {

    @Autowired
    private MultipartUploadsController multipartUploadsController;

    @Test
    public void save() {
        MultipartUploadsEntity multipartUploads = new MultipartUploadsEntity();
        multipartUploads.setBucketId(1L);
        multipartUploads.setObjectKey("test");
        multipartUploads.setUploaderId(1L);

        multipartUploadsController.save(multipartUploads);
        System.out.println(multipartUploads.getUploadId());

    }

}