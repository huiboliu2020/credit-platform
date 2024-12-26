package io.renren.modules.business.excel;


import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class HomesteadOwnerExcel {
    @Excel(name = "所有权人代码")
    private String suyqrdm;

    @Excel(name = "区域代码")
    private String qydm;

    @Excel(name = "所有权人名称")
    private String suyqrmc;

    @Excel(name = "所有权性质")
    private String suyqxz_desc;

    @Excel(name = "代表人姓名")
    private String dbrxm;

    @Excel(name = "代表人证件类型")
    private String dbrzjlx_desc;

    @Excel(name = "代表人证件号码")
    private String dbrzjhm;

    @Excel(name = "代表人联系电话")
    private String dbrlxdh;

    @Excel(name = "代表人通讯地址")
    private String dbrtxdz;

    @Excel(name = "代表人邮政编码")
    private String dbryzbm;

    @Excel(name = "是否成立农村集体经济组织")
    private String sfclncjtjjzz_desc;

    @Excel(name = "数据来源")
    private String sjly_desc;

    @Excel(name = "数据校验结果")
    private String sjjyjg;

}
