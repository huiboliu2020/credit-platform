package io.renren.modules.carbonsink.dao;

import io.renren.common.dao.BaseDao;
import io.renren.modules.carbonsink.dto.CarbonsinkModelDTO;
import io.renren.modules.carbonsink.entity.CarbonsinkModelEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * 碳汇测算模型管理
 *
 * @author zp
 * @since 1.0.0 2021-11-05
 */
@Mapper
public interface CarbonsinkModelDao extends BaseDao<CarbonsinkModelEntity> {

    List<CarbonsinkModelDTO> getList(Map<String, Object> params);
}
