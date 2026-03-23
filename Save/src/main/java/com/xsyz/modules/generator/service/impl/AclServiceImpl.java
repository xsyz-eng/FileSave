package com.xsyz.modules.generator.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xsyz.modules.generator.entity.AclRulesEntity;
import com.xsyz.modules.generator.exception.AclRulesException;
import com.xsyz.modules.generator.service.AclRulesService;
import com.xsyz.modules.generator.service.AclService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AclServiceImpl implements AclService {

    @Autowired
    private AclRulesService aclRulesService;

    @Override
    public void save(AclRulesEntity aclRules) {
        boolean save = aclRulesService.save(aclRules);
        if(!save) {
            throw new AclRulesException("保存失败");
        }
    }

    @Override
    public void update(AclRulesEntity aclRules) {
        if(!aclRulesService.updateById(aclRules)) {
            throw new AclRulesException("更新失败");
        }
    }

    @Override
    public void delete(String id) {
        aclRulesService.removeById(id);
    }

    @Override
    public List<AclRulesEntity> list(Map<String, String> map) {

        String resourceType = map.get("resource_type");
        String resourceId = map.get("resource_id");
        String granteeType = map.get("grantee_type");

        QueryWrapper<AclRulesEntity> wrapper = new QueryWrapper<>();
        if(resourceType != null) {
            wrapper.eq("resource_type", resourceType);

            if(resourceId != null) {
                wrapper.eq("resource_id", resourceId);
            }
        }

        if(granteeType != null) {
            wrapper.eq("grantee_type", granteeType);
        }

        return aclRulesService.list(wrapper);
    }

    @Override
    public List<AclRulesEntity> getByUserIdAndBucketId(Long userId, Long bucketId) {
        QueryWrapper<AclRulesEntity> wrapper = new QueryWrapper<>();
        wrapper.eq("resource_type", AclRulesEntity.ResourceType.BUCKET);
        wrapper.eq("resource_id", bucketId);
        wrapper.eq("grantee_type", AclRulesEntity.GranteeType.USER);
        wrapper.eq("grantee_id", userId);
        wrapper.eq("permission", AclRulesEntity.Permission.FULL_CONTROL);

        List<AclRulesEntity> list = aclRulesService.list(wrapper);

        return list;
    }
}
