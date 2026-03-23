package com.xsyz.modules.generator.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.xsyz.modules.generator.entity.BucketsEntity;
import com.xsyz.modules.generator.exception.BucketsException;
import com.xsyz.modules.generator.exception.MultipartUploadsEntityNotExistEsception;
import com.xsyz.modules.generator.service.BucketsService;
import com.xsyz.modules.generator.vo.UploadIdVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.Query;

import com.xsyz.modules.generator.dao.MultipartUploadsDao;
import com.xsyz.modules.generator.entity.MultipartUploadsEntity;
import com.xsyz.modules.generator.service.MultipartUploadsService;


@Service("multipartUploadsService")
public class MultipartUploadsServiceImpl extends ServiceImpl<MultipartUploadsDao, MultipartUploadsEntity> implements MultipartUploadsService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<MultipartUploadsEntity> page = this.page(
                new Query<MultipartUploadsEntity>().getPage(params),
                new QueryWrapper<MultipartUploadsEntity>()
        );

        return new PageUtils(page);
    }

    @Autowired
    private BucketsService bucketsService;

    @Override
    public String uploadId(UploadIdVo uploadIdVo, Long id) {

        BucketsEntity name = bucketsService.getOne(new QueryWrapper<BucketsEntity>().eq("name", uploadIdVo.getBucketName()));
        //加入非空判断，增强健壮性
        if(name == null) {
            throw new BucketsException("BucketName不存在");
        }

        MultipartUploadsEntity multipartUploadsEntity = new MultipartUploadsEntity();
        BeanUtils.copyProperties(uploadIdVo, multipartUploadsEntity);
        int i = uploadIdVo.getObjectKey().lastIndexOf(".");
        String substring = uploadIdVo.getObjectKey().substring(i);
        String objectKey = UUID.randomUUID().toString() + substring;

        multipartUploadsEntity.setObjectKey(objectKey);
        multipartUploadsEntity.setBucketId(name.getId());

        //添加上传者ID
        multipartUploadsEntity.setUploaderId(id);

        multipartUploadsEntity.setStatus(MultipartUploadsEntity.Status.INITIATED);

        this.save(multipartUploadsEntity);

        return multipartUploadsEntity.getUploadId();
    }

    @Override
    public void changeStatus(String uploadId, MultipartUploadsEntity.Status status) {
        this.update(new UpdateWrapper<MultipartUploadsEntity>().set("status", status).eq("upload_id", uploadId));
    }

    @Override
    public MultipartUploadsEntity getByUploadId(String uploadId) {

        //判空处理
        MultipartUploadsEntity entity = this.getOne(new QueryWrapper<MultipartUploadsEntity>().eq("upload_id", uploadId));

        if(entity == null) {
            throw new MultipartUploadsEntityNotExistEsception("MultipartUploadsEntity不存在");
        }

        return entity;
    }

    /**
     * 检查上传单的状态
     * 判断是否有相应的状态
     * 有相应状态返回true
     * 没有返回false
     * @param uploadId
     * @param status
     * @return
     */
    @Override
    public Boolean checkStatus(String uploadId, MultipartUploadsEntity.Status... status) {
        //获取上传单当前的状态，判断是否是ABORTED状态
        MultipartUploadsEntity multipartUploadsEntity = this.getByUploadId(uploadId);

        //判空处理，预防空指针
        if(status == null || status.length == 0) {
            return false;
        }

        for (MultipartUploadsEntity.Status s : status) {
            if (multipartUploadsEntity.getStatus().equals(s)) {
                return true;
            }
        }

        return false;
    }

}