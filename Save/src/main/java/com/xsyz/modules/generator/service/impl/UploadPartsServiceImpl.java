package com.xsyz.modules.generator.service.impl;

import com.xsyz.modules.generator.entity.BucketsEntity;
import com.xsyz.modules.generator.entity.MultipartUploadsEntity;
import com.xsyz.modules.generator.entity.ObjectsEntity;
import com.xsyz.modules.generator.exception.FileException;
import com.xsyz.modules.generator.exception.ObjectsEntityException;
import com.xsyz.modules.generator.service.*;
import com.xsyz.modules.generator.utils.FileUtils;
import com.xsyz.modules.generator.utils.Uploads;
import com.xsyz.modules.generator.vo.PartsVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.Query;

import com.xsyz.modules.generator.dao.UploadPartsDao;
import com.xsyz.modules.generator.entity.UploadPartsEntity;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;


@Service("uploadPartsService")
public class UploadPartsServiceImpl extends ServiceImpl<UploadPartsDao, UploadPartsEntity> implements UploadPartsService {

    private final String TEMP = "D://upload/temp/";

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<UploadPartsEntity> page = this.page(
                new Query<UploadPartsEntity>().getPage(params),
                new QueryWrapper<UploadPartsEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public UploadPartsEntity saveParts(String uploadId, Integer partNumber, MultipartFile uploadFile) throws IOException {

        byte[] bytes = uploadFile.getBytes();
        String etag = DigestUtils.md5DigestAsHex(bytes);

        MultipartUploadsEntity byUploadId = multipartUploadsService.getByUploadId(uploadId);

        //文件下载到临时目录
//        String path = Uploads.uploadPart(uploadFile, uploadId);
        //将文件下载到临时目录，目录格式，相对路径为/uploads/uploadId/{日期+文件名}


        UploadPartsEntity uploadPartsEntity = new UploadPartsEntity();
        uploadPartsEntity.setUploadId(uploadId);
        uploadPartsEntity.setPartNumber(partNumber);
        uploadPartsEntity.setEtag(etag);
        uploadPartsEntity.setSize(uploadFile.getSize());
        this.save(uploadPartsEntity);

        String path = Uploads.uploadPart(uploadFile, uploadId+partNumber , byUploadId.getUploaderId(), byUploadId.getBucketId());

        uploadPartsEntity.setStorageLocation(path);

        return this.saveOrUpdate(uploadPartsEntity) ? uploadPartsEntity : null;
    }

    @Autowired
    private MultipartUploadsService multipartUploadsService;

    @Autowired
    private ObjectsService objectsService;

    @Override
    public ObjectsEntity removeAndMergeParts(String uploadId, List<UploadPartsEntity> list, File target) throws IOException {

        //注意约束条件，出现异常应抛出，但不要影响事务的处理

        //新增objects表记录
        ObjectsEntity objectsEntity = objectsService.saveObjectByUploadId(uploadId);

        UploadPartsEntity uploadPartsEntity = this.list(new QueryWrapper<UploadPartsEntity>().eq("upload_id", uploadId)).get(0);
        String storageLocation = uploadPartsEntity.getStorageLocation();
        int i = storageLocation.lastIndexOf("/");
        objectsEntity.setStorageLocation(storageLocation.substring(0, i+1));
        try {
            objectsService.save(objectsEntity);
        } catch (DuplicateKeyException e) {
            ObjectsEntityException exception = new ObjectsEntityException("相同用户已经存在");
            exception.setUploadId(uploadId);
            throw exception;
        }

        //删除数据库数据
        this.remove(new QueryWrapper<UploadPartsEntity>().eq("upload_id", uploadId));
        // 修改upload状态
        multipartUploadsService.changeStatus(uploadId, MultipartUploadsEntity.Status.COMPLETED);

        MultipartUploadsEntity byUploadId = multipartUploadsService.getByUploadId(uploadId);

        try(
                BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(target, true));
        ) {
            list.forEach(part -> {

                String path = TEMP + byUploadId.getUploaderId() + "/" + byUploadId.getBucketId() + "/" + part.getStorageLocation();
//                System.out.println(path);

                FileUtils.merge(bos, path);

            });
        }catch (IOException e) {
            //抛出自定义的异常
            throw new FileException("缓存拼合异常");
        }

        //确定合并完成后删除temp缓存数据
        list.forEach(part -> {
            String path = TEMP + byUploadId.getUploaderId() + "/" + byUploadId.getBucketId() + "/" + part.getStorageLocation();
            FileUtils.remove(path);
        });

        try{
            InputStream inputStream = new FileInputStream(target);
            String etag = DigestUtils.md5DigestAsHex(inputStream);
            inputStream.close();
            objectsEntity.setEtag(etag);
            objectsEntity.setSize(target.length());

            objectsService.updateById(objectsEntity);
        } catch (Exception e) {
            //TODO 记录失败操作
            System.out.println("计算etag值失败，不影响运行与数据库记录");
        }

        return objectsEntity;

    }

    @Override
    public List<PartsVo> getPartsVo(String uploadId) {

        List<UploadPartsEntity> entitylist = this.list(new QueryWrapper<UploadPartsEntity>().eq("upload_id", uploadId));

        return entitylist.stream().map(entity -> {
            PartsVo partsVo = new PartsVo();
            BeanUtils.copyProperties(entity, partsVo);

            return partsVo;
        }).toList();

    }

}