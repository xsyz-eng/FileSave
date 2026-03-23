package com.xsyz.modules.generator.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 
 * 
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
@Data
@TableName("presigned_urls")
public class PresignedUrlsEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@TableId
	private Long id;
	/**
	 * 
	 */
	private String bucketName;
	/**
	 * 
	 */
	private String objectKey;
	/**
	 * 
	 */
	private String token;
	/**
	 * 
	 */
	private String method;
	/**
	 * 
	 */
	private Date expiresAt;
	/**
	 * 
	 */
	private Date createdAt;

}
