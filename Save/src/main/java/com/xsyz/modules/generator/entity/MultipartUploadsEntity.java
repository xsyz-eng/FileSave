package com.xsyz.modules.generator.entity;

import com.baomidou.mybatisplus.annotation.*;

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
@TableName("multipart_uploads")
public class MultipartUploadsEntity implements Serializable {
	private static final long serialVersionUID = 1L;
	/**
	 * 上传任务ID，UUID格式
	 */
	@TableId(value = "upload_id", type = IdType.ASSIGN_UUID)
	private String uploadId;

	/**
	 * 桶ID，关联buckets.id
	 */
	@TableField("bucket_id")
	private Long bucketId;
	/**
	 * 对象键
	 */
	@TableField("object_key")
	private String objectKey;
	/**
	 * 内容类型
	 */
	@TableField("content_type")
	private String contentType; // content_type
	/**
	 * 元数据，JSON
	 */
	@TableField("metadata")
	private String metadata; // metadata JSON
	/**
	 * 上传者用户ID，关联users.id
	 */
	@TableField("uploader_id")
	private Long uploaderId;

	/**
	 * 总分片数（可选）
	 */
	@TableField("total_parts")
	private Integer totalParts;

	/**
	 * 已上传的分片信息，JSON数组
	 * 例如：[1,3,5] 或带etag的对象数组
	 * 如需自动处理JSON映射，可配合 JacksonTypeHandler 使用
	 */
	@TableField("uploaded_parts")
	private String uploadedParts;

	/**
	 * 任务状态
	 */
	@TableField("status")
	private Status status;

	/**
	 * 创建时间
	 */
	@TableField(value = "created_at", fill = FieldFill.INSERT)
	private Date createdAt;

	/**
	 * 任务过期时间（用于自动清理）
	 */
	@TableField(value = "expires_at", fill = FieldFill.INSERT)
	private Date expiresAt;

	public static enum Status {
		INITIATED("initiated"),
		UPLOADING("uploading"),
		COMPLETED("completed"),
		ABORTED("aborted");

		@EnumValue
		private String value;

		private Status(String value) {
			this.value = value;
		}
	}


}
