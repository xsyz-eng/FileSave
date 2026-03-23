package com.xsyz.modules.generator.controller;

import java.util.Arrays;
import java.util.Map;

import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xsyz.modules.generator.entity.AclRulesEntity;
import com.xsyz.modules.generator.service.AclRulesService;



/**
 * 
 *
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
@RestController
@RequestMapping("/aclrules")
public class AclRulesController {
    @Autowired
    private AclRulesService aclRulesService;

    /**
     * 列表
     */
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params){
        PageUtils page = aclRulesService.queryPage(params);

        return R.ok().put("page", page);
    }


    /**
     * 信息
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
		AclRulesEntity aclRules = aclRulesService.getById(id);

        return R.ok().put("aclRules", aclRules);
    }

    /**
     * 保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody AclRulesEntity aclRules){
		aclRulesService.save(aclRules);

        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody AclRulesEntity aclRules){
		aclRulesService.updateById(aclRules);

        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
		aclRulesService.removeByIds(Arrays.asList(ids));

        return R.ok();
    }

}
