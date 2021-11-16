package io.renren.modules.basic.service;

import io.renren.common.page.PageData;
import io.renren.modules.basic.dto.SubjectManageDTO;

import java.util.Map;

public interface SubjectManageService {
    PageData<SubjectManageDTO> page(Map<String, Object> params);
}
