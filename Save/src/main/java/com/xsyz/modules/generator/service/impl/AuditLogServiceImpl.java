package com.xsyz.modules.generator.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.Query;

import com.xsyz.modules.generator.dao.AuditLogDao;
import com.xsyz.modules.generator.entity.AuditLogEntity;
import com.xsyz.modules.generator.service.AuditLogService;


@Service("auditLogService")
public class AuditLogServiceImpl extends ServiceImpl<AuditLogDao, AuditLogEntity> implements AuditLogService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<AuditLogEntity> page = this.page(
                new Query<AuditLogEntity>().getPage(params),
                new QueryWrapper<AuditLogEntity>()
        );

        return new PageUtils(page);
    }

}