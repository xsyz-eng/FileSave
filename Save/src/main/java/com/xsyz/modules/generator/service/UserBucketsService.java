package com.xsyz.modules.generator.service;

import com.xsyz.modules.generator.entity.BucketsEntity;
import com.xsyz.modules.generator.entity.UsersEntity;

import java.util.List;

public interface UserBucketsService {
    List<BucketsEntity> list(Long id);
}
