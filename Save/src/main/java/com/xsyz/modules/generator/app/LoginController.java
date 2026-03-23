package com.xsyz.modules.generator.app;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.xsyz.common.utils.R;
import com.xsyz.modules.generator.service.LoginService;
import com.xsyz.modules.generator.vo.RegisterResponseVo;
import com.xsyz.modules.generator.vo.AuthVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class LoginController {

    @Autowired
    private LoginService loginService;

    @PostMapping("/register")
    public R register(@RequestBody AuthVo authVo) {

        RegisterResponseVo register = loginService.register(authVo);

        return R.ok().put("data", register);
    }

    @PostMapping("/login")
    public R login(@RequestBody AuthVo authVo) throws JsonProcessingException {
        String token = loginService.login(authVo);

        return R.ok().put("token", token);
    }


}
