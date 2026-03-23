package com.xsyz.modules.generator.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        // 插入时自动填充 createdAt
        this.strictInsertFill(metaObject, "createdAt", Date.class, new Date());
        
        // 如果有 updatedAt 字段，也自动填充
        this.strictInsertFill(metaObject, "updatedAt", Date.class, new Date());

        // 如果是 expires_at字段，让其有一天的缓冲时间，然后被定时任务自动管理删除
        this.strictInsertFill(metaObject, "expiresAt", Date.class, new Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000));
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // 更新时自动填充 updatedAt
        this.strictUpdateFill(metaObject, "updatedAt", Date.class, new Date());
    }
}