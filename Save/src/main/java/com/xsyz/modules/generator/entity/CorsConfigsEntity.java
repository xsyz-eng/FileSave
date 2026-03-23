package com.xsyz.modules.generator.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * CORS配置表
 */
@Data
@TableName("cors_configs")
public class CorsConfigsEntity {

	/**
	 * 主键自增
	 */
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 桶ID，关联buckets.id
	 */
	private Long bucketId;

	/**
	 * 允许的域名数组，JSON格式，如 ["https://example.com"]
	 * java中存储使用的是string，取出来是List<string>
	 */
	private String allowedOrigins;

	/**
	 * 允许的HTTP方法数组，JSON格式，如 ["GET","PUT"]
	 */
	private String allowedMethods;

	/**
	 * 允许的请求头数组，JSON格式，如 ["Content-Type"]
	 */
	private String allowedHeaders;

	/**
	 * 暴露给客户端的响应头数组，JSON格式
	 */
	private String exposeHeaders;

	/**
	 * 预检结果缓存时间（秒）
	 */
	private Integer maxAgeSeconds;

	/**
	 * 更新时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updatedAt;

	// 以下为辅助方法，方便将JSON字符串转换为Java对象（使用Jackson）
	// 注意：需要在pom.xml中添加jackson依赖，或使用其他JSON库
	// 使用时注意空值处理
	public List<String> getAllowedOriginsList() {
		return convert(allowedOrigins, String.class);
	}

	private <T> List<T> convert(String json, Class<T> clazz){

		if (json == null || json.isEmpty()) {
			return new ArrayList<>();
		}
		try {
			ObjectMapper mapper = new ObjectMapper();
			return mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(List.class, clazz));
		} catch (Exception e) {
			return new ArrayList<>();
		}
	}

	public List<String> getAllowedMethodsList() {
		return convert(allowedMethods, String.class);
	}

	public List<String> getAllowedHeadersList() {
		return convert(allowedHeaders, String.class);
	}

	public List<String> getExposeHeadersList() {
		return convert(exposeHeaders, String.class);
	}


	// 自定义 setter，自动将普通字符串转换为 JSON 数组
	public void setAllowedOrigins(String allowedOrigins) {
		this.allowedOrigins = normalizeToJsonArray(allowedOrigins);
	}

	public void setAllowedMethods(String allowedMethods) {
		this.allowedMethods = normalizeToJsonArray(allowedMethods);
	}

	public void setAllowedHeaders(String allowedHeaders) {
		this.allowedHeaders = normalizeToJsonArray(allowedHeaders);
	}

	// 辅助方法：将输入转换为 JSON 数组字符串
	private String normalizeToJsonArray(String input) {
		if (input == null || input.trim().isEmpty()) {
			return "[]";
		}
		// 尝试解析为 JSON 数组，如果成功则原样返回
		ObjectMapper objectMapper = new ObjectMapper();
		try {
			objectMapper.readValue(input, new TypeReference<List<String>>() {});
			return input;
		} catch (Exception e) {
			// 解析失败，说明是普通字符串，包装为数组
			try {
				return objectMapper.writeValueAsString(Collections.singletonList(input));
			} catch (JsonProcessingException ex) {
				return "[]";
			}
		}
	}

	//用户设置使用，简化开发
	public void setAllowedOriginsList(List<String> origins) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			this.allowedOrigins = mapper.writeValueAsString(origins);
		} catch (Exception e) {
			this.allowedOrigins = "[]";
		}
	}

	public void setAllowedMethodsList(List<String> methods) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			this.allowedMethods = mapper.writeValueAsString(methods);
		} catch (Exception e) {
			this.allowedMethods = "[]";
		}
	}

	public void setAllowedHeadersList(List<String> headers) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			this.allowedHeaders = mapper.writeValueAsString(headers);
		} catch (Exception e) {
			this.allowedHeaders = "[]";
		}
	}
	public void setExposeHeadersList(List<String> headers) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			this.exposeHeaders = mapper.writeValueAsString(headers);
		} catch (Exception e) {
			this.exposeHeaders = "[]";
		}
	}
}