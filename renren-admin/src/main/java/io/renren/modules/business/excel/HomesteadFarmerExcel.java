package io.renren.modules.business.excel;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

/**
 * 标签
 *
 * @author liuxiaolin liuxiaolin@pingpukj.com
 * @since 1.0.0 2022-01-06
 */
@Data
public class HomesteadFarmerExcel {

    @Excel(name = "要素代码")
    private String ysdm;

    @Excel(name = "所有权人代码")
    private String suyqrdm;

    @Excel(name = "农户代码")
    private String nhdm;

    @Excel(name = "户主姓名")
    private String hzxm;

    @Excel(name = "户主证件类型")
    private String hzzjlx_desc;

    @Excel(name = "户主证件号码")
    private String hzzjhm;

    @Excel(name = "通讯地址")
    private String txdz;

    @Excel(name = "户内成员数量")
    private String hncysl;

    @Excel(name = "是否五保户")
    private String sfwbh_desc;

    @Excel(name = "是否贫困户")
    private String sfpkh_desc;

    @Excel(name = "数据来源")
    private String sjly_desc;

    @Excel(name = "数据校验结果")
    private String sjjyjg;
}
