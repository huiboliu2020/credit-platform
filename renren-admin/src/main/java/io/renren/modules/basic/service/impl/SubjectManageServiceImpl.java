package io.renren.modules.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.renren.common.constant.Constant;
import io.renren.common.page.PageData;
import io.renren.common.utils.ConvertUtils;
import io.renren.modules.basic.dto.SubjectManageDTO;
import io.renren.modules.basic.service.SubjectManageService;
import io.renren.modules.carbonsink.entity.CarbonsinkModelEntity;
import io.renren.modules.sys.dao.SysUserDao;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SubjectManageServiceImpl implements SubjectManageService {

    @Autowired
    SysUserDao userDao;

    @Override
    public PageData<SubjectManageDTO> page(Map<String, Object> params) {
        //分页
        IPage<SubjectManageDTO> page = getPage(params, "year", false);
        //查询
        List<SubjectManageDTO> list = userDao.getSubjectManage(params);
        return getPageData(list, page.getTotal(), SubjectManageDTO.class);
    }


    public PageData<SubjectManageDTO> getPageData(List<SubjectManageDTO> list, long total, Class<SubjectManageDTO> target) {
        List<SubjectManageDTO> targetList = ConvertUtils.sourceToTarget(list, target);

        return new PageData<>(targetList, total);
    }


    public QueryWrapper<CarbonsinkModelEntity> getWrapper(Map<String, Object> params) {
        String id = (String) params.get("id");

        QueryWrapper<CarbonsinkModelEntity> wrapper = new QueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(id), "id", id);

        return wrapper;
    }


    protected IPage<SubjectManageDTO> getPage(Map<String, Object> params, String defaultOrderField, boolean isAsc) {
        //分页参数
        long curPage = 1;
        long limit = 10;

        if (params.get(Constant.PAGE) != null) {
            curPage = Long.parseLong((String) params.get(Constant.PAGE));
        }
        if (params.get(Constant.LIMIT) != null) {
            limit = Long.parseLong((String) params.get(Constant.LIMIT));
        }

        //分页对象
        Page<SubjectManageDTO> page = new Page<>(curPage, limit);

        //分页参数
        params.put(Constant.PAGE, page);

        //排序字段
        String orderField = (String) params.get(Constant.ORDER_FIELD);
        String order = (String) params.get(Constant.ORDER);

        //前端字段排序
        if (com.baomidou.mybatisplus.core.toolkit.StringUtils.isNotBlank(orderField) && com.baomidou.mybatisplus.core.toolkit.StringUtils.isNotBlank(order)) {
            if (Constant.ASC.equalsIgnoreCase(order)) {
                return page.addOrder(OrderItem.asc(orderField));
            } else {
                return page.addOrder(OrderItem.desc(orderField));
            }
        }

        //没有排序字段，则不排序
        if (com.baomidou.mybatisplus.core.toolkit.StringUtils.isBlank(defaultOrderField)) {
            return page;
        }

        //默认排序
        if (isAsc) {
            page.addOrder(OrderItem.asc(defaultOrderField));
        } else {
            page.addOrder(OrderItem.desc(defaultOrderField));
        }

        return page;
    }
}
