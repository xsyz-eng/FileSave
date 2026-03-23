package com.xsyz.modules.generator.app;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.xsyz.common.utils.R;
import com.xsyz.modules.generator.entity.CorsConfigsEntity;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.connector.Request;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class CorsConfigsControllerTest {

    @Autowired
    private CorsConfigsController corsConfigsController;

    @Test
    void getBucketCorsConfigs() throws JsonProcessingException {
//        Long bucketId = 1L;
//        Request request = new Request(new Connector());
//        R r = corsConfigsController.getBucketCorsConfigs(request);
//        System.out.println(r);
    }

    @Test
    void add() {
        CorsConfigsEntity corsConfigs = new CorsConfigsEntity();
        corsConfigs.setBucketId(4L);
        corsConfigs.setAllowedOriginsList(Arrays.asList("*"));
        corsConfigs.setAllowedMethodsList(Arrays.asList("GET", "POST", "PUT", "DELETE"));
        corsConfigs.setAllowedHeadersList(Arrays.asList("*"));
        corsConfigs.setExposeHeadersList(Arrays.asList("*"));
        corsConfigs.setMaxAgeSeconds(86400);
        R r = corsConfigsController.addBucketCorsConfigs(corsConfigs);
        System.out.println(r);

    }

    @Test
    void modify() {
        CorsConfigsEntity corsConfigs = new CorsConfigsEntity();
        corsConfigs.setId(2L);
        corsConfigs.setBucketId(1L);
        corsConfigs.setAllowedOriginsList(Arrays.asList("*"));
        corsConfigs.setAllowedMethodsList(Arrays.asList("GET", "POST", "PUT", "DELETE"));
        corsConfigs.setAllowedHeadersList(Arrays.asList("*"));
        corsConfigs.setExposeHeadersList(Arrays.asList("*"));
        corsConfigs.setMaxAgeSeconds(86400);
        R r = corsConfigsController.modifyBucketCorsConfigs(corsConfigs);
        System.out.println(r);
    }

    @Test
    void delete() {
        Long id = 2L;
        R r = corsConfigsController.delete(id);
        System.out.println(r);
    }

//    @Test
//    void delteAll() {
//        Long bucketId = 4L;
//        R r = corsConfigsController.deleteAll(null);
//        System.out.println(r);
//    }



}