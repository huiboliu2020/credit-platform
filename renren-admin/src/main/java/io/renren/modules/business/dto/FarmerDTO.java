package io.renren.modules.business.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 标签
 *
 * @author liuxiaolin liuxiaolin@pingpukj.com
 * @since 1.0.0 2022-01-06
 */
@Data
public class FarmerDTO implements Serializable {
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

}
