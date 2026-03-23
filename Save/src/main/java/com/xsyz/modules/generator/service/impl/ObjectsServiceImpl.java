package com.xsyz.modules.generator.service.impl;

import com.mysql.cj.util.StringUtils;
import com.xsyz.modules.generator.entity.MultipartUploadsEntity;
import com.xsyz.modules.generator.entity.UploadPartsEntity;
import com.xsyz.modules.generator.service.MultipartUploadsService;
import com.xsyz.modules.generator.service.UploadPartsService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.Query;

import com.xsyz.modules.generator.dao.ObjectsDao;
import com.xsyz.modules.generator.entity.ObjectsEntity;
import com.xsyz.modules.generator.service.ObjectsService;


@Service("objectsService")
public class ObjectsServiceImpl extends ServiceImpl<ObjectsDao, ObjectsEntity> implements ObjectsService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<ObjectsEntity> page = this.page(
                new Query<ObjectsEntity>().getPage(params),
                new QueryWrapper<ObjectsEntity>()
        );

        return new PageUtils(page);
    }

    @Autowired
    private MultipartUploadsService multipartUploadsService;

    @Override
    public ObjectsEntity saveObjectByUploadId(String uploadId) {

        MultipartUploadsEntity entity = multipartUploadsService.getByUploadId(uploadId);
        ObjectsEntity objectsEntity = new ObjectsEntity();
        objectsEntity.setBucketId(entity.getBucketId());
        objectsEntity.setObjectsKey(entity.getObjectKey());
        objectsEntity.setContentType(entity.getContentType());
        objectsEntity.setMetadata(entity.getMetadata());

        objectsEntity.setStorageType("local");

        return objectsEntity;
    }

    @Override
    public List<ObjectsEntity> getByBucketId(Long bucketId) {

        QueryWrapper<ObjectsEntity> wrapper = new QueryWrapper<>();
        wrapper.eq("bucket_id", bucketId);

        return this.list(wrapper);
    }

}