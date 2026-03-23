package com.xsyz.modules.generator.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.xsyz.modules.generator.service.LoginService;
import com.xsyz.modules.generator.vo.AuthVo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LoginServiceImplTest {

    @Autowired
    private LoginService loginService;

    @Test
    void register() {
        AuthVo authVo = new AuthVo();
        authVo.setUsername("alice-tom");
        authVo.setPassword("password123");
        loginService.register(authVo);
    }

    @Test
    void login() throws JsonProcessingException {
        AuthVo authVo = new AuthVo();
        authVo.setUsername("alice-tom");
        authVo.setPassword("password123");
        System.out.println(loginService.login(authVo));
    }

}