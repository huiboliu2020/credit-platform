package io.renren.modules.util;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import io.renren.common.exception.RenException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.*;

@Slf4j
public class RestTemplateUtil {
    /**
     * 5分钟有效期
     */
    private final static long MAX_EXPIRE = 5 * 60;

    private static RestTemplate restTemplate = new RestTemplate();
    /*财务系统远程调用新农云用户中心*/
    //加密
    public static String encryption(Map<String, Object> map){
        //参数转JSON
        String paramStr = JSONObject.toJSONString(map);
        try {
            String encrypStr = RSAUtil.encrypt(paramStr, RSAUtil.getPublicKey(EncryptionConstant.publicKey_health));
            String paramBody = URLEncoder.encode(encrypStr, "GBK");
            return paramBody;
        }catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    //解密-财务远程调用新农云接口成功后解密
    public static Map<String,Object> decrypt(Map map){
        try {
            String body = URLDecoder.decode((String) map.get("result"), "GBK");
            String data = RSAUtil.decrypt(body, RSAUtil.getPrivateKey(EncryptionConstant.privateKey_health));
            JSONObject jasonObject = JSONObject.parseObject(data);
            Map<String, Object> resultMap = (Map<String, Object>) jasonObject;
            return resultMap;
        }catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //远程调用
    public static Map<String, Object> getInfoResult(Map<String, Object> map,String address){
        //参数说明：map为需要传入用户中心的参数；address为访问用户中心的接口地址
        //step1:加密参数--1.财务远程调用用户中心接口，先加入签名

        //step2:远程调用接口
        ResponseEntity<Object> entity = null;
        String userTokenFlag = null;
        String userToken = null;
        if(map.get("userTokenFlag")!=null){
             userTokenFlag = (String)map.get("userTokenFlag");
             userToken = (String) map.get("userToken");
        }

        try{
            map.remove("userToken");
            map.remove("userTokenFlag");
            sign(map, address);
            String params = encryption(map);

            if("1".equals(userTokenFlag)){
                HttpHeaders httpHeaders = new HttpHeaders();
                httpHeaders.set("X-Access-Token",userToken);
                entity = restTemplate.exchange(address+"?params="+params, HttpMethod.GET,new HttpEntity<Object>(null,httpHeaders),Object.class);
//                entity = restTemplate.getForEntity(address+"?params="+params,Object.class);

            }else {
                log.info(address+"?params="+params);
                entity = restTemplate.getForEntity(address+"?params="+params,Object.class);
            }







        }catch (ResourceAccessException e){
            throw new RenException("网络异常，请稍候重试");
        }
        //step3:解密-不再调用验证签名方法
        Map mapResult = (Map)entity.getBody();
        if ((Boolean)mapResult.get("success")){
            //查询成功
            if (null != mapResult.get("result")) {
                return decrypt(mapResult);
            }
        }
        return null;
    }

    //加签名
    public static void sign(Map<String, Object> map, String address) {
        map.put("U_ADDR", address);
        SortedMap<String, Object> paramMap = new TreeMap(map);

        //获取签名
        String paramsSign = SignUtil.getParamsSign(paramMap);
        map.put("U_PARAMS_SIGN", paramsSign);
        map.put("U_PARAMS_TIMESTAMP", DateUtil.format(new Date(), "YYYYMMddHHmmss"));
    }


    //验证签名
    public static Boolean verifySign(Map<String, Object> map) {

        String timesTamp = (String) map.get("U_PARAMS_TIMESTAMP");
        String headerSign = (String) map.get("U_PARAMS_SIGN");

        //1.校验时间有消息
        try {
            DateUtils.parseDate(timesTamp, "yyyyMMddHHmmss");
        } catch (Exception e) {
            throw new IllegalArgumentException("签名验证失败:X-TIMESTAMP格式必须为:yyyyMMddHHmmss");
        }
        //Long clientTimestamp = Long.parseLong(timesTamp);
        //判断时间戳 timestamp=201808091113
        if ((DateUtil.between(new Date(), DateUtil.parse(timesTamp, "yyyyMMddHHmmss"), DateUnit.SECOND)) > MAX_EXPIRE) {
            throw new IllegalArgumentException("签名验证失败:X-TIMESTAMP已过期");
        }

        //2.校验签名
        map.remove("U_PARAMS_SIGN");
        map.remove("U_PARAMS_TIMESTAMP");
        boolean isSigned = SignUtil.verifySign(new TreeMap<>(map), headerSign);

        if (isSigned) {
            log.debug("Sign 签名通过！Header Sign : {}", headerSign);
            return true;
        }

        return false;
    }

    /*财务系统远程调用新农云用户中心*/

    /*新农云二期远程调用财务系统接口*/
    //加密
    public static String encrypt(Object object){
        try{
            Map<String, Object> jiamimap = new HashMap<>();
            jiamimap.put("backData",object);
            //参数转JSON
            String paramStr = JSONObject.toJSONString(jiamimap);
            String encrypStr = RSAUtil.encrypt(paramStr, RSAUtil.getPublicKey(EncryptionConstant.publicKey_health));
            String paramBody = URLEncoder.encode(encrypStr, "GBK");
            return paramBody;
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
    //解密
    public static Map<String,Object> decrypt(String params){
        try {
            String body = URLDecoder.decode(params,"GBK");
            String data = RSAUtil.decrypt(body, RSAUtil.getPrivateKey(EncryptionConstant.privateKey_health));
            JSONObject jasonObject = JSONObject.parseObject(data);
            Map<String,Object> map = (Map<String,Object>)jasonObject;
            Boolean izSign = verifySign(map);
            if (!izSign) {
                throw new RenException("哎呀，我被外星人抓走了，请稍后再试吧");
            }
            return map;
        }catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    /*新农云二期远程调用财务系统接口*/

}
