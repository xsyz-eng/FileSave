package com.xsyz.modules.generator.app;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.xsyz.common.utils.R;
import com.xsyz.modules.generator.entity.AclRulesEntity;
import com.xsyz.modules.generator.entity.BucketsEntity;
import com.xsyz.modules.generator.entity.ObjectsEntity;
import com.xsyz.modules.generator.entity.UsersEntity;
import com.xsyz.modules.generator.exception.AccessException;
import com.xsyz.modules.generator.service.AclRulesService;
import com.xsyz.modules.generator.service.AclService;
import com.xsyz.modules.generator.service.BucketsService;
import com.xsyz.modules.generator.service.ObjectsService;
import com.xsyz.modules.generator.utils.AuthsUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/acl")
public class AclController {

    @Autowired
    private AclService aclService;

    @Autowired
    private BucketsService bucketsService;

    @Autowired
    private ObjectsService objectsService;

    @Autowired
    private AclRulesService aclRulesService;

    private final String User = "user";
    private final String Group = "group";
    private final String All = "*";

    private final String Object = "object";
    private final String Bucket = "bucket";

    @PostMapping("/rules/create")
    public R rules(@RequestBody AclRulesEntity aclRules,
                   HttpServletRequest request) throws JsonProcessingException {

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);

        check(userInfo, aclRules, AclRulesEntity.Permission.FULL_CONTROL);

        aclService.save(aclRules);
        return R.ok("保存成功").put("data", aclRules);
    }

    private void check(UsersEntity userInfo, AclRulesEntity aclRules, AclRulesEntity.Permission status) {
        if(Object.equals(aclRules.getResourceType().getValue())) {

            ObjectsEntity objectsEntity = objectsService.getById(aclRules.getResourceId());
            if(objectsEntity == null) {
                throw new AccessException("对象不存在");
            }

            BucketsEntity entity = bucketsService.getById(objectsEntity.getBucketId());
            bucketCheck(entity);
            //如果申请权限新acl的人不是资源的所有者的话，需要判断该人是否有该资源的控制权限
            if(userInfo.getId() != entity.getOwnerId()) {

                permissionCheck(userInfo, entity, aclRules, status);

            }
        } else {
            BucketsEntity entity = bucketsService.getById(aclRules.getResourceId());
            bucketCheck(entity);

            if(userInfo.getId() != entity.getOwnerId()) {
                permissionCheck(userInfo, entity, aclRules, status);
            }
        }
    }

    private void permissionCheck(UsersEntity userInfo, BucketsEntity entity, AclRulesEntity aclRules, AclRulesEntity.Permission status) {
        QueryWrapper<AclRulesEntity> wrapper = new QueryWrapper<>();
        wrapper.eq("resource_type", aclRules.getResourceType());
        wrapper.eq("resource_id", aclRules.getResourceId());
        wrapper.and(a -> {
            //TODO 修改，等有了组表进行修改，先不要使用用户组进行测试
            a.eq("grantee_type", Group).eq("grantee_id", entity.getOwnerId());
        }).or().and(a -> {
            a.eq("grantee_type", User).eq("grantee_id", userInfo.getId());
        }).or().and(a -> {
            a.eq("grantee_type", All);
        });
        wrapper.eq("permission", status);
        AclRulesEntity one = aclRulesService.getOne(wrapper);

        if(one == null) {
            throw new AccessException("没有权限");
        }
    }

    private void bucketCheck(BucketsEntity entity) {
        if(entity == null) {
            throw new AccessException("Bucket不存在");
        }
    }

    @PostMapping("/rules/{id}/update")
    public R updateRules(@PathVariable("id") Long aclId,
                         @RequestBody AclRulesEntity NewAclRules,
                         HttpServletRequest request) throws JsonProcessingException {

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);
        AclRulesEntity oldAclRules = aclRulesService.getById(aclId);
        check(userInfo, oldAclRules, AclRulesEntity.Permission.FULL_CONTROL);

        NewAclRules.setId(aclId);
        aclService.update(NewAclRules);
        return R.ok("更新成功").put("data", NewAclRules);
    }

    @PostMapping("rules/{id}/delete")
    public R delete(@PathVariable("id") String id,
                    HttpServletRequest request
    ) throws JsonProcessingException {

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);
        AclRulesEntity aclRules = aclRulesService.getById(id);
        check(userInfo, aclRules, AclRulesEntity.Permission.FULL_CONTROL);

        aclService.delete(id);

        return R.ok();
    }


    //TODO 将事务放到service中，不要在controller里
    @PostMapping("/rules/delete/batch")
    @Transactional
    public R delete(@RequestBody String[] ids,
                    HttpServletRequest request) throws JsonProcessingException {

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);

        Arrays.stream(ids).forEach(id -> {
            AclRulesEntity aclRules = aclRulesService.getById(id);
            check(userInfo, aclRules, AclRulesEntity.Permission.FULL_CONTROL);
            aclService.delete(id);
        });
        return R.ok();
    }


    //TODO 获取用户下的所有acl权限，根据map中的条件
    @GetMapping("/rules/list")
    public R rules(@RequestParam Map<String, String> map) {

        List<AclRulesEntity> list = aclService.list(map);

        return R.ok().put("data", list);

    }


    @GetMapping("/rules/{id}")
    public R rules(@PathVariable("id") Long id) {
        AclRulesEntity aclRules = aclRulesService.getById(id);
        return R.ok().put("data", aclRules);
    }

}
