package io.renren.modules.business.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "宅基地房屋基础信息")
public class HomesteadHouseDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String zjddm;
    private String nmfwdm;
    private String bdcdyh;
    private String nmfwmj;
    private String zrzh;
    private String nmfwzh;
    private String zl;
    private String hx_desc;
    private String hxjg_desc;
    private String fwjg_desc;
    private String fwyt_desc;
    private String fjzdmj;
    private String jzmj;
    private String sfjf_desc;
    private String sfcf_desc;
    private String fwlx_desc;
    private String fwxz_desc;
    private String sjly_desc;
    // 数据校验结果
    private String sjjyjg;
}
