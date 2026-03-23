package com.xsyz.modules.generator.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.Date;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.util.JSONPObject;
import lombok.Data;
import org.apache.ibatis.io.ResolverUtil;

/**
 * 
 * 
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
@Data
@TableName("objects")
public class ObjectsEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键ID
	 */
	@TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 桶id
	 */
	private Long bucketId;
	/**
	 * 键，文件名
	 */
	private String objectsKey;
	/**
	 * 文件大小
	 */
	private Long size;
	/**
	 * 文件类型
	 */
	private String contentType;
	/**
	 * 文件完整md5校验
	 */
	private String etag;
	/**
	 * 文件存储路径
	 */
	private String storageLocation;
	/**
	 * 存储类型：local本地，minio，oss等
	 */
	private String storageType;
	/**
	 * 版本号（若开启版本控制）
	 */
	private Integer version;
	/**
	 * 自定义信息
	 */
	private String metadata;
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
