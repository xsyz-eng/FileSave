package com.xsyz.modules.generator.service;

import com.xsyz.modules.generator.entity.AclRulesEntity;

import java.awt.*;
import java.util.List;
import java.util.Map;

public interface AclService {
    void save(AclRulesEntity aclRules);

    void update(AclRulesEntity aclRules);

    void delete(String id);

    List<AclRulesEntity> list(Map<String, String> map);

    List<AclRulesEntity> getByUserIdAndBucketId(Long userId, Long bucketId);
}
