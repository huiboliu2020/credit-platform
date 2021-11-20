/**
 * Copyright (c) 2018 人人开源 All rights reserved.
 *
 * https://www.renren.io
 *
 * 版权所有，侵权必究！
 */

package io.renren.modules.security.service.impl;

import com.alibaba.fastjson.JSONObject;
import io.renren.common.exception.RenException;
import io.renren.common.utils.ConvertUtils;
import io.renren.modules.security.dao.SysUserTokenDao;
import io.renren.modules.security.entity.SysUserTokenEntity;
import io.renren.modules.security.enums.PlatformFlagEnum;
import io.renren.modules.security.service.ShiroService;
import io.renren.modules.security.user.UserDetail;
import io.renren.modules.sys.dao.SysMenuDao;
import io.renren.modules.sys.dao.SysRoleDataScopeDao;
import io.renren.modules.sys.dao.SysUserDao;
import io.renren.modules.sys.dto.SysUserDTO;
import io.renren.modules.sys.entity.SysUserEntity;
import io.renren.modules.sys.enums.SuperAdminEnum;
import io.renren.modules.util.RestTemplateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
@Slf4j
@Service
public class ShiroServiceImpl implements ShiroService {
    @Autowired
    private SysMenuDao sysMenuDao;
    @Autowired
    private SysUserDao sysUserDao;
    @Autowired
    private SysUserTokenDao sysUserTokenDao;
    @Autowired
    private SysRoleDataScopeDao sysRoleDataScopeDao;

    @Value("${userAddress}")
//    @NacosValue(value = "${userAddress}",autoRefreshed = true)
    private String userAddress;

    @Value("${userFlag}")
//    @NacosValue(value = "${userFlag}",autoRefreshed = true)
    private boolean userFlag;

    @Override
    public Set<String> getUserPermissions(UserDetail user) {
        //系统管理员，拥有最高权限
        List<String> permissionsList;

        if(userFlag){
            Map<String, Object> params = new HashMap<>();
            params.put("userId",user.getId());
            params.put("platformFlag", PlatformFlagEnum.NXDSJ.getValue());


            String address = userAddress+"/usercenter/api/userCenter/getPermission";

            Map<String, Object> resultMap = RestTemplateUtil.getInfoResult(params,address);
            log.info("获取getPermission用户权限:{}",resultMap);
            if (null == resultMap) {
                permissionsList = new ArrayList<>();
            } else {
                permissionsList = (List<String>)resultMap.get("backData");
            }
        }else{
            if(user.getSuperAdmin() == SuperAdminEnum.YES.value()) {
                permissionsList = sysMenuDao.getPermissionsList();
            }else{
                permissionsList = sysMenuDao.getUserPermissionsList(user.getId());
            }

        }

        //用户权限列表
        Set<String> permsSet = new HashSet<>();
        for(String permissions : permissionsList){
            if(StringUtils.isBlank(permissions)){
                continue;
            }
            permsSet.addAll(Arrays.asList(permissions.trim().split(",")));
        }

        return permsSet;
    }

    @Override
    public SysUserTokenEntity getByToken(String token) {
        return sysUserTokenDao.getByToken(token);
    }

    @Override
    public SysUserEntity getUser(Long userId) {
        SysUserEntity user = sysUserDao.selectById(userId);
        return user;
    }

    @Override
    public List<Long> getDataScopeList(Long userId) {
        return sysRoleDataScopeDao.getDataScopeList(userId);
    }

    @Override
    public SysUserEntity getUserNew(Long userId) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId",userId);
        params.put("platformFlag", PlatformFlagEnum.NXDSJ.getValue());

        String address = userAddress+"/usercenter/api/userCenter/getUser-dz";

        Map<String, Object> resultMap = RestTemplateUtil.getInfoResult(params,address);
        log.info("获取用户权限认证getUser-dz:{}",resultMap);
        if (null == resultMap){
            throw new RenException("用户校验错误");
        }
        JSONObject result = (JSONObject)resultMap.get("backData");
        SysUserDTO sysUserDTO = result.toJavaObject(SysUserDTO.class);

        return ConvertUtils.sourceToTarget(sysUserDTO, SysUserEntity.class);
    }
}
