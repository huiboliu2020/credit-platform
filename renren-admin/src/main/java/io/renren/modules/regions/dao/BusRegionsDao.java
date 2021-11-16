package io.renren.modules.regions.dao;

import io.renren.common.dao.BaseDao;
import io.renren.modules.regions.entity.BusRegionsEntity;
import io.renren.modules.regions.vo.BusRegionsVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * @author Brett Wang battle001@qq.com
 * @since 1.0.0 2020-07-18
 */
@Mapper
public interface BusRegionsDao extends BaseDao<BusRegionsEntity> {
    List<BusRegionsEntity> findRegionsByRegionid(Map param);

    BusRegionsEntity getOneRegionsByRegionid(String regionId);

    List<BusRegionsEntity> getList(Map<String, Object> params);

    BusRegionsEntity getLastRegionId(Map params);

    List<BusRegionsVo> findRegions(Map params);

    int selectCountRegion(String regionId);

    BusRegionsEntity selectRegion(String regionId);
}