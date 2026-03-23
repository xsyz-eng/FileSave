package com.xsyz.modules.generator.service;

import com.xsyz.modules.generator.entity.ObjectsEntity;
import com.xsyz.modules.generator.entity.UploadPartsEntity;

import java.io.IOException;
import java.util.List;

public interface FileService {
    ObjectsEntity saveObject(String uploadId) throws IOException;

    void deletePart(String uploadId);
}
