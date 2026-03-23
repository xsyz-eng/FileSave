package com.xsyz.modules.generator.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xsyz.modules.generator.entity.MultipartUploadsEntity;
import com.xsyz.modules.generator.entity.ObjectsEntity;
import com.xsyz.modules.generator.entity.UploadPartsEntity;
import com.xsyz.modules.generator.exception.MultipartUploadsEntityNotExistEsception;
import com.xsyz.modules.generator.exception.UploadException;
import com.xsyz.modules.generator.service.FileService;
import com.xsyz.modules.generator.service.MultipartUploadsService;
import com.xsyz.modules.generator.service.UploadPartsService;
import com.xsyz.modules.generator.utils.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Service("fileService")
public class FileServiceImpl implements FileService {

    @Autowired
    private MultipartUploadsService multipartUploadsService;

    @Autowired
    private UploadPartsService uploadPartsService;

    String TEMP = "D://upload/temp/";
    String FILE = "D://upload/file/";

    /**
     * 开启事务，确保数据库记录与文件系统一致
     * 先删除数据库记录，后删除文件系统，若出现异常，则回滚
     * @param uploadId
     * @return
     * @throws IOException
     */
    @Override
    @Transactional
    public ObjectsEntity saveObject(String uploadId) throws IOException {

        MultipartUploadsEntity entity = multipartUploadsService.getByUploadId(uploadId);

        if(entity == null) {
            //抛出上传ID不存在异常
            throw new MultipartUploadsEntityNotExistEsception("uploadId is not exist");
        }

        List<UploadPartsEntity> list = uploadPartsService.list(new QueryWrapper<UploadPartsEntity>().eq("upload_id", uploadId).orderByAsc("storage_location"));
        if(list == null || list.isEmpty()) {
            //抛出分片不存在异常
            throw new UploadException(uploadId + "分片不存在");
        }

        if(list.size() != entity.getTotalParts()) {
            //抛出分片数量不匹配异常
            throw new UploadException(uploadId + "分片数量不匹配");
        }

        StringBuilder path = new StringBuilder(TEMP + entity.getUploaderId() + "/" + entity.getBucketId() + "/");

        //验证分片完整性
        list.forEach(part -> {
            String s = path.toString()  + part.getStorageLocation();
            FileUtils.check(part.getEtag(), s);
        });

        String storageLocation = list.get(0).getStorageLocation();
        int i = storageLocation.lastIndexOf("/");
        String objectKey = storageLocation.substring(0, i+1);

        File target = new File(FILE + entity.getUploaderId() + "/" + entity.getBucketId() + "/" + objectKey+entity.getObjectKey());
        target.getParentFile().mkdirs();
        System.out.println(target);

        ObjectsEntity objectsEntity = uploadPartsService.removeAndMergeParts(uploadId, list, target);

//        String path = objectsEntity.getStorageLocation() + objectsEntity.getObjectsKey();

        return objectsEntity;
    }

    @Override
    @Transactional
    public void deletePart(String uploadId) {
        //清理分片任务记录，修改状态
        multipartUploadsService.changeStatus(uploadId, MultipartUploadsEntity.Status.ABORTED);
        //清理分片下载记录
        List<UploadPartsEntity> list = uploadPartsService.list(new QueryWrapper<UploadPartsEntity>().eq("upload_id", uploadId));
        uploadPartsService.remove(new QueryWrapper<UploadPartsEntity>().eq("upload_id", uploadId));

        MultipartUploadsEntity entity = multipartUploadsService.getByUploadId(uploadId);

        list.forEach(part -> {
            String path = TEMP + entity.getUploaderId() + "/" + entity.getBucketId() + "/" + part.getStorageLocation();
            //清理本地数据记录
            FileUtils.remove(path);
        });

    }
}
