package com.xsyz.modules.generator.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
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
@TableName("acl_rules")
public class AclRulesEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 资源类型：bucket或object
	 */
	private ResourceType resourceType;
	/**
	 * 资源ID（bucket_id或object_id）
	 */
	private Long resourceId;
	/**
	 * 被授权者类型：user用户，group用户组，*所有人
	 */
	private GranteeType granteeType;
	/**
	 * 被授权者标识（用户ID或组名）
	 */
	private String granteeId;
	/**
	 * 权限：READ读，WRITE写，FULL_CONTROL完全控制
	 */
	private Permission permission;
	/**
	 * 权限过期时间，NULL表示永不过期，默认一天有效期
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(fill = FieldFill.INSERT)
	private Date expiresAt;
	/**
	 * 创建时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(fill = FieldFill.INSERT)
	private Date createdAt;

	/**
	 * 枚举类
	 */
	public enum ResourceType {
		BUCKET("bucket"),
		OBJECT("object");

		@EnumValue
		private String value;

		ResourceType(String value) {
			this.value = value;
		}

		@JsonValue
		public String getValue() {
			return value;
		}

		@JsonCreator
		public static ResourceType fromValue(String value) {
			for (ResourceType type : ResourceType.values()) {
				if (type.getValue().equals(value)) {
					return type;
				}
			}
			throw new IllegalArgumentException("无效的 Policy 值：" + value);
		}
	}

	public enum GranteeType {
		USER("user"),
		GROUP("group"),
		ALL("*");

		@EnumValue
		private String value;

		GranteeType(String value) {
			this.value = value;
		}

		@JsonValue
		public String getValue() {
			return value;
		}

		@JsonCreator
		public GranteeType fromValue(String value) {
			for (GranteeType type : GranteeType.values()) {
				if (type.getValue().equals(value)) {
					return type;
				}
			}
			throw new IllegalArgumentException("无效的 Policy 值：" + value);
		}
	}

	public enum Permission {
		READ,
		WRITE,
		FULL_CONTROL;

	}

}
