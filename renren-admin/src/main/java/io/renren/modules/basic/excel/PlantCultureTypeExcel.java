package io.renren.modules.basic.excel;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

import java.util.Date;

/**
 * 种植/养殖品种表
 *
 * @author lcr
 * @since 1.0.0 2021-11-02
 */
@Data
public class PlantCultureTypeExcel {
    @Excel(name = "主键")
    private Long id;
    @Excel(name = "用地类型")
    private String landType;
    @Excel(name = "种植/养殖品种")
    private String plantOrCultureType;
    @Excel(name = "排序")
    private Integer sort;
    @Excel(name = "是否启用：0不启用 1：启用")
    private Integer isUsed;
    @Excel(name = "备注")
    private String remark;

}