package io.renren.modules.business.excel;


import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;


@Data
public class HomesteadExcel {

    @Excel(name = "宅基地代码")
    private String zjddm;

    @Excel(name = "宅基地批准面积")
    private String zjdpzmj;

    @Excel(name = "是否超占")
    private String sfcz_desc;

    @Excel(name = "超占面积")
    private String czmj;

    @Excel(name = "宅基地取得方式")
    private String zjdqdfs_desc;

    @Excel(name = "宅基地取得时间")
    private String zjdqdsj;

    @Excel(name = "是否发证")
    private String sffz_desc;

    @Excel(name = "证书号")
    private String zsh;

    @Excel(name = "发证单位")
    private String fzdw;

    @Excel(name = "数据来源")
    private String sjly_desc;

    @Excel(name = "数据校验结果")
    private String sjjyjg;
}
