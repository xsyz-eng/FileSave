package com.xsyz.modules.generator.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RegisterResponseVo {

    private Long id;
    private String username;
    @JsonProperty("access_key")
    private String accessKey;
    @JsonProperty("secret_key")
    private String secretKey;
    @JsonProperty("created_at")
    private String createdAt;

}
