package com.xsyz.modules.generator.controller;

import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.R;
import com.xsyz.modules.generator.entity.AclRulesEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootTest
class AclRulesControllerTest {

    @Autowired
    private AclRulesController aclRulesController;

    @Test
    public void list() {
        Map<String, Object> objectObjectHashMap = new HashMap<>();
        objectObjectHashMap.put("page", "1");
        R list = aclRulesController.list(objectObjectHashMap);
        PageUtils page = (PageUtils) list.get("page");
        List<?> list1 = page.getList();
        System.out.println(list1);
    }

    @Test
    public void info() {
        R info = aclRulesController.info(1L);
        AclRulesEntity aclRules = (AclRulesEntity) info.get("aclRules");
        System.out.println(aclRules);
    }

    @Test
    public void save() {
        AclRulesEntity aclRules = new AclRulesEntity();
        aclRules.setResourceType(AclRulesEntity.ResourceType.BUCKET);
        aclRules.setResourceId(1L);
        aclRules.setGranteeType(AclRulesEntity.GranteeType.USER);
        aclRules.setPermission(AclRulesEntity.Permission.READ);
        aclRulesController.save(aclRules);
    }

    @Test
    public void update() {
        AclRulesEntity aclRules = new AclRulesEntity();
        aclRules.setId(3L);
        aclRules.setResourceType(AclRulesEntity.ResourceType.BUCKET);
        aclRules.setResourceId(2L);
        aclRules.setGranteeType(AclRulesEntity.GranteeType.USER);
        aclRules.setPermission(AclRulesEntity.Permission.READ);
        aclRulesController.update(aclRules);
    }

    @Test
    public void delete() {
        aclRulesController.delete(new Long[]{3L});
    }

}