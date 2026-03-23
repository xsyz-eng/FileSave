package com.xsyz.modules.generator.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.xsyz.modules.generator.entity.UsersEntity;
import com.xsyz.modules.generator.utils.AuthsUtils;
import com.xsyz.modules.generator.utils.FileUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xsyz.modules.generator.entity.ObjectsEntity;
import com.xsyz.modules.generator.service.ObjectsService;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.R;



/**
 * 
 *
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
@RestController
@RequestMapping("/objects")
public class ObjectsController {
    @Autowired
    private ObjectsService objectsService;

    /**
     * 依据传入的bucketId 获取该桶的所有文件对象
     * @param bucketId
     * @return
     */
    @RequestMapping("")
    public R list(@RequestParam("bucket_id") Long bucketId ) {
        List<ObjectsEntity> list = objectsService.getByBucketId(bucketId);

        return R.ok().put("data",list);
    }

    @RequestMapping("/{id}")
    public R info(@PathVariable("id") Long id) {
        //TODO 校验，确保登录用户对于该桶有可读权限
        ObjectsEntity byId = objectsService.getById(id);
        return R.ok().put("data", byId);
    }

    /**
     * 列表
     */
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params){
        PageUtils page = objectsService.queryPage(params);

        return R.ok().put("page", page);
    }

    /**
     * 保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody ObjectsEntity objects){
		objectsService.save(objects);

        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody ObjectsEntity objects){
		objectsService.updateById(objects);

        return R.ok();
    }

    @Value("${upload.path}")
    private String file;

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids,
                    HttpServletRequest request) throws JsonProcessingException {

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);

        if(ids == null) {
            //TODO 抛出自定义异常
            throw new RuntimeException("id 为空");
        }

        //拼接路径{用户id}\{桶id}\{objects.storage_location}\{objects.objects_key}

        Arrays.stream(ids).forEach(id -> {
            ObjectsEntity byId = objectsService.getById(id);

            StringBuilder path = new StringBuilder(file);
            path.append(userInfo.getId()).append("/");
            path.append(byId.getBucketId()).append("/");
            path.append(byId.getStorageLocation()).append("/");
            path.append(byId.getObjectsKey()).append("/");

            System.out.println(path);

            FileUtils.remove(path.toString());
        });

		objectsService.removeByIds(Arrays.asList(ids));

        return R.ok();
    }

}
