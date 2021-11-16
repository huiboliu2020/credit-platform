package io.renren.modules.carbonsink.excel;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

import java.util.Date;

/**
 * 碳汇测算模型管理
 *
 * @author
 * @since 1.0.0 2021-11-05
 */
@Data
public class CarbonsinkModelExcel {
    @Excel(name = "主键id")
    private Long id;
    @Excel(name = "测算模型名称")
    private String modelNamzpe;
    @Excel(name = "用地类型字典值")
    private String landTypeId;
    @Excel(name = "种植/养殖/消耗品种id")
    private Long plantTypeId;
    @Excel(name = "经济系数")
    private Double coefficient;
    @Excel(name = "含水量")
    private Double waterContent;
    @Excel(name = "碳吸收率或湿地固碳速率")
    private Double carbonRate;
    @Excel(name = "转换或温度带修正因子")
    private Double factor;
    @Excel(name = "40年固碳量（kg/m2）")
    private Integer carbonVolume;
    @Excel(name = "温度带")
    private String thermalBelts;
    @Excel(name = "计量单位")
    private String unit;
    @Excel(name = "适用年份，逗号分隔")
    private String years;
    @Excel(name = "附件地址，逗号分隔")
    private String attachments;
    @Excel(name = "说明")
    private String remark;
    @Excel(name = "创建者")
    private String creator;
    @Excel(name = "创建日期")
    private Date createDate;

}
