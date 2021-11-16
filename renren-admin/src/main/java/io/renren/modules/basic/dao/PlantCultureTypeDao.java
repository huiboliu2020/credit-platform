package io.renren.modules.basic.dao;

import io.renren.common.dao.BaseDao;
import io.renren.modules.basic.entity.PlantCultureTypeEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 种植/养殖品种表
 *
 * @author lcr
 * @since 1.0.0 2021-11-02
 */
@Mapper
public interface PlantCultureTypeDao extends BaseDao<PlantCultureTypeEntity> {
	
}