package io.renren.modules.regions.service;

import io.renren.common.service.CrudService;
import io.renren.modules.regions.dto.BusRegionsDTO;
import io.renren.modules.regions.entity.BusRegionsEntity;
import io.renren.modules.regions.vo.BusRegionsVo;

import java.util.List;
import java.util.Map;

/**
 * @author Brett Wang battle001@qq.com
 * @since 1.0.0 2020-07-18
 */
public interface BusRegionsService extends CrudService<BusRegionsEntity, BusRegionsDTO> {

    public List<BusRegionsEntity> getRegionsByRegionid(String id,Integer firstInto);

    BusRegionsEntity getOneRegionsByRegionid(String regionId);

    List<BusRegionsEntity> getNextRegionId(String regionId);

    List<BusRegionsDTO> getList(Map<String, Object> params);

    BusRegionsEntity getLastRegionId(String regionId);

    List<BusRegionsVo> getAll(String regionId);

    List<BusRegionsVo> getRegions(String id, Integer firstInto);

    int selectCountRegion(String regionId);

    BusRegionsEntity selectRegion(String regionId);
}