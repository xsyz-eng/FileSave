package com.xsyz.modules.generator.controller;

import java.util.Arrays;
import java.util.Map;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xsyz.modules.generator.entity.PresignedUrlsEntity;
import com.xsyz.modules.generator.service.PresignedUrlsService;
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
@RequestMapping("/presignedurls")
public class PresignedUrlsController {
    @Autowired
    private PresignedUrlsService presignedUrlsService;

    /**
     * 列表
     */
    @RequestMapping("/list")

    public R list(@RequestParam Map<String, Object> params){
        PageUtils page = presignedUrlsService.queryPage(params);

        return R.ok().put("page", page);
    }


    /**
     * 信息
     */
    @RequestMapping("/info/{id}")

    public R info(@PathVariable("id") Long id){
		PresignedUrlsEntity presignedUrls = presignedUrlsService.getById(id);

        return R.ok().put("presignedUrls", presignedUrls);
    }

    /**
     * 保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody PresignedUrlsEntity presignedUrls){
		presignedUrlsService.save(presignedUrls);

        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody PresignedUrlsEntity presignedUrls){
		presignedUrlsService.updateById(presignedUrls);

        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")

    public R delete(@RequestBody Long[] ids){
		presignedUrlsService.removeByIds(Arrays.asList(ids));

        return R.ok();
    }

}
