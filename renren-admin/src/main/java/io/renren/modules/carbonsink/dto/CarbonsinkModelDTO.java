package io.renren.modules.carbonsink.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 碳汇测算模型管理
 *
 * @author zp
 * @since 1.0.0 2021-11-05
 */
@Data
@ApiModel(value = "碳汇测算模型表")
public class CarbonsinkModelDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "主键id")
	private Long id;

	@ApiModelProperty(value = "测算模型名称")
	private String modelName;

	@ApiModelProperty(value = "用地类型字典值")
	private String landTypeId;

	@ApiModelProperty(value = "种植/养殖/消耗品种id")
	private Long plantTypeId;

	@ApiModelProperty(value = "种植/养殖/消耗品种名称")
	private String plantTypeName;

	@ApiModelProperty(value = "经济系数")
	private Double coefficient;

	@ApiModelProperty(value = "含水量")
	private Double waterContent;

	@ApiModelProperty(value = "碳吸收率或湿地固碳速率")
	private Double carbonRate;

	@ApiModelProperty(value = "转换或温度带修正因子")
	private Double factor;

	@ApiModelProperty(value = "40年固碳量（kg/m2）")
	private Integer carbonVolume;

	@ApiModelProperty(value = "温度带")
	private String thermalBelts;

	@ApiModelProperty(value = "计量单位")
	private String unit;

	@ApiModelProperty(value = "适用年份，逗号分隔")
	private String years;

	@ApiModelProperty(value = "附件地址，逗号分隔")
	private String attachments;

	@ApiModelProperty(value = "说明")
	private String remark;

	@ApiModelProperty(value = "创建者")
	private Long creator;

	@ApiModelProperty(value = "创建日期")
	private Date createDate;


}
