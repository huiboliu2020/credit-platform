package io.renren.modules.carbonsink.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.renren.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 碳汇测算模型管理
 *
 * @author zp
 * @since 1.0.0 2021-11-05
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("tb_carbon_sink_model")
public class CarbonsinkModelEntity extends BaseEntity {
	private static final long serialVersionUID = 1L;

    /**
     * 测算模型名称
     */
	private String modelName;
    /**
     * 用地类型字典值
     */
	private String landTypeId;
    /**
     * 种植/养殖/消耗品种id
     */
	private Long plantTypeId;
    /**
     * 经济系数
     */
	private Double coefficient;
    /**
     * 含水量
     */
	private Double waterContent;
    /**
     * 碳吸收率或湿地固碳速率
     */
	private Double carbonRate;
    /**
     * 转换或温度带修正因子
     */
	private Double factor;
    /**
     * 40年固碳量（kg/m2）
     */
	private Integer carbonVolume;
    /**
     * 温度带
     */
	private String thermalBelts;
    /**
     * 计量单位
     */
	private String unit;
    /**
     * 适用年份，逗号分隔
     */
	private String years;
    /**
     * 附件地址，逗号分隔
     */
	private String attachments;
    /**
     * 说明
     */
	private String remark;
}
