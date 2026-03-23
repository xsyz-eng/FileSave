package com.xsyz.modules.generator.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PartsVo {

//    {
//        "code": 0,
//            "parts": [
//        { "part_number": 1, "etag": "etag1", "size": 5242880 },
//        { "part_number": 2, "etag": "etag2", "size": 5242880 }
//  ]
//    }

    @JsonProperty("part_number")
    private Integer partNumber;
    private String etag;
    private Long size;

}
