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
import com.service.TokenService;
import com.entity.TokenEntity;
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

import com.entity.DianpuEntity;
import com.entity.view.DianpuView;

import com.service.DianpuService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.EncryptUtil;
import com.utils.MPUtil;
import com.utils.MapUtils;
import com.utils.CommonUtil;
import java.io.IOException;
import com.service.SmsregistercodeService;
import com.entity.SmsregistercodeEntity;

/**
 * 店铺
 * 后端接口
 * @author 
 * @email 
 * @date 2025-10-25 12:41:28
 */
@RestController
@RequestMapping("/dianpu")
public class DianpuController {
    @Autowired
    private DianpuService dianpuService;
    @Autowired
    private SmsregistercodeService smsregistercodeService;







	@Autowired
	private TokenService tokenService;

	/**
	 * 登录
	 */
	@IgnoreAuth
	@RequestMapping(value = "/login")
	public R login(String username, String password, String captcha, HttpServletRequest request) {
		// 根据登录查询用户信息
        DianpuEntity u = dianpuService.selectOne(new EntityWrapper<DianpuEntity>().eq("dianpuzhanghao", username));
        // 当用户不存在或md5方式验证密码不通过时
        if(u==null || !u.getMima().equals(EncryptUtil.md5(password))) {
            //账号或密码不正确提示
			return R.error("账号或密码不正确");
		}
        // 如果用户是待审核状态，返回请联系管理员审核提示
        if(!"是".equals(u.getSfsh())) return R.error("账号已锁定，请联系管理员审核。");
        // 获取登录token
		String token = tokenService.generateToken(u.getId(), username,"dianpu",  "店铺" );
        //返回token
		return R.ok().put("token", token);
	}



	/**
     * 注册
     */
	@IgnoreAuth
    @RequestMapping("/register")
    public R register(@RequestBody DianpuEntity dianpu, @RequestParam(required = false) String smscode){
    	//ValidatorUtils.validateEntity(dianpu);
        //根据登录账号获取用户信息判断是否存在该用户，否则返回错误信息
    	DianpuEntity u = dianpuService.selectOne(new EntityWrapper<DianpuEntity>().eq("dianpuzhanghao", dianpu.getDianpuzhanghao()));
		if(u!=null) {
			return R.error("注册用户已存在");
		}
        //判断是否存在相同店铺账号，否则返回错误信息
        if(dianpuService.selectCount(new EntityWrapper<DianpuEntity>().eq("dianpuzhanghao", dianpu.getDianpuzhanghao()))>0) {
            return R.error("店铺账号已存在");
        }
        //判断是否存在相同手机号，否则返回错误信息
        u =dianpuService.selectOne(new EntityWrapper<DianpuEntity>().eq("mobile", dianpu.getMobile()));
        if(u!=null) {
            return R.error("手机已被注册");
        }
        //判断验证码是否正确，否则返回错误信息
        List<SmsregistercodeEntity> smsregistercodeList = smsregistercodeService.selectList(new EntityWrapper<SmsregistercodeEntity>().eq("role", "店铺").eq("mobile", dianpu.getMobile()).orderBy("addtime", false));
        boolean smsValidate = false;
        if(smsregistercodeList!=null && smsregistercodeList.size()>0) {
            if(smsregistercodeList.get(0).getCode().equals(smscode)) {
                smsValidate = true;
            }
        }
        if(!smsValidate) return R.error("短信验证码不正确");
		Long uId = new Date().getTime();
		dianpu.setId(uId);
        //设置登录密码md5方式加密
        dianpu.setMima(EncryptUtil.md5(dianpu.getMima()));
        //保存用户
        dianpuService.insert(dianpu);
        return R.ok();
    }


    /**
     * 发送短信
     */
    @IgnoreAuth
    @RequestMapping("/sendsms")
    public R sendsms(@RequestParam String mobile){
        String code = CommonUtil.getRandomNumber(6);
        SmsregistercodeEntity smsregistercode = new SmsregistercodeEntity();
        smsregistercode.setCode(code);
        smsregistercode.setRole("店铺");
        smsregistercode.setMobile(mobile);
        smsregistercodeService.insert(smsregistercode);
        CommonUtil.sendSMS(mobile, code);
        return R.ok().put("data", code);
    }

    /**
     * 发送登录短信
     */
    @IgnoreAuth
    @RequestMapping("/sendsms/login")
    public R sendsmsForLogin(@RequestParam String mobile){
        DianpuEntity u =dianpuService.selectOne(new EntityWrapper<DianpuEntity>().eq("mobile", mobile));
        if(u==null) return R.error("用户不存在");
        String code = CommonUtil.getRandomNumber(6);
        SmsregistercodeEntity smsregistercode = new SmsregistercodeEntity();
        smsregistercode.setCode(code);
        smsregistercode.setRole("店铺");
        smsregistercode.setMobile(mobile);
        smsregistercodeService.insert(smsregistercode);
        CommonUtil.sendSMS(mobile, code);
        return R.ok().put("data", code);
    }

    /**
     * 手机号登录
     */
    @IgnoreAuth
    @RequestMapping("/sms/login")
    public R emailLogin(@RequestParam String mobile,@RequestParam(required = false) String smscode){
        DianpuEntity u =dianpuService.selectOne(new EntityWrapper<DianpuEntity>().eq("mobile", mobile));
        if(u==null) return R.error("用户不存在");
        //判断验证码是否正确，否则返回错误信息
        List<SmsregistercodeEntity> smsregistercodeList = smsregistercodeService.selectList(new EntityWrapper<SmsregistercodeEntity>().eq("role", "店铺").eq("mobile", mobile).orderBy("addtime", false));
        boolean smsValidate = false;
        if(smsregistercodeList!=null && smsregistercodeList.size()>0) {
            if(smsregistercodeList.get(0).getCode().equals(smscode)) {
                smsValidate = true;
            }
        }
        if(!smsValidate) return R.error("短信验证码不正确");
        // 如果用户是待审核状态，返回请联系管理员审核提示
        if(!"是".equals(u.getSfsh())) return R.error("账号已锁定，请联系管理员审核。").put("username", u.getDianpuzhanghao());
        // 获取登录token
        String token = tokenService.generateToken(u.getId(), mobile,"dianpu",  "店铺" );
        //返回token
        return R.ok().put("token", token).put("username", u.getDianpuzhanghao());
    }


	/**
	 * 退出
	 */
	@RequestMapping("/logout")
	public R logout(HttpServletRequest request) {
		request.getSession().invalidate();
		return R.ok("退出成功");
	}

	/**
     * 获取用户的session用户信息
     */
    @RequestMapping("/session")
    public R getCurrUser(HttpServletRequest request){
    	Long id = (Long)request.getSession().getAttribute("userId");
        DianpuEntity u = dianpuService.selectById(id);
        return R.ok().put("data", u);
    }

    /**
     * 密码重置
     */
    @IgnoreAuth
	@RequestMapping(value = "/resetPass")
    public R resetPass(String username, HttpServletRequest request){
    	//根据登录账号判断是否存在用户信息，否则返回错误信息
        DianpuEntity u = dianpuService.selectOne(new EntityWrapper<DianpuEntity>().eq("dianpuzhanghao", username));
    	if(u==null) {
    		return R.error("账号不存在");
    	}
        //重置密码为123456，并使用md5方式加密
        u.setMima(EncryptUtil.md5("123456"));
        dianpuService.updateById(u);
        return R.ok("密码已重置为：123456");
    }

    /**
     * 获取账号列表
     */
    @RequestMapping("/accountList")
    public R getAccountList(@RequestParam Map<String, Object> params,DianpuEntity dianpu){
        EntityWrapper<DianpuEntity> ew = new EntityWrapper<DianpuEntity>();
        Wrapper<DianpuEntity> wrapper =MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, dianpu), params), params);
        List<Map> list = dianpuService.selectList(wrapper).stream().map(v -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", v.getId());
            map.put("account", v.getDianpuzhanghao());
            return map;
        }).collect(Collectors.toList());
        return R.ok().put("data", list);
    }






    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,DianpuEntity dianpu,
		HttpServletRequest request){
        //设置查询条件
        EntityWrapper<DianpuEntity> ew = new EntityWrapper<DianpuEntity>();


        //查询结果
		PageUtils page = dianpuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, dianpu), params), params));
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
    public R list(@RequestParam Map<String, Object> params,DianpuEntity dianpu,
                @RequestParam(required = false) Double moneystart,
                @RequestParam(required = false) Double moneyend,
		HttpServletRequest request){
        //设置查询条件
        EntityWrapper<DianpuEntity> ew = new EntityWrapper<DianpuEntity>();
        if(moneystart!=null) ew.ge("money", moneystart);
        if(moneyend!=null) ew.le("money", moneyend);

        //查询结果
		PageUtils page = dianpuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, dianpu), params), params));
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(page,deSens);
        return R.ok().put("data", page);
    }




	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( DianpuEntity dianpu){
       	EntityWrapper<DianpuEntity> ew = new EntityWrapper<DianpuEntity>();
      	ew.allEq(MPUtil.allEQMapPre( dianpu, "dianpu"));
        return R.ok().put("data", dianpuService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(DianpuEntity dianpu){
        EntityWrapper< DianpuEntity> ew = new EntityWrapper< DianpuEntity>();
 		ew.allEq(MPUtil.allEQMapPre( dianpu, "dianpu"));
		DianpuView dianpuView =  dianpuService.selectView(ew);
		return R.ok("查询店铺成功").put("data", dianpuView);
    }

    /**
     * 后台详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        DianpuEntity dianpu = dianpuService.selectById(id);
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(dianpu,deSens);
        return R.ok().put("data", dianpu);
    }

    /**
     * 前台详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        DianpuEntity dianpu = dianpuService.selectById(id);
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(dianpu,deSens);
        return R.ok().put("data", dianpu);
    }




    /**
     * 后台保存
     */
    @RequestMapping("/save")
    @SysLog("新增店铺")
    public R save(@RequestBody DianpuEntity dianpu, HttpServletRequest request){
        //验证字段唯一性，否则返回错误信息
        if(dianpuService.selectCount(new EntityWrapper<DianpuEntity>().eq("dianpuzhanghao", dianpu.getDianpuzhanghao()))>0) {
            return R.error("店铺账号已存在");
        }
        //ValidatorUtils.validateEntity(dianpu);
        //验证账号唯一性，否则返回错误信息
        DianpuEntity u = dianpuService.selectOne(new EntityWrapper<DianpuEntity>().eq("dianpuzhanghao", dianpu.getDianpuzhanghao()));
        if(u!=null) {
            return R.error("用户已存在");
        }
    	dianpu.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
		dianpu.setId(new Date().getTime());
        //密码使用md5方式加密
        dianpu.setMima(EncryptUtil.md5(dianpu.getMima()));
        dianpuService.insert(dianpu);
        return R.ok().put("data",dianpu.getId());
    }

    /**
     * 前台保存
     */
    @SysLog("新增店铺")
    @RequestMapping("/add")
    public R add(@RequestBody DianpuEntity dianpu, HttpServletRequest request){
        //验证字段唯一性，否则返回错误信息
        if(dianpuService.selectCount(new EntityWrapper<DianpuEntity>().eq("dianpuzhanghao", dianpu.getDianpuzhanghao()))>0) {
            return R.error("店铺账号已存在");
        }
        //ValidatorUtils.validateEntity(dianpu);
        //验证账号唯一性，否则返回错误信息
        DianpuEntity u = dianpuService.selectOne(new EntityWrapper<DianpuEntity>().eq("dianpuzhanghao", dianpu.getDianpuzhanghao()));
        if(u!=null) {
            return R.error("用户已存在");
        }
    	dianpu.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
		dianpu.setId(new Date().getTime());
        //密码使用md5方式加密
        dianpu.setMima(EncryptUtil.md5(dianpu.getMima()));
        dianpuService.insert(dianpu);
        return R.ok().put("data",dianpu.getId());
    }





    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改店铺")
    public R update(@RequestBody DianpuEntity dianpu, HttpServletRequest request){
        //ValidatorUtils.validateEntity(dianpu);
        //验证字段唯一性，否则返回错误信息
        if(dianpuService.selectCount(new EntityWrapper<DianpuEntity>().ne("id", dianpu.getId()).eq("dianpuzhanghao", dianpu.getDianpuzhanghao()))>0) {
            return R.error("店铺账号已存在");
        }
	    DianpuEntity dianpuEntity = dianpuService.selectById(dianpu.getId());
        //如果密码不为空，则判断是否和输入密码一致，不一致则重新设置
        if(StringUtils.isNotBlank(dianpu.getMima()) && !dianpu.getMima().equals(dianpuEntity.getMima())) {
            //密码使用md5方式加密
            dianpu.setMima(EncryptUtil.md5(dianpu.getMima()));
        }
        //全部更新
        dianpuService.updateById(dianpu);
        if(null!=dianpu.getDianpuzhanghao())
        {
            // 修改token
            TokenEntity tokenEntity = new TokenEntity();
            tokenEntity.setUsername(dianpu.getDianpuzhanghao());
            tokenService.update(tokenEntity, new EntityWrapper<TokenEntity>().eq("userid", dianpu.getId()));
        }
        return R.ok();
    }

    /**
     * 审核
     */
    @RequestMapping("/shBatch")
    @Transactional
    @SysLog("审核店铺")
    public R update(@RequestBody Long[] ids, @RequestParam String sfsh, @RequestParam String shhf){
        List<DianpuEntity> list = new ArrayList<DianpuEntity>();
        for(Long id : ids) {
            DianpuEntity dianpu = dianpuService.selectById(id);
            dianpu.setSfsh(sfsh);
            dianpu.setShhf(shhf);
            list.add(dianpu);
        }
        dianpuService.updateBatchById(list);
        return R.ok();
    }




    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除店铺")
    public R delete(@RequestBody Long[] ids){
        dianpuService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }











}
