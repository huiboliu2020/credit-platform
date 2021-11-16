package io.renren.modules.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.renren.common.service.impl.CrudServiceImpl;
import io.renren.modules.basic.dao.PlantCultureTypeDao;
import io.renren.modules.basic.dto.PlantCultureTypeDTO;
import io.renren.modules.basic.entity.PlantCultureTypeEntity;
import io.renren.modules.basic.service.PlantCultureTypeService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 种植/养殖品种表
 *
 * @author lcr
 * @since 1.0.0 2021-11-02
 */
@Service
public class PlantCultureTypeServiceImpl extends CrudServiceImpl<PlantCultureTypeDao, PlantCultureTypeEntity, PlantCultureTypeDTO> implements PlantCultureTypeService {

    @Override
    public QueryWrapper<PlantCultureTypeEntity> getWrapper(Map<String, Object> params){
        String id = (String)params.get("id");
        String landType = (String) params.get("landType");
        QueryWrapper<PlantCultureTypeEntity> wrapper = new QueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(id), "id", id);
        wrapper.eq(StringUtils.isNotBlank(landType), "land_type", landType);
        if (null != params.get("carbonType")){
            int carbonType = (int) params.get("carbonType");
            wrapper.eq("carbon_type", carbonType);
        }
        if (null != params.get("isUsed")){
            int isUsed = (int) params.get("isUsed");
            wrapper.eq("is_used", isUsed);
        }
        return wrapper;
    }


}