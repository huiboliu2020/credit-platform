package io.renren.modules.business.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 标签
 *
 */
@Data
public class HomesteadFarmerDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String ysdm;
    private String suyqrdm;
    private String nhdm;

    private String hzxm;

    private String hzzjlx_desc;

    private String hzzjhm;

    private String txdz;

    private String hncysl;

    private String sfwbh_desc;

    private String sfpkh_desc;

    private String sjly_desc;

    // 数据校验结果
    private String sjjyjg;
}
