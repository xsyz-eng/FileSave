package com.xsyz.modules.generator.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import org.apache.ibatis.annotations.Insert;

/**
 * 
 * 
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
@Data
@TableName("users")
public class UsersEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 用户ID，主键
	 */
	@TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 用户名，唯一
	 */
	private String username;
	/**
	 * 登录密码的哈希值（用于浏览器登录，可选）
	 */
	private String passwordHash;
	/**
	 * 访问密钥ID（用于签名认证）
	 */
	private String accessKey;
	/**
	 * 访问密钥秘钥（加密存储）
	 */
	private String secretKey;
	/**
	 * 状态：1-正常，0-禁用
	 */
	private Integer status;
	/**
	 * 创建时间
	 */
	@TableField(fill = FieldFill.INSERT)
	private Date createdAt;
	/**
	 * 更新时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updatedAt;

}
