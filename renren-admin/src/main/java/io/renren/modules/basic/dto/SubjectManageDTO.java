package io.renren.modules.basic.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SubjectManageDTO {
    /**
     * 区域名称
     */
    private String regionId;

    private String regionName;
    /**
     * 主体类型
     */
    private String frontUserType;
    /**
     * 户主/法人姓名
     */
    private String realName;
    /**
     * 身份证号
     */
    private String cardNo;
    /**
     * 手机号
     */
    private String mobile;
    /**
     *  碳排放/碳汇年份
     */
    private int year;
    /**
     * 碳汇量
     */
    private BigDecimal carbonSink;
    /**
     * 碳排放量
     */
    private BigDecimal carbonDischarge;
}