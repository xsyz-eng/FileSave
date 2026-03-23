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
@TableName("audit_log")
public class AuditLogEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@TableId
	private Long id;
	/**
	 * 
	 */
	private Long userId;
	/**
	 * 
	 */
	private String action;
	/**
	 * 
	 */
	private String resource;
	/**
	 * 
	 */
	private Integer status;
	/**
	 * 
	 */
	private String errorCode;
	/**
	 * 
	 */
	private String ip;
	/**
	 * 
	 */
	private String userAgent;
	/**
	 * 
	 */
	private String requestId;
	/**
	 * 
	 */
	private Integer duration;
	/**
	 * 
	 */
	private Date createdAt;

}
