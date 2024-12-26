package io.renren.modules.business.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "宅基地所有权人信息")
public class HomesteadOwnerDto implements Serializable {
    private static final long serialVersionUID = 1L;
    private String suyqrdm;
    private String qydm;
    private String suyqrmc;
    private String suyqxz_desc;
    private String dbrxm;
    private String dbrzjlx_desc;
    private String dbrzjhm;
    private String dbrlxdh;
    private String dbrtxdz;
    private String dbryzbm;
    private String sfclncjtjjzz_desc;
    private String sjly_desc;
    // 数据校验结果
    private String sjjyjg;
}
