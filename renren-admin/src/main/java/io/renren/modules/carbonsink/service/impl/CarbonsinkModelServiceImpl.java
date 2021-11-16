package io.renren.modules.carbonsink.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.renren.common.constant.Constant;
import io.renren.common.exception.RenException;
import io.renren.common.page.PageData;
import io.renren.common.service.impl.CrudServiceImpl;
import io.renren.modules.carbonsink.dao.CarbonsinkModelDao;
import io.renren.modules.carbonsink.dto.CarbonsinkModelDTO;
import io.renren.modules.carbonsink.entity.CarbonsinkModelEntity;
import io.renren.modules.carbonsink.service.CarbonsinkModelService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 碳汇测算模型管理
 *
 * @author zp
 * @since 1.0.0 2021-11-05
 */
@Service
public class CarbonsinkModelServiceImpl extends CrudServiceImpl<CarbonsinkModelDao, CarbonsinkModelEntity, CarbonsinkModelDTO> implements CarbonsinkModelService {

    @Override
    public void save(CarbonsinkModelDTO dto) {
        this.checkSuitYears(dto);
        super.save(dto);
    }

    @Override
    public void update(CarbonsinkModelDTO dto) {
        this.checkSuitYears(dto);
        super.update(dto);
    }

    /**
     * 查询当前品种已存在模型记录，判断所选品种适用年份是否已存在
     */
    private void checkSuitYears(CarbonsinkModelDTO dto) {
        QueryWrapper<CarbonsinkModelEntity> qw = new QueryWrapper();
        qw.eq("plant_type_id", dto.getPlantTypeId());
        qw.ne(dto.getId() != null, "id", dto.getId());
        List<CarbonsinkModelEntity> models = baseDao.selectList(qw);
        models.forEach(v -> {
            Collection<String> intersection = CollUtil.intersection(Arrays.asList(dto.getYears().split(",")), Arrays.asList(v.getYears().split(",")));
            if("9999".equals(v.getYears()) || "9999".equals(dto.getYears()) || intersection.size() > 0) {
                throw new RenException("该品种适用年份存在重复记录，请重新选择");
            }
        });
    }

    @Override
    public PageData<CarbonsinkModelDTO> page(Map<String, Object> params) {
        //分页
        IPage<CarbonsinkModelEntity> page = getPage(params, Constant.CREATE_DATE, false);
        //查询
        List<CarbonsinkModelDTO> list = baseDao.getList(params);
        return getPageData(list, page.getTotal(), CarbonsinkModelDTO.class);
    }

    @Override
    public QueryWrapper<CarbonsinkModelEntity> getWrapper(Map<String, Object> params){
        String id = (String)params.get("id");

        QueryWrapper<CarbonsinkModelEntity> wrapper = new QueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(id), "id", id);

        return wrapper;
    }
}
