package com.xsyz.modules.generator.app;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.xsyz.common.utils.R;
import com.xsyz.modules.generator.entity.AclRulesEntity;
import com.xsyz.modules.generator.entity.BucketsEntity;
import com.xsyz.modules.generator.entity.CorsConfigsEntity;
import com.xsyz.modules.generator.entity.UsersEntity;
import com.xsyz.modules.generator.exception.BucketsException;
import com.xsyz.modules.generator.service.AclService;
import com.xsyz.modules.generator.service.BucketsService;
import com.xsyz.modules.generator.service.CorsConfigsService;
import com.xsyz.modules.generator.utils.AuthsUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/corsconfigs")
public class CorsConfigsController {

    @Autowired
    private CorsConfigsService corsConfigsService;

    @Autowired
    private BucketsService bucketsService;

    @Autowired
    private AclService aclService;

    /**
     * 需要适配跨域与官网
     * 获取某一个桶的cors配置
     * 当bucketName时，为官网操作；否之，跨域操作，使用request中的属性
     */
    @PostMapping("/list")
    public R getBucketCorsConfigs(@RequestParam(required = false) String bucketName,
            HttpServletRequest request) throws JsonProcessingException {

        String name = AuthsUtils.getBucketName(bucketName, request);

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);
        BucketsEntity bucket = bucketsService.getByName(name);
        check(userInfo, bucket.getId());

        //TODO 根据桶获取当前用户是否有操作权限
        //acl表和bucket表中获取是否有权限，是否是拥有者
        List<CorsConfigsEntity> list = corsConfigsService.getByBucketId(bucket.getId());

        return R.ok().put("data", list);
    }

    private void check(UsersEntity userInfo, Long bucketId) {

        BucketsEntity buckets = bucketsService.getById(bucketId);

        if(buckets == null) {
            throw new BucketsException("桶不存在");
        }

        if(userInfo.getId() != buckets.getOwnerId()) {
            List<AclRulesEntity> list = aclService.getByUserIdAndBucketId(userInfo.getId(), buckets.getId());
            if(list == null || list.isEmpty()) {
                throw new BucketsException("没有权限");
            }
        }

        //全部通过，说明有权限
    }

    /**
     * 修改某一个桶的cors配置
     */
    @PostMapping("/modify")
    public R modifyBucketCorsConfigs(@RequestBody CorsConfigsEntity corsConfigs) {
        corsConfigsService.updateById(corsConfigs);

        return R.ok();
    }

    /**
     * 新建一个桶的cors配置
     */
    @PostMapping("/add")
    public R addBucketCorsConfigs(@RequestBody CorsConfigsEntity corsConfigs){
        corsConfigsService.save(corsConfigs);
        return R.ok();

    }

    /**
     * 删除某一条的cors配置
     */
    @PostMapping("/delete/{corsConfigs_id}")
    public R delete(@PathVariable("corsConfigs_id") Long id) {
        //TODO 根据桶获取当前用户是否有操作权限，判断删除的cors配置是否属于这个桶
        //acl表和bucket表中获取是否有权限，是否是拥有者
        corsConfigsService.removeById(id);
        return R.ok();
    }

    /**
     * 删除某一个桶的所有cors配置
     */
    @PostMapping("/deleteAll")
    public R deleteAll(@RequestParam(required = false) String bucketName,
                       HttpServletRequest request) {
        //TODO 根据桶获取当前用户是否有操作权限
        //acl表和bucket表中获取是否有权限，是否是拥有者

        String name = AuthsUtils.getBucketName(bucketName, request);
        BucketsEntity byName = bucketsService.getByName(name);
        Long bucketId = byName.getId();

        corsConfigsService.deleteByBucketId(bucketId);
        return R.ok();
    }


}
