package io.renren.modules.regions.excel;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

import java.util.Date;

/**
 * @author Brett Wang battle001@qq.com
 * @since 1.0.0 2020-07-18
 */
@Data
public class BusRegionsExcel {
    @Excel(name = "")
    private Long id;
    @Excel(name = "")
    private String regionid;
    @Excel(name = "")
    private String regionseq;
    @Excel(name = "")
    private String regname;
    @Excel(name = "")
    private Integer hashchildarea;
    @Excel(name = "")
    private Long creator;
    @Excel(name = "")
    private Date createDate;

}