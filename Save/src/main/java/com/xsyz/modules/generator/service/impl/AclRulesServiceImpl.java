package com.xsyz.modules.generator.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.Query;

import com.xsyz.modules.generator.dao.AclRulesDao;
import com.xsyz.modules.generator.entity.AclRulesEntity;
import com.xsyz.modules.generator.service.AclRulesService;


@Service("aclRulesService")
public class AclRulesServiceImpl extends ServiceImpl<AclRulesDao, AclRulesEntity> implements AclRulesService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<AclRulesEntity> page = this.page(
                new Query<AclRulesEntity>().getPage(params),
                new QueryWrapper<AclRulesEntity>()
        );

        return new PageUtils(page);
    }

}