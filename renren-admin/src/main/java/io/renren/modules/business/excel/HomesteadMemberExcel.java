package io.renren.modules.business.excel;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class HomesteadMemberExcel {
    @Excel(name = "农户代码")
    private String nhdm;
    @Excel(name = "姓名")
    private String xm;
    @Excel(name = "证件类型")
    private String zjlx_desc;
    @Excel(name = "证件号码")
    private String zjhm;
    @Excel(name = "性别")
    private String xb_desc;
    @Excel(name = "与户主关系")
    private String yhzgx_desc;
    @Excel(name = "户口类型")
    private String hklx_desc;
    @Excel(name = "联系电话")
    private String lxdh;
    @Excel(name = "婚姻状况")
    private String hyzk_desc;
    @Excel(name = "是否本集体经济组织成员")
    private String sfbjtjjzzcy_desc;
    @Excel(name = "数据来源")
    private String sjly_desc;

    @Excel(name = "数据校验结果")
    private String sjjyjg;
}
