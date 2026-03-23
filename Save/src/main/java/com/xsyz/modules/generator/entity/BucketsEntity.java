package com.xsyz.modules.generator.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Data;

/**
 *
 *
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
@Data
@TableName("buckets")
public class BucketsEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     *桶ID，主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     *桶名称，全局唯一
     */
    private String name;
    /**
     * 所属用户ID，关联users.id
     */
    private Long ownerId;
    /**
     * 桶默认策略：private私有，public-read公共读，public-read-write公共读写，authenticated-read认证用户可读
     */
    private Policy policy;
    /**
     * 桶容量上限（字节），NULL表示无限制
     */
    private Long quota;
    /**
     *
     */
    @JsonProperty("created_at")
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    public static enum Policy {
        PRIVATE("private"),
        PUBLIC_READ("public-read"),
        PUBLIC_READ_WRITE("public-read-write"),
        AUTHENTICATED_READ("authenticated-read");
        @EnumValue
        private String value;

        Policy(String value) {
            this.value = value;
        }

        @JsonValue
        public String getValue() {
            return this.value;
        }

        @JsonCreator
        public static Policy fromValue(String value) {
            for (Policy policy : Policy.values()) {
                if (policy.value.equals(value)) {
                    return policy;
                }
            }
            throw new IllegalArgumentException("无效的 Policy 值：" + value);
        }
    }


}
