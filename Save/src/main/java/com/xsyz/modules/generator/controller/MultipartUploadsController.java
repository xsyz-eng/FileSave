package com.xsyz.modules.generator.controller;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xsyz.modules.generator.entity.MultipartUploadsEntity;
import com.xsyz.modules.generator.service.MultipartUploadsService;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.R;



/**
 * 
 *
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
@RestController
@RequestMapping("/multipartuploads")
public class MultipartUploadsController {
    @Autowired
    private MultipartUploadsService multipartUploadsService;

    /**
     * 列表
     */
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params){
        PageUtils page = multipartUploadsService.queryPage(params);

        return R.ok().put("page", page);
    }


    /**
     * 信息
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
		MultipartUploadsEntity multipartUploads = multipartUploadsService.getById(id);

        return R.ok().put("multipartUploads", multipartUploads);
    }

    /**
     * 保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody MultipartUploadsEntity multipartUploads){
		multipartUploadsService.save(multipartUploads);
        String uploadId = multipartUploads.getUploadId();
        return R.ok().put("uploadId", uploadId);
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody MultipartUploadsEntity multipartUploads){
		multipartUploadsService.updateById(multipartUploads);

        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
		multipartUploadsService.removeByIds(Arrays.asList(ids));

        return R.ok();
    }

}
