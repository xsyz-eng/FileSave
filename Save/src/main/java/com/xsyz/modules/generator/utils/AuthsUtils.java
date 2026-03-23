package com.xsyz.modules.generator.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xsyz.modules.generator.entity.UsersEntity;
import com.xsyz.modules.generator.exception.AccessException;
import jakarta.servlet.http.HttpServletRequest;

public class AuthsUtils {

    public static UsersEntity getUserInfo(HttpServletRequest request) throws JsonProcessingException {
        String userInfo = (String) request.getAttribute("userInfo");

        if(userInfo == null){
            throw new AccessException("用户信息不存在");
        }

        ObjectMapper mapper = new ObjectMapper();
        UsersEntity usersEntity = mapper.readValue(userInfo, UsersEntity.class);
        return usersEntity;
    }

    public static String getBucketName(String bucketName, HttpServletRequest request) {
        String name = (String)request.getAttribute("BucketName");
        if(name == null || name.trim().isEmpty()) {
            name = bucketName;
        }

        if(name == null || name.trim().isEmpty()) {
            throw new AccessException("无法获取正常的桶设置");
        }

        return name;
    }

}
