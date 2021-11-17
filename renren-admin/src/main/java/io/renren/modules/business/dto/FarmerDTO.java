package io.renren.modules.business.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 农户基础信息
 *
 * @author zp
 * @since 1.0.0 2021-11-17
 */
@Data
@ApiModel(value = "农户基础信息")
public class FarmerDTO extends baseDTO {

	@ApiModelProperty(value = "农户id")
	private String farmerId;

	@ApiModelProperty(value = "地址")
	private String address;

	@ApiModelProperty(value = "农户类型(编码)")
	private String typeCode;

	@ApiModelProperty(value = "农户类型(信息)")
	private String typeDesc;

	@ApiModelProperty(value = "农户姓名")
	private String fname;

	@ApiModelProperty(value = "与户主关系(编码)")
	private String relationshipCode;

	@ApiModelProperty(value = "与户主关系(信息)")
	private String relationshipDesc;

	@ApiModelProperty(value = "电话号码(联系方式)")
	private String phone;

	@ApiModelProperty(value = "性别(编码)")
	private String sexCode;

	@ApiModelProperty(value = "性别(信息)")
	private String sexDesc;

	@ApiModelProperty(value = "身份证号")
	private String idnumber;

	@ApiModelProperty(value = "民族")
	private String nation;

	@ApiModelProperty(value = "承包地确权面积(亩)")
	private BigDecimal contractedLandArea2;

	@ApiModelProperty(value = "宅基地使用面积(平方米)")
	private BigDecimal homesteadArea1;
}
