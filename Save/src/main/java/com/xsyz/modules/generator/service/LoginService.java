package com.xsyz.modules.generator.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.xsyz.modules.generator.vo.RegisterResponseVo;
import com.xsyz.modules.generator.vo.AuthVo;

public interface LoginService {
    RegisterResponseVo register(AuthVo authVo);

    String login(AuthVo authVo) throws JsonProcessingException;
}
