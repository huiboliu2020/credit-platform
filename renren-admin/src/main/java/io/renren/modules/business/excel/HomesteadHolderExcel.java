package io.renren.modules.business.excel;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class HomesteadHolderExcel {
    @Excel(name = "使用权人代码")
    private String shyqrdm;
    @Excel(name = "不动产单元号")
    private String bdcdyh;
    @Excel(name = "宅基地代码")
    private String zjddm;
    @Excel(name = "农民房屋代码")
    private String nmfwdm;
    @Excel(name = "权利人名称")
    private String shyqrdbxm;
    @Excel(name = "不动产权证号")
    private String bdcqzh;
    @Excel(name = "证件类型")
    private String shyqrdbzjlx_desc;
    @Excel(name = "证件号")
    private String shyqrdbzjhm;
    @Excel(name = "发证机关")
    private String fzjg;
    @Excel(name = "权利人类型")
    private String qlrlx_desc;
    @Excel(name = "是否农村集体经济组织成员")
    private String sfbncjtjjzzcy_desc;
    @Excel(name = "户口类型")
    private String hklx_desc;

    @Excel(name = "数据校验结果")
    private String sjjyjg;
}
