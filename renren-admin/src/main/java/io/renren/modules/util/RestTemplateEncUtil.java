package io.renren.modules.util;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import io.renren.common.exception.RenException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.*;

/**
 * 远程请求
 */
@Slf4j
public class RestTemplateEncUtil {

    /**
     * 5分钟有效期
     */
    private final static long MAX_EXPIRE = 5 * 60;

    private static RestTemplate restTemplate = new RestTemplate();

    /**
     * 加密
     * @param map
     * @return
     */
    public static String encryption(Map<String, Object> map){
        //参数转JSON
        String paramStr = JSONObject.toJSONString(map);
        try {
            String encrypStr = RSAUtil.encrypt(paramStr, RSAUtil.getPublicKey(EncryptionConstant.publicKey_finance));
            String paramBody = URLEncoder.encode(encrypStr, "GBK");
            return paramBody;
        }catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 解密
     * @param params
     * @return
     */
    public static Map<String,Object> decrypt(String params){
        try {
            String body = URLDecoder.decode(params, "GBK");
            String data = RSAUtil.decrypt(body, RSAUtil.getPrivateKey(EncryptionConstant.privateKey_finance));
            JSONObject jasonObject = JSONObject.parseObject(data);
            Map<String, Object> resultMap = (Map<String, Object>) jasonObject;
            return resultMap;
        }catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 解密
     * @param params
     * @return
     */
    public static Object decryptObject(String params){
        try {
            String body = URLDecoder.decode(params, "GBK");
            String data = RSAUtil.decrypt(body, RSAUtil.getPrivateKey(EncryptionConstant.privateKey_finance));
            JSONObject jasonObject = JSONObject.parseObject(data);
            return jasonObject;
        }catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    /**
     * 加签名
     * @param map
     * @param address
     */
    public static void sign(Map<String, Object> map, String address) {
        map.put("U_ADDR", address);
        SortedMap<String, Object> paramMap = new TreeMap(map);
        //获取签名
        String paramsSign = SignUtil.getParamsSign(paramMap);
        map.put("U_PARAMS_SIGN", paramsSign);
        map.put("U_PARAMS_TIMESTAMP", DateUtil.format(new Date(), "YYYYMMddHHmmss"));
    }


    /**
     * 验证签名
     * @param map
     * @return
     */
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
            return true;
        }
        return false;
    }


    /**
     * 远程调用
     * @param map
     * @param address
     * @return
     */
    public static Map<String, Object> getRemoteResult(Map<String, Object> map,String address){
        ResponseEntity<Object> entity = null;
        try {
            sign(map, address);
            String params = encryption(map);
            log.info(address+"?params="+params);
            entity = restTemplate.getForEntity(address+"?params="+params,Object.class);
        }catch (ResourceAccessException e){
            throw new RenException("网络异常，请稍候重试");
        }
        Map mapResult = (Map)entity.getBody();
        /*if((Integer) mapResult.get("code") == 0){
            if (null != mapResult.get("data")) {
                Object object = decryptObject(mapResult.toString());
                mapResult.put("data",object);
            }
        }*/
        return mapResult;
    }
    /**
     * 远程调用不加密
     * @param map
     * @param address
     * @return
     */
    public static Map<String, Object> getNoRemoteResult(Map<String, Object> map,String address){
        ResponseEntity<Object> entity = null;
        try {
//            sign(map, address);
//            String params = encryption(map);
            String url = address+"?sobId="+map.get("sobId")+"&accountTitleId="+map.get("accountTitleId")+"&deptName="+map.get("deptName");
            log.info(url);
            entity = restTemplate.getForEntity(url,Object.class);
        }catch (ResourceAccessException e){
            throw new RenException("网络异常，请稍候重试");
        }
        Map mapResult = (Map)entity.getBody();
        return mapResult;
    }
}
