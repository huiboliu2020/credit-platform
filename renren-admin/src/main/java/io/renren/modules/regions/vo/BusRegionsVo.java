package io.renren.modules.regions.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class BusRegionsVo {

    @ApiModelProperty(value = "行政区编号")
    private String id;

    @ApiModelProperty(value = "行政区名称")
    private String label;

    private List<BusRegionsVo> children;
}
