package io.renren.modules.basic.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.renren.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 种植/养殖品种表
 *
 * @author lcr
 * @since 1.0.0 2021-11-02
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("tb_plant_culture_type")
public class PlantCultureTypeEntity extends BaseEntity {
	private static final long serialVersionUID = 1L;

    /**
     * 用地类型
     */
	private String landType;
    /**
     * 种植/养殖品种
     */
	private String plantOrCultureType;

	/**
	 * 碳汇/碳排放：0：碳汇 1：碳排放
	 */
	private Integer carbonType;
    /**
     * 排序
     */
	private Integer sort;
    /**
     * 是否启用：0不启用 1：启用
     */
	private Integer isUsed;
    /**
     * 备注
     */
	private String remark;
}