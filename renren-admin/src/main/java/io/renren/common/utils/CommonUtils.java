/**
 * Copyright (c) 2018 人人开源 All rights reserved.
 *
 * https://www.renren.io
 *
 * 版权所有，侵权必究！
 */

package io.renren.common.utils;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.BeanUtils;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;

public class CommonUtils {

    /**
     * 获取随机日期
     *
     */
    public static String getRandomDate() {
// 创建一个长度为10的字符串数组
        String[] stringArray = {
                "1976年8月1日", "1985年3月13日", "1993年12月5日", "1998年7月19日", "2001年3月17日",
                "2005年5月6日", "2008年11月12日", "2012年12月23日", "2015年10月16日", "2019年7月27日"
        };

        // 创建一个Random对象
        Random random = new Random();

        // 生成一个0到9之间的随机索引
        int randomIndex = random.nextInt(stringArray.length);

        // 从数组中取得随机索引对应的字符串
        return stringArray[randomIndex];

    }
}
