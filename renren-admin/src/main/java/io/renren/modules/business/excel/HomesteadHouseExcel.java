package io.renren.modules.business.excel;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class HomesteadHouseExcel {

    @Excel(name = "宅基地代码")
    private String zjddm;

    @Excel(name = "农民房屋代码")
    private String nmfwdm;

    @Excel(name = "不动产单元号")
    private String bdcdyh;

    @Excel(name = "农民房屋面积（㎡）")
    private String nmfwmj;

    @Excel(name = "自然幢号（㎡）")
    private String zrzh;

    @Excel(name = "幢号")
    private String nmfwzh;

    @Excel(name = "坐落")
    private String zl;

    @Excel(name = "户型")
    private String hx_desc;

    @Excel(name = "户型结构")
    private String hxjg_desc;

    @Excel(name = "房屋结构")
    private String fwjg_desc;

    @Excel(name = "房屋用途")
    private String fwyt_desc;

    @Excel(name = "房基占地面积（㎡）")
    private String fjzdmj;

    @Excel(name = "建筑面积（㎡）")
    private String jzmj;

    @Excel(name = "是否纠纷")
    private String sfjf_desc;

    @Excel(name = "是否查封")
    private String sfcf_desc;

    @Excel(name = "房屋类型")
    private String fwlx_desc;

    @Excel(name = "房屋性质")
    private String fwxz_desc;

    @Excel(name = "数据来源")
    private String sjly_desc;

    @Excel(name = "数据校验结果")
    private String sjjyjg;
}
