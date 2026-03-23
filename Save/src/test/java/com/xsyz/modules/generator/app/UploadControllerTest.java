package com.xsyz.modules.generator.app;

import com.xsyz.common.utils.R;
import com.xsyz.modules.generator.vo.UploadIdVo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UploadControllerTest {

    @Autowired
    private UploadController uploadController;

    @Test
    public void upload() {

        UploadIdVo uploadIdVo = new UploadIdVo();
        uploadIdVo.setBucketName("alice-photos");
        uploadIdVo.setObjectKey("test");
        uploadIdVo.setContentType("application/octet-stream");
        uploadIdVo.setMetadata("");

//        R r = uploadController.uploadId(uploadIdVo);

//        System.out.println(r.get("uploadId"));

    }

}