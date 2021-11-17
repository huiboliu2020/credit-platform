package io.renren.modules.business.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


/**
 * 通用基础信息
 *
 * @author zp
 * @since 1.0.0 2021-11-17
 */
@Data
@ApiModel(value = "通用基础信息")
public class baseDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "省id")
	private String provinceId;

	@ApiModelProperty(value = "省名称")
	private String provinceName;

	@ApiModelProperty(value = "市id")
	private String cityId;

	@ApiModelProperty(value = "市名称")
	private String cityName;

	@ApiModelProperty(value = "区县id")
	private String countyId;

	@ApiModelProperty(value = "区县名称")
	private String countyName;

	@ApiModelProperty(value = "乡镇id")
	private String townId;

	@ApiModelProperty(value = "乡镇名称")
	private String townName;

	@ApiModelProperty(value = "村id")
	private String villageId;

	@ApiModelProperty(value = "村名称")
	private String villageName;
}
