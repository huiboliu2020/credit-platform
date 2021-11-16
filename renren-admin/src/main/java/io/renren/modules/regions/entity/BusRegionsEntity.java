package io.renren.modules.regions.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.renren.common.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author Brett Wang battle001@qq.com
 * @since 1.0.0 2020-07-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("bus_regions")
public class BusRegionsEntity extends BaseEntity {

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

    @TableField(exist = false)
    private List<BusRegionsEntity> children;

    @ApiModelProperty(value = "人口(万)")
    private String population;

    @ApiModelProperty(value = "面积（km²）")
    private String acreage;

    @ApiModelProperty(value = "简介")
    private String introduction;
}
