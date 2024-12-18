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
    @JsonProperty("village_name")
    private String village_name;

    @Excel(name = "地址")
    private String address;

    @Excel(name = "农户类型")
    @JsonProperty("type_desc")
    private String type_desc;

    @Excel(name = "农户姓名")
    private String fname;

    @Excel(name = "与户主关系")
    @JsonProperty("relationship_desc")
    private String relationship_desc;

    @Excel(name = "联系方式")
    private String phone;

    @Excel(name = "性别")
    @JsonProperty("sex_desc")
    private String sex_desc;

    @Excel(name = "身份证号")
    private String idnumber;

    @Excel(name = "民族")
    private String nation;

    @Excel(name = "承包地确权面积（亩）")
    @JsonProperty("contracted_land_area2")
    private String contracted_land_area2;

    @Excel(name = "宅基地使用面积（平米）")
    @JsonProperty("homestead_area1")
    private String homestead_area1;

    //    @Excel(name = "ID")
//    private Long id;
//    @Excel(name = "省id")
//    private String province_id;
//    @Excel(name = "省")
//    private String province_name;
//    @Excel(name = "城市id")
//    private String cityId;
//    @Excel(name = "城市")
//    private String cityName;
//    @Excel(name = "乡镇id")
//    private String countyId;
//    @Excel(name = "乡镇")
//    private String countyName;
//    @Excel(name = "类别id")
//    private Long cid;
//    @Excel(name = "标签名称")
//    private String family_code;
//    @Excel(name = "标签名称")
//    private String farmer_id;
//    @Excel(name = "relationship_code")
//    private String relationship_code;
//    @Excel(name = "sex_code")
//    private String sex_code;
}
