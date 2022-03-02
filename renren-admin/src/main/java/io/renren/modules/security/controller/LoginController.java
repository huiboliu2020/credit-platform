/**
 * Copyright (c) 2018 人人开源 All rights reserved.
 *
 * https://www.renren.io
 *
 * 版权所有，侵权必究！
 */

package io.renren.modules.security.controller;

import com.alibaba.fastjson.JSONObject;
import io.renren.common.exception.ErrorCode;
import io.renren.common.exception.RenException;
import io.renren.common.utils.IpUtils;
import io.renren.common.utils.Result;
import io.renren.common.validator.AssertUtils;
import io.renren.common.validator.ValidatorUtils;
import io.renren.modules.log.entity.SysLogLoginEntity;
import io.renren.modules.log.enums.LoginOperationEnum;
import io.renren.modules.log.enums.LoginStatusEnum;
import io.renren.modules.log.service.SysLogLoginService;
import io.renren.modules.security.dto.LoginDTO;
import io.renren.modules.security.enums.PlatformFlagEnum;
import io.renren.modules.security.password.PasswordUtils;
import io.renren.modules.security.service.CaptchaService;
import io.renren.modules.security.service.SysUserTokenService;
import io.renren.modules.security.user.SecurityUser;
import io.renren.modules.security.user.UserDetail;
import io.renren.modules.sys.dto.SysUserDTO;
import io.renren.modules.sys.enums.UserStatusEnum;
import io.renren.modules.sys.service.SysUserService;
import io.renren.modules.util.PasswordUtil;
import io.renren.modules.util.RestTemplateUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录
 *
 * @author Mark sunlightcs@gmail.com
 */
@RestController
@Api(tags="登录管理")
@Slf4j
public class LoginController {
	@Autowired
	private SysUserService sysUserService;
	@Autowired
	private SysUserTokenService sysUserTokenService;
	@Autowired
	private CaptchaService captchaService;
	@Autowired
	private SysLogLoginService sysLogLoginService;
	@Value("${userAddress}")
//	@NacosValue(value = "${userAddress}",autoRefreshed = true)
	private String userAddress;

	@Value(value = "${userFlag}")
//	@NacosValue(value = "${userFlag}",autoRefreshed = true)
	private boolean userFlag;

	@GetMapping("captcha")
	@ApiOperation(value = "验证码", produces="application/octet-stream")
	@ApiImplicitParam(paramType = "query", dataType="string", name = "uuid", required = true)
	public void captcha(HttpServletResponse response, String uuid)throws IOException {
		//uuid不能为空
		AssertUtils.isBlank(uuid, ErrorCode.IDENTIFIER_NOT_NULL);

		//生成验证码
		captchaService.create(response, uuid);
	}

	@PostMapping("login")
	@ApiOperation(value = "登录")
	public Result login(HttpServletRequest request, @RequestBody LoginDTO login) {
		//效验数据
		ValidatorUtils.validateEntity(login);

		//验证码是否正确
		boolean flag = captchaService.validate(login.getUuid(), login.getCaptcha());
		if(!flag){
			return new Result().error(ErrorCode.CAPTCHA_ERROR);
		}

		//用户信息
		SysUserDTO user;
		if(userFlag){
			Map<String, Object> params = new HashMap<>();
			params.put("username",login.getUsername());
			params.put("platformFlag", PlatformFlagEnum.NXDSJ.getValue());
			String address = userAddress+"/usercenter/api/userCenter/dz-login";
			Map<String, Object> resultMap = RestTemplateUtil.getInfoResult(params,address);
			log.info("请求dz-login登录方法返回信息：{}",resultMap);
			if (null == resultMap){
				throw new RenException("账号或密码错误");
			}

			JSONObject result = (JSONObject)resultMap.get("backData");
			user = result.toJavaObject(SysUserDTO.class);
			user.setRegionId(result.getString("dataAuthority"));
		}else {
			user = sysUserService.getByUsername(login.getUsername());
		}


		SysLogLoginEntity log = new SysLogLoginEntity();
		log.setOperation(LoginOperationEnum.LOGIN.value());
		log.setCreateDate(new Date());
		log.setIp(IpUtils.getIpAddr(request));
		log.setUserAgent(request.getHeader(HttpHeaders.USER_AGENT));
		log.setIp(IpUtils.getIpAddr(request));

		//用户不存在
		if(user == null){
			log.setStatus(LoginStatusEnum.FAIL.value());
			log.setCreatorName(login.getUsername());
			sysLogLoginService.save(log);

			throw new RenException(ErrorCode.ACCOUNT_PASSWORD_ERROR);
		}

		//密码错误
		if(StringUtils.isNotBlank(user.getSalt())){
			//用户中心添加用户
			String userpassword = PasswordUtil.encrypt(login.getUsername(), login.getPassword(), user.getSalt());
			if(!user.getPassword().equals(userpassword)){
				log.setStatus(LoginStatusEnum.FAIL.value());
				log.setCreator(user.getId());
				log.setCreatorName(user.getUsername());
				sysLogLoginService.save(log);

				throw new RenException(ErrorCode.ACCOUNT_PASSWORD_ERROR);
			}

		}else{
			//密码错误
			if(!PasswordUtils.matches(login.getPassword(), user.getPassword())){
				log.setStatus(LoginStatusEnum.FAIL.value());
				log.setCreator(user.getId());
				log.setCreatorName(user.getUsername());
				sysLogLoginService.save(log);

				throw new RenException(ErrorCode.ACCOUNT_PASSWORD_ERROR);
			}
		}

		//账号停用
		if(user.getStatus() == UserStatusEnum.DISABLE.value()){
			log.setStatus(LoginStatusEnum.LOCK.value());
			log.setCreator(user.getId());
			log.setCreatorName(user.getUsername());
			sysLogLoginService.save(log);

			throw new RenException(ErrorCode.ACCOUNT_DISABLE);
		}
		Result result = sysUserTokenService.createToken(user.getId());
		Map<String, Object> map  = (Map<String, Object>) result.getData();
		if(userFlag){
			map.put("userToken",user.getToken());
			map.put("userId",user.getId());
			map.put("regionId",user.getRegionId());
			map.put("username",user.getUsername());
			map.put("realName",user.getRealName());
			map.put("platformFlag",PlatformFlagEnum.NXDSJ.getValue());
		} else if(result.getCode() == 0){
			map.put("userToken",((Map<String, Object>) result.getData()).get("token"));
			map.put("userId",user.getId());
			map.put("regionId",user.getRegionId());
			map.put("username",user.getUsername());
			map.put("realName",user.getRealName());
		}
		result.ok(map);
		//登录成功
		log.setStatus(LoginStatusEnum.SUCCESS.value());
		log.setCreator(user.getId());
		log.setCreatorName(user.getUsername());
		sysLogLoginService.save(log);
		return  result;
	}

	@PostMapping("loginNoCaptcha")
	@ApiOperation(value = "不需要验证码登录")
	public Result loginNoCaptcha(HttpServletRequest request, @RequestBody LoginDTO login) {
		log.info("不需要验证码登录：" + login);
		//效验数据
		ValidatorUtils.validateEntity(login);

		//用户信息
		SysUserDTO user = sysUserService.getByUsername(login.getUsername());
		log.info("查询用户信息：" + user);
		SysLogLoginEntity log = new SysLogLoginEntity();
		log.setOperation(LoginOperationEnum.LOGIN.value());
		log.setCreateDate(new Date());
		log.setIp(IpUtils.getIpAddr(request));
		log.setUserAgent(request.getHeader(HttpHeaders.USER_AGENT));
		log.setIp(IpUtils.getIpAddr(request));

		//用户不存在
		if (user == null) {
			log.setStatus(LoginStatusEnum.FAIL.value());
			log.setCreatorName(login.getUsername());
			sysLogLoginService.save(log);

			throw new RenException(ErrorCode.ACCOUNT_PASSWORD_ERROR);
		}

		//密码错误
		if (!PasswordUtils.matches(login.getPassword(), user.getPassword())) {
			log.setStatus(LoginStatusEnum.FAIL.value());
			log.setCreator(user.getId());
			log.setCreatorName(user.getUsername());
			sysLogLoginService.save(log);

			throw new RenException(ErrorCode.ACCOUNT_PASSWORD_ERROR);
		}

		//账号停用
		if (user.getStatus() == UserStatusEnum.DISABLE.value()) {
			log.setStatus(LoginStatusEnum.LOCK.value());
			log.setCreator(user.getId());
			log.setCreatorName(user.getUsername());
			sysLogLoginService.save(log);

			throw new RenException(ErrorCode.ACCOUNT_DISABLE);
		}

		//登录成功
		log.setStatus(LoginStatusEnum.SUCCESS.value());
		log.setCreator(user.getId());
		log.setCreatorName(user.getUsername());
		sysLogLoginService.save(log);
		Result token = sysUserTokenService.createToken(user.getId());
		Map<String, Object> map = (Map<String, Object>) token.getData();
		user.setToken((String) map.get("token"));
		user.setExpire((Integer) map.get("expire"));

		return new Result().ok(user);
	}

	@PostMapping("logout")
	@ApiOperation(value = "退出")
	public Result logout(HttpServletRequest request) {
		UserDetail user = SecurityUser.getUser();

		//退出
		sysUserTokenService.logout(user.getId());

		//用户信息
		SysLogLoginEntity log = new SysLogLoginEntity();
		log.setOperation(LoginOperationEnum.LOGOUT.value());
		log.setIp(IpUtils.getIpAddr(request));
		log.setUserAgent(request.getHeader(HttpHeaders.USER_AGENT));
		log.setStatus(LoginStatusEnum.SUCCESS.value());
		log.setCreator(user.getId());
		log.setCreatorName(user.getUsername());
		log.setCreateDate(new Date());
		sysLogLoginService.save(log);
		SecurityUtils.getSubject().logout();
		return new Result();
	}

}
