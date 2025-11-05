package com.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import java.lang.*;
import java.math.*;
import com.utils.*;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.annotation.IgnoreAuth;
import com.annotation.SysLog;

import com.entity.NongchanpinfenleiEntity;
import com.entity.view.NongchanpinfenleiView;

import com.service.NongchanpinfenleiService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.EncryptUtil;
import com.utils.MPUtil;
import com.utils.MapUtils;
import com.utils.CommonUtil;
import java.io.IOException;

/**
 * 农产品分类
 * 后端接口
 * @author 
 * @email 
 * @date 2025-10-25 12:41:29
 */
@RestController
@RequestMapping("/nongchanpinfenlei")
public class NongchanpinfenleiController {
    @Autowired
    private NongchanpinfenleiService nongchanpinfenleiService;










    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,NongchanpinfenleiEntity nongchanpinfenlei,
		HttpServletRequest request){
        //设置查询条件
        EntityWrapper<NongchanpinfenleiEntity> ew = new EntityWrapper<NongchanpinfenleiEntity>();


        //查询结果
		PageUtils page = nongchanpinfenleiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, nongchanpinfenlei), params), params));
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(page,deSens);
        return R.ok().put("data", page);
    }


    /**
     * 前台列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,NongchanpinfenleiEntity nongchanpinfenlei,
		HttpServletRequest request){
        //设置查询条件
        EntityWrapper<NongchanpinfenleiEntity> ew = new EntityWrapper<NongchanpinfenleiEntity>();

        //查询结果
		PageUtils page = nongchanpinfenleiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, nongchanpinfenlei), params), params));
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(page,deSens);
        return R.ok().put("data", page);
    }




	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( NongchanpinfenleiEntity nongchanpinfenlei){
       	EntityWrapper<NongchanpinfenleiEntity> ew = new EntityWrapper<NongchanpinfenleiEntity>();
      	ew.allEq(MPUtil.allEQMapPre( nongchanpinfenlei, "nongchanpinfenlei"));
        return R.ok().put("data", nongchanpinfenleiService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(NongchanpinfenleiEntity nongchanpinfenlei){
        EntityWrapper< NongchanpinfenleiEntity> ew = new EntityWrapper< NongchanpinfenleiEntity>();
 		ew.allEq(MPUtil.allEQMapPre( nongchanpinfenlei, "nongchanpinfenlei"));
		NongchanpinfenleiView nongchanpinfenleiView =  nongchanpinfenleiService.selectView(ew);
		return R.ok("查询农产品分类成功").put("data", nongchanpinfenleiView);
    }

    /**
     * 后台详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        NongchanpinfenleiEntity nongchanpinfenlei = nongchanpinfenleiService.selectById(id);
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(nongchanpinfenlei,deSens);
        return R.ok().put("data", nongchanpinfenlei);
    }

    /**
     * 前台详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        NongchanpinfenleiEntity nongchanpinfenlei = nongchanpinfenleiService.selectById(id);
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(nongchanpinfenlei,deSens);
        return R.ok().put("data", nongchanpinfenlei);
    }




    /**
     * 后台保存
     */
    @RequestMapping("/save")
    @SysLog("新增农产品分类")
    public R save(@RequestBody NongchanpinfenleiEntity nongchanpinfenlei, HttpServletRequest request){
        //验证字段唯一性，否则返回错误信息
        if(nongchanpinfenleiService.selectCount(new EntityWrapper<NongchanpinfenleiEntity>().eq("nongchanpinfenlei", nongchanpinfenlei.getNongchanpinfenlei()))>0) {
            return R.error("农产品分类已存在");
        }
        //ValidatorUtils.validateEntity(nongchanpinfenlei);
        nongchanpinfenleiService.insert(nongchanpinfenlei);
        return R.ok().put("data",nongchanpinfenlei.getId());
    }

    /**
     * 前台保存
     */
    @SysLog("新增农产品分类")
    @RequestMapping("/add")
    public R add(@RequestBody NongchanpinfenleiEntity nongchanpinfenlei, HttpServletRequest request){
        //验证字段唯一性，否则返回错误信息
        if(nongchanpinfenleiService.selectCount(new EntityWrapper<NongchanpinfenleiEntity>().eq("nongchanpinfenlei", nongchanpinfenlei.getNongchanpinfenlei()))>0) {
            return R.error("农产品分类已存在");
        }
        //ValidatorUtils.validateEntity(nongchanpinfenlei);
        nongchanpinfenleiService.insert(nongchanpinfenlei);
        return R.ok().put("data",nongchanpinfenlei.getId());
    }





    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改农产品分类")
    public R update(@RequestBody NongchanpinfenleiEntity nongchanpinfenlei, HttpServletRequest request){
        //ValidatorUtils.validateEntity(nongchanpinfenlei);
        //验证字段唯一性，否则返回错误信息
        if(nongchanpinfenleiService.selectCount(new EntityWrapper<NongchanpinfenleiEntity>().ne("id", nongchanpinfenlei.getId()).eq("nongchanpinfenlei", nongchanpinfenlei.getNongchanpinfenlei()))>0) {
            return R.error("农产品分类已存在");
        }
        //全部更新
        nongchanpinfenleiService.updateById(nongchanpinfenlei);
        return R.ok();
    }





    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除农产品分类")
    public R delete(@RequestBody Long[] ids){
        nongchanpinfenleiService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }











}
