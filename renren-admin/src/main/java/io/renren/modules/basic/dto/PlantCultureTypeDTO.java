package io.renren.modules.basic.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 种植/养殖品种表
 *
 * @author lcr
 * @since 1.0.0 2021-11-02
 */
@Data
@ApiModel(value = "种植/养殖品种表")
public class PlantCultureTypeDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "主键")
	private Long id;

	@ApiModelProperty(value = "用地类型")
	private String landType;

	@ApiModelProperty(value = "种植/养殖品种")
	private String plantOrCultureType;

	@ApiModelProperty(value = "碳汇/碳排放：0：碳汇 1：碳排放")
	private Integer carbonType;

	@ApiModelProperty(value = "排序")
	private Integer sort;

	@ApiModelProperty(value = "是否启用：0启用 1：不启用")
	private Integer isUsed;

	@ApiModelProperty(value = "备注")
	private String remark;
}