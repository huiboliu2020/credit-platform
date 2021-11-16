package io.renren.modules.regions.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.renren.common.service.impl.CrudServiceImpl;
import io.renren.modules.regions.dao.BusRegionsDao;
import io.renren.modules.regions.dto.BusRegionsDTO;
import io.renren.modules.regions.entity.BusRegionsEntity;
import io.renren.modules.regions.service.BusRegionsService;
import io.renren.modules.regions.vo.BusRegionsVo;
import io.renren.modules.security.user.SecurityUser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Brett Wang battle001@qq.com
 * @since 1.0.0 2020-07-18
 */
@Service
public class BusRegionsServiceImpl extends CrudServiceImpl<BusRegionsDao, BusRegionsEntity, BusRegionsDTO> implements BusRegionsService {

    @Override
    public QueryWrapper<BusRegionsEntity> getWrapper(Map<String, Object> params) {
        String id = (String) params.get("id");
        QueryWrapper<BusRegionsEntity> wrapper = new QueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(id), "id", id);
        return wrapper;
    }

    @Override
    public List<BusRegionsVo> getRegions(String id, Integer firstInto) {
        int length = 0;
        Map params = new HashMap();
        // 说明第一一次加载加载省级信息
        if ("000000".equals(id)) {
            id = null;
            length = 2;
        } else {
            if (firstInto != null && firstInto == 1) {//第一次进入
                if (id.length() == 6 || id.length() == 9) {
                    length = id.length();
                } else {
                    length = id.length();
                }
            } else {
                if (id.length() == 6 || id.length() == 9) {
                    length = id.length() + 3;
                } else {
                    length = id.length() + 2;
                }
            }
        }
        if (id != null) {
            params.put("id", id + "%");
        }
        params.put("length", length);
        return baseDao.findRegions(params);
    }

    @Override
    public List<BusRegionsVo> getAll(String regionId) {
        //省级
        List<BusRegionsVo> regions1 = this.getRegions(regionId, 1);
        for (BusRegionsVo region : regions1) {
            //市级
            List<BusRegionsVo> regions2 = this.getRegions(region.getId(), 2);
            if (!regions2.isEmpty()) {
                region.setChildren(regions2);

                for (BusRegionsVo busRegionsEntity : regions2) {
                    //县级
                    List<BusRegionsVo> regions3 = this.getRegions(busRegionsEntity.getId(), 2);
                    if (!regions3.isEmpty()) {
                        busRegionsEntity.setChildren(regions3);

                        for (BusRegionsVo regionsEntity : regions3) {
                            if (!"130201".equalsIgnoreCase(regionsEntity.getId())) {
                                //乡级
                                List<BusRegionsVo> regions4 = this.getRegions(regionsEntity.getId(), 2);
                                if (!regions4.isEmpty()) {
                                    regionsEntity.setChildren(regions4);
                                    for (BusRegionsVo regionsEntity2 : regions4) {
                                        //村级
                                        List<BusRegionsVo> regions5 = this.getRegions(regionsEntity2.getId(), 2);
                                        if (!regions5.isEmpty()) {
                                            regionsEntity2.setChildren(regions5);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return regions1;
    }

    @Override
    public List<BusRegionsEntity> getRegionsByRegionid(String id, Integer firstInto) {
        int length = 0;
        Map params = new HashMap();
        // 说明第一一次加载加载省级信息
        if ("000000".equals(id)) {
            id = null;
            length = 2;
        } else {
            if (firstInto != null && firstInto == 1) {//第一次进入
                if (id.length() == 6 || id.length() == 9) {
                    length = id.length();
                } else {
                    length = id.length();
                }
            } else {
                if (id.length() == 6 || id.length() == 9) {
                    length = id.length() + 3;
                } else {
                    length = id.length() + 2;
                }
            }
        }
        if (id != null) {
            params.put("id", id + "%");
        }
        params.put("length", length);
        return baseDao.findRegionsByRegionid(params);
    }

    @Override
    public BusRegionsEntity getOneRegionsByRegionid(String regionId) {
        return baseDao.getOneRegionsByRegionid(regionId);
    }

    @Override
    public BusRegionsEntity getLastRegionId(String regionId) {
        int length = 0;
        Map params = new HashMap();
        if (regionId.length() == 9 || regionId.length() == 12) {
            length = regionId.length() - 3;
        } else if (regionId.length() == 6) {
            length = regionId.length() - 2;
        } else {
            length = regionId.length() - 2;
        }
        if (regionId != null) {
            if (regionId.length() == 9 || regionId.length() == 12) {
                params.put("regionId", regionId.substring(0, regionId.length() - 3));
            } else if (regionId.length() == 6) {
                params.put("regionId", regionId.substring(0, regionId.length() - 2));
            } else {
                params.put("regionId", regionId.substring(0, regionId.length() - 2));
            }
        }
        params.put("length", length);
        return baseDao.getLastRegionId(params);
    }

    @Override
    public List<BusRegionsEntity> getNextRegionId(String regionId) {
        int length = 0;
        Map params = new HashMap();
        if (regionId == null) {
            regionId = SecurityUser.getUser().getRegionId();
        }
        if (regionId.length() == 6 || regionId.length() == 9) {
            length = regionId.length() + 3;
        } else {
            length = regionId.length() + 2;
        }
        if (regionId != null) {
            params.put("id", regionId + "%");
        }
        params.put("length", length);
        return baseDao.findRegionsByRegionid(params);
    }

    @Override
    public List<BusRegionsDTO> getList(Map<String, Object> params) {

        int length = 0;
        String regionid = (String) params.get("regionid");
        String type = (String) params.get("type");
        if (type.equalsIgnoreCase("2")) {//查询子地区
            if (regionid.length() == 6 || regionid.length() == 9) {
                length = regionid.length() + 3;
            } else {
                length = regionid.length() + 2;
            }
            params.put("length", length);
        }
        //查询列表
        List<BusRegionsEntity> entityList = baseDao.getList(params);

        List<BusRegionsDTO> dtoList = new ArrayList<>(entityList.size());
        for (BusRegionsEntity entity : entityList) {
            BusRegionsDTO dto = new BusRegionsDTO();
            BeanUtils.copyProperties(entity, dto);
            dto.setHasChildren(entity.getHashchildarea() != 1);
            dtoList.add(dto);
        }
        return dtoList;
    }

    @Override
    public int selectCountRegion(String regionId) {
        return baseDao.selectCountRegion(regionId);
    }

    @Override
    public BusRegionsEntity selectRegion(String regionId) {
        return baseDao.selectRegion(regionId);
    }
}
