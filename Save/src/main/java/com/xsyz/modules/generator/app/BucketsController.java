package com.xsyz.modules.generator.app;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.R;
import com.xsyz.modules.generator.entity.BucketsEntity;
import com.xsyz.modules.generator.entity.UsersEntity;
import com.xsyz.modules.generator.exception.BucketsException;
import com.xsyz.modules.generator.service.BucketsService;
import com.xsyz.modules.generator.service.UserBucketsService;
import com.xsyz.modules.generator.utils.AuthsUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/user/buckets")
public class BucketsController {

    @Autowired
    private UserBucketsService userBucketsService;

    @Autowired
    private BucketsService bucketsService;

    /**
     * 根据用户ID获取该用户的桶信息
     * 前端使用数据进行地址的拼接，如访问地址为http://{bucketName}.com
     */
    @RequestMapping("/list")
    public R list(HttpServletRequest request) throws JsonProcessingException {

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);
        List<BucketsEntity> list = userBucketsService.list(userInfo.getId());
        return R.ok().put("list", list);
    }

    /**
     * 获取桶信息
     */
    @RequestMapping("/info")
    public R info(HttpServletRequest request,
                  @RequestParam(required = false) String bucketName) {

        String name = AuthsUtils.getBucketName(bucketName, request);

        BucketsEntity buckets = bucketsService.getByName(name);

        return R.ok().put("data",buckets);
    }


    /**
     * 保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody BucketsEntity buckets,
                  HttpServletRequest request) throws JsonProcessingException {

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);
        buckets.setOwnerId(userInfo.getId());

        bucketsService.save(buckets);

        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody BucketsEntity buckets,
                    HttpServletRequest request) throws JsonProcessingException {

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);
        if(!userInfo.getId().equals(buckets.getOwnerId())) {
            //TODO 抛出权限异常
            //TODO 判断acl权限表中是否有权限
            throw new RuntimeException("没有权限修改该桶信息");
        }

        bucketsService.updateById(buckets);

        return R.ok();
    }

    /**
     * 批量删除
     * 用在后台管理系统里，那么域名就是com.xsyz.oss，那么不应该做跨域，同时jar包内不应有相应api
     */
    @RequestMapping("/deleteBatch")
    public R delete(@RequestBody Long[] ids){
        bucketsService.removeByIds(Arrays.asList(ids));

        return R.ok();
    }

    /**
     * 删除方法，需要适配跨域与官网操作
     * @param request
     * @param bucketName
     * @return
     */
    @RequestMapping("/delete")
    public R delete(HttpServletRequest request,
                    @RequestParam(required = false) String bucketName) {
        String name = AuthsUtils.getBucketName(bucketName, request);

        if(!bucketsService.removeByName(name)) {
            throw new BucketsException("删除失败");
        }
        return R.ok();
    }


}