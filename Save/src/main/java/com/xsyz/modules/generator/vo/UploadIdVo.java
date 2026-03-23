package com.xsyz.modules.generator.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class UploadIdVo {
    @JsonProperty("bucket_name")
    private String bucketName;
    @JsonProperty("object_key")
    private String objectKey;
    @JsonProperty("content_type")
    private String contentType;
    private String metadata;
    @JsonProperty("total_parts")
    private Integer totalParts;


//未启动，由于有了@Data会被屏蔽掉
//    @JsonProperty("metadata")
//    public void setMetadataFromJson(String metadata) {
//        // Jackson 会自动处理
//        this.metadata = metadata;
//    }
}
