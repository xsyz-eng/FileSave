package com.xsyz.modules.generator.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xsyz.modules.generator.entity.BucketsEntity;
import com.xsyz.modules.generator.entity.UsersEntity;
import com.xsyz.modules.generator.service.BucketsService;
import com.xsyz.modules.generator.service.UserBucketsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserBucketsServiceImpl implements UserBucketsService {

    @Autowired
    private BucketsService bucketsService;

    @Override
    public List<BucketsEntity> list(Long id) {

        return bucketsService.list(new QueryWrapper<BucketsEntity>().eq("owner_id", id));
    }
}
