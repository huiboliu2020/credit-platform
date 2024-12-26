package io.renren.modules.business.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "宅基地信息")
public class HomesteadDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    // 宅基地代码
    private String zjddm;
    // 宅基地批准面积
    private String zjdpzmj;
    // 是否超占
    private String sfcz_desc;
    // 超占面积
    private String czmj;

    // 宅基地取得方式
    private String zjdqdfs_desc;
    // 宅基地取得时间
    private String zjdqdsj;
    // 是否发证
    private String sffz_desc;
    // 证书号
    private String zsh;
    // 发证单位
    private String fzdw;
    // 数据来源
    private String sjly_desc;

    // 数据校验结果
    private String sjjyjg;

}
