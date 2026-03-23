package com.xsyz.modules.generator.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.modules.generator.entity.ObjectsEntity;
import com.xsyz.modules.generator.entity.UploadPartsEntity;
import com.xsyz.modules.generator.vo.PartsVo;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 
 *
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
public interface UploadPartsService extends IService<UploadPartsEntity> {

    PageUtils queryPage(Map<String, Object> params);

    UploadPartsEntity saveParts(String uploadId, Integer partNumber, MultipartFile uploadFile) throws IOException;

    ObjectsEntity removeAndMergeParts(String uploadId, List<UploadPartsEntity> list, File target) throws IOException;

    List<PartsVo> getPartsVo(String uploadId);
}

