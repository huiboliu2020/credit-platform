package io.renren.modules.regions.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * @author Brett Wang battle001@qq.com
 * @since 1.0.0 2020-07-18
 */
@Data
@ApiModel(value = "")
public class BusRegionsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "行政区编号")
    private String regionid;

    @ApiModelProperty(value = "行政区排序(暂无用)")
    private String regionseq;

    @ApiModelProperty(value = "行政区名称")
    private String regname;

    @ApiModelProperty(value = "是否有子行政区(0-有;1-无)")
    private Integer hashchildarea;

    @ApiModelProperty(value = "创建者")
    private Long creator;

    @ApiModelProperty(value = "创建时间")
    private Date createDate;

    @ApiModelProperty(value = "父行政区编号")
    private String parentRegionId;

    @ApiModelProperty(value = "是否有子节点")
    private Boolean hasChildren;

    @ApiModelProperty(value = "人口(万)")
    private String population;

    @ApiModelProperty(value = "面积（km²）")
    private String acreage;

    @ApiModelProperty(value = "简介")
    private String introduction;

    @ApiModelProperty(value = "碳排放量")
    private BigDecimal carbonDischarge;

    @ApiModelProperty(value = "碳汇量")
    private BigDecimal carbonSink;
}
