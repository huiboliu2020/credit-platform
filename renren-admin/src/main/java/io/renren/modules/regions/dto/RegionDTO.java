package io.renren.modules.regions.dto;

import io.renren.modules.regions.entity.BusRegionsEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * @author zp
 * 前台行政区划树接口对象（只返回区划相关字段）
 */
@Data
@ApiModel(value = "")
public class RegionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "行政区编号")
    private String regionid;

    @ApiModelProperty(value = "行政区名称")
    private String regname;

    @ApiModelProperty(value = "是否有子行政区(0-有;1-无)")
    private Integer hashchildarea;

    private List<RegionDTO> children;

}
