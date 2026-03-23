package com.xsyz.modules.generator.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.lang.reflect.Type;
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
@TableName("upload_parts")
public class UploadPartsEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 
	 */
	private String uploadId;
	/**
	 * 
	 */
	private Integer partNumber;
	/**
	 * 
	 */
	private String etag;
	/**
	 * 
	 */
	private Long size;
	/**
	 * 
	 */
	private String storageLocation;
	/**
	 * 
	 */
	@TableField(fill = FieldFill.INSERT, value = "created_at")
	private Date createdAt;

}
