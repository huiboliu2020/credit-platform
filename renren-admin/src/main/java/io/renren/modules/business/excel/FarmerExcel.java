package io.renren.modules.business.excel;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 标签
 *
 * @author liuxiaolin liuxiaolin@pingpukj.com
 * @since 1.0.0 2022-01-06
 */
@Data
public class FarmerExcel {

    @Excel(name = "地区")
    private String village_name;

    @Excel(name = "地址")
    private String address;

    @Excel(name = "农户类型")
    private String type_desc;

    @Excel(name = "农户姓名")
    private String fname;

    @Excel(name = "与户主关系")
    private String relationship_desc;

    @Excel(name = "联系方式")
    private String phone;

    @Excel(name = "性别")
    private String sex_desc;

    @Excel(name = "身份证号")
    private String idnumber;

    @Excel(name = "民族")
    private String nation;

    @Excel(name = "承包地确权面积（亩）")
    private String contracted_land_area2;

    @Excel(name = "宅基地使用面积（平米）")
    private String homestead_area1;

    @Excel(name = "数据校验结果")
    private String sjjyjg;
}
