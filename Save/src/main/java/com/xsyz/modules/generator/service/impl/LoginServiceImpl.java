package com.xsyz.modules.generator.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xsyz.modules.generator.entity.UsersEntity;
import com.xsyz.modules.generator.exception.AccessException;
import com.xsyz.modules.generator.exception.UserException;
import com.xsyz.modules.generator.service.LoginService;
import com.xsyz.modules.generator.service.UsersService;
import com.xsyz.modules.generator.utils.KeyUtils;
import com.xsyz.modules.generator.vo.RegisterResponseVo;
import com.xsyz.modules.generator.vo.AuthVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private UsersService usersService;

    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
    private ObjectMapper mapper = new ObjectMapper();

    @Override
    public RegisterResponseVo register(AuthVo authVo) {

        UsersEntity username = usersService.getOne(new QueryWrapper<UsersEntity>().eq("username", authVo.getUsername()));
        if(username != null) {
            //提示用户已存在
            throw new UserException("用户已经存在");
        }

        String password = authVo.getPassword();


        //$2a$10$wpLmRWsARrRedgLj7VF5Ler0MYg61UfqSCZr0KM1X8H.pXmdxBrXy
        //$2a$10$piTumhXCfGTzp8YmxMBVTOcE.s1JqwGu5BwmMESX2byOkuQtPXmEG
        String encode = bCryptPasswordEncoder.encode(password);
        System.out.println(encode);

        String secreKey = KeyUtils.generateSecretKey();
        String accessKey = "";
        //循环重试，最多10次，避免生成重复的access_key
        for(int i = 0; i < 10; i ++) {
            String key = KeyUtils.generateAccessKey();
            if(!usersService.exists(new QueryWrapper<UsersEntity>().eq("access_key", key))) {
                //如果这个key不存在于数据库中
                //那么这个key可用
                accessKey = key;
                break;
            }
        }

        if(accessKey.isEmpty()) {
            //提示无法正常生成accessKey，提醒重试
            throw new AccessException("生成access_key失败");
        }


        UsersEntity usersEntity = new UsersEntity();
        usersEntity.setAccessKey(accessKey);
        usersEntity.setSecretKey(secreKey);
        usersEntity.setPasswordHash(encode);
        usersEntity.setUsername(authVo.getUsername());

        usersService.save(usersEntity);


        RegisterResponseVo registerResponseVo = new RegisterResponseVo();
        registerResponseVo.setId(usersEntity.getId());
        registerResponseVo.setUsername(usersEntity.getUsername());
        registerResponseVo.setAccessKey(usersEntity.getAccessKey());
        registerResponseVo.setSecretKey(usersEntity.getSecretKey());
        registerResponseVo.setCreatedAt(String.valueOf(usersEntity.getCreatedAt()));


        System.out.println(usersEntity);

//        校验
//        boolean matches = bCryptPasswordEncoder.matches(password, "$2a$10$wpLmRWsARrRedgLj7VF5Ler0MYg61UfqSCZr0KM1X8H.pXmdxBrXy");
//        System.out.println(matches);

        return registerResponseVo;
    }

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${Auth.pre}")
    private String pre;

    @Override
    public String login(AuthVo authVo) throws JsonProcessingException {

        UsersEntity user = usersService.getOne(new QueryWrapper<UsersEntity>().eq("username", authVo.getUsername()));
        if(user == null) {
            //抛出用户登录异常
            throw new UserException("用户登录异常");
        }

        if (!bCryptPasswordEncoder.matches(authVo.getPassword(), user.getPasswordHash())) {
            //抛出用户登录异常
            throw new UserException("用户登录异常");
        }
        String authKey = pre + "auth: " + user.getId();
        String s = redisTemplate.opsForValue().get(authKey);
        if(s != null) {
            System.out.println("用户已登录");
            System.out.println(s);
            return s;
        }

        System.out.println("用户未登录");
        //未登录用户生成auth: auth: {userid}与auth: token: {token}两个数据存储与redis中
        String token = UUID.randomUUID().toString().replace("-", "");

        //设置auth: auth: {uesrid}用以判断当前用户是否登录，防止重复登录，
        redisTemplate.opsForValue().set(authKey, token, 30, TimeUnit.MINUTES);

        String userJson = mapper.writeValueAsString(user);

        String tokenKey = pre + "token: " + token;
        //设置auth: token: {token}用以表示当前用户信息
        redisTemplate.opsForValue().set(tokenKey, userJson, 30, TimeUnit.MINUTES);

        return token;
    }


}
