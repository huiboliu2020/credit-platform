package io.renren.modules.business.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 标签
 *
 */
@Data
public class FarmerDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private String village_name;
    private String address;
    private String type_desc;
    private String fname;
    private String relationship_desc;
    private String phone;
    private String sex_desc;
    private String idnumber;
    private String nation;
    private String contracted_land_area2;
    private String homestead_area1;
    // 数据校验结果
    private String sjjyjg;
}
