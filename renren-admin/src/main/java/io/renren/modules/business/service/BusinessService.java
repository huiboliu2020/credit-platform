package io.renren.modules.business.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import io.renren.common.exception.ErrorCode;
import io.renren.common.exception.RenException;
import io.renren.common.page.PageData;
import io.renren.common.utils.CommonUtils;
import io.renren.modules.business.dto.*;
import io.renren.modules.business.excel.HomesteadHolderExcel;
import io.renren.modules.business.excel.HomesteadMemberExcel;
import io.renren.modules.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.modelmapper.ModelMapper;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 各业务数据服务类
 */
@Service
@Slf4j
public class BusinessService {

    @Autowired
    private RestHighLevelClient client;
    private final ModelMapper modelMapper = new ModelMapper();

    /**
     * 从es中分页查询农户基础信息
     * rsr_dm_farmer_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> farmerPage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加按农户姓名检索条件
        String fname = (String) params.get("fname");
        if (StrUtil.isNotEmpty(fname)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("fname.keyword", "*" + fname + "*"));
        }

        // 增加按身份证号检索条件
        String idnumber = (String) params.get("idnumber");
        if (StrUtil.isNotEmpty(idnumber)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("idnumber.keyword", "*" + idnumber + "*"));
        }

        // 增加按联系方式检索条件
        String phone = (String) params.get("phone");
        if (StrUtil.isNotEmpty(phone)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("phone.keyword", "*" + phone + "*"));
        }
        if (org.apache.commons.lang3.StringUtils.isNotEmpty(ObjectUtils.toString(params.get("farmer_id")))) {
            boolQueryBuilder.must(QueryBuilders.termQuery("farmer_id.keyword", params.get("farmer_id").toString()));
        }
        PageData<Map<String, Object>> page = getMapPageData("rsr_app_farmer_base_info_sym_df_offline", boolQueryBuilder, params);
        // 证件号码和手机号脱敏
        page.getList().forEach(v -> {
            String idnumber2 = Convert.toStr(v.get("idnumber"), "");
            v.put("idnumber", DesensitizedUtil.idCardNum(idnumber2, 6, idnumber2.length() >= 18 ? 4 : 3));
            String phone2 = Convert.toStr(v.get("phone"), "");
            v.put("phone", DesensitizedUtil.mobilePhone(phone2));
        });

        return page;
    }

    public List<FarmerDTO> farmerExport(Map<String, Object> params, HttpServletResponse response) {
        try {

            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            // 增加按地区检索条件
            String regionId = (String) params.get("regionId");
            this.addRegionQueryCondition(boolQueryBuilder, regionId);

            // 增加按农户姓名检索条件
            String fname = (String) params.get("fname");
            if (StrUtil.isNotEmpty(fname)) {
                boolQueryBuilder.must(QueryBuilders.wildcardQuery("fname.keyword", "*" + fname + "*"));
            }

            // 增加按身份证号检索条件
            String idnumber = (String) params.get("idnumber");
            if (StrUtil.isNotEmpty(idnumber)) {
                boolQueryBuilder.must(QueryBuilders.wildcardQuery("idnumber.keyword", "*" + idnumber + "*"));
            }

            // 增加按联系方式检索条件
            String phone = (String) params.get("phone");
            if (StrUtil.isNotEmpty(phone)) {
                boolQueryBuilder.must(QueryBuilders.wildcardQuery("phone.keyword", "*" + phone + "*"));
            }
            List<Map<String, Object>> listMap = getMapListData("rsr_app_farmer_base_info_df_offline", boolQueryBuilder, params);

            // 证件号码和手机号脱敏
            listMap.forEach(v -> {
                String idnumber2 = Convert.toStr(v.get("idnumber"), "");
                v.put("idnumber", DesensitizedUtil.idCardNum(idnumber2, 6, idnumber2.length() >= 18 ? 4 : 3));
                String phone2 = Convert.toStr(v.get("phone"), "");
                v.put("phone", DesensitizedUtil.mobilePhone(phone2));
            });

            List<FarmerDTO> list = listMap.stream()
                    .map(map -> {
                        FarmerDTO dto = modelMapper.map(map, FarmerDTO.class);
                        // 可能需要额外的处理以确保类型转换正确
                        return dto;
                    })
                    .collect(Collectors.toList());

            return list;
        } catch (Exception e) {
            throw new RenException(ErrorCode.ACT_MODEL_EXPORT_ERROR);
        }
    }


    public List<HomesteadFarmerDTO> homesteadFarmerExport(Map<String, Object> params, HttpServletResponse response) {
        try {

            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

            // 增加按地区检索条件
            String regionId = (String) params.get("regionId");
            this.addRegionQueryCondition(boolQueryBuilder, regionId);

            // 增农农户代码检索条件
            String nhdm = (String) params.get("nhdm");
            if (StrUtil.isNotEmpty(nhdm)) {
                boolQueryBuilder.must(QueryBuilders.wildcardQuery("nhdm.keyword", "*" + nhdm + "*"));
            }

            // 增农户主姓名检索条件
            String hzxm = (String) params.get("hzxm");
            if (StrUtil.isNotEmpty(hzxm)) {
                boolQueryBuilder.must(QueryBuilders.wildcardQuery("hzxm.keyword", "*" + hzxm + "*"));
            }

            // 增加户主证件类型检索条件
            String hzzjlx = (String) params.get("hzzjlx");
            if (StrUtil.isNotEmpty(hzzjlx)) {
                boolQueryBuilder.must(QueryBuilders.termQuery("hzzjlx", hzzjlx));
            }

            // 增农户主证件号码检索条件
            String hzzjhm = (String) params.get("hzzjhm");
            if (StrUtil.isNotEmpty(hzzjhm)) {
                boolQueryBuilder.must(QueryBuilders.wildcardQuery("hzzjhm.keyword", "*" + hzzjhm + "*"));
            }

            // 增加是否五保户检索条件
            String sfwbh = (String) params.get("sfwbh");
            if (StrUtil.isNotEmpty(sfwbh)) {
                boolQueryBuilder.must(QueryBuilders.termQuery("sfwbh", sfwbh));
            }

            // 增加是否贫困户检索条件
            String sfpkh = (String) params.get("sfpkh");
            if (StrUtil.isNotEmpty(sfpkh)) {
                boolQueryBuilder.must(QueryBuilders.termQuery("sfpkh", sfpkh));
            }

            // 增加数据来源检索条件
            String sjly = (String) params.get("sjly");
            if (StrUtil.isNotEmpty(sjly)) {
                boolQueryBuilder.must(QueryBuilders.termQuery("sjly", sjly));
            }




            List<Map<String, Object>> listMap = getMapListData("homestead_out_household_base_info_sym_df_offline", boolQueryBuilder, params);

            listMap.forEach(v -> {
                String zjhm = Convert.toStr(v.get("hzzjhm"), "");
                if (zjhm.length() >= 18) {
                    v.put("hzzjhm", DesensitizedUtil.idCardNum(zjhm, 6, 4));
                } else {
                    v.put("hzzjhm", DesensitizedUtil.idCardNum(zjhm, 6, 3));
                }
            });

            List<HomesteadFarmerDTO> list = listMap.stream()
                    .map(map -> {
                        HomesteadFarmerDTO dto = modelMapper.map(map, HomesteadFarmerDTO.class);
                        // 可能需要额外的处理以确保类型转换正确
                        return dto;
                    })
                    .collect(Collectors.toList());

            return list;
        } catch (Exception e) {
            throw new RenException(ErrorCode.ACT_MODEL_EXPORT_ERROR);
        }
    }
    /**
     * 从es中分页查询资产基础信息
     * rsr_dm_asset_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> assetPage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加按农户姓名检索条件
        String assetCode = (String) params.get("assetCode");
        if (StrUtil.isNotEmpty(assetCode)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("asset_village_seq_code.keyword", "*" + assetCode + "*"));
        }
        // 增加按asset_code
        if (org.apache.commons.lang3.StringUtils.isNotEmpty(ObjectUtils.toString(params.get("asset_code")))) {
            boolQueryBuilder.must(QueryBuilders.termQuery("asset_code.keyword", params.get("asset_code").toString()));
        }

        return getMapPageData("rsr_dm_asset_base_info_sym_df_offline", boolQueryBuilder, params);
    }

    /**
     * 从es中分页查询资源基础信息
     * rsr_dm_resource_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> resourcePage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加按添加年份检索条件
        String createMonths = (String) params.get("createMonths");
        if (StrUtil.isNotEmpty(createMonths)) {
            boolQueryBuilder.must(QueryBuilders.prefixQuery("create_months", createMonths));
        }

        // 增加按农户姓名检索条件
        String resourceClass = (String) params.get("resourceClass");
        if (StrUtil.isNotEmpty(resourceClass)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("resource_intent_class_code", resourceClass));
        }

        // 增加按联系方式检索条件
        String resourceName = (String) params.get("resourceName");
        if (StrUtil.isNotEmpty(resourceName)) {
            boolQueryBuilder.must(QueryBuilders.matchPhraseQuery("resource_name", resourceName));
        }

        return getMapPageData("rsr_dm_resource_base_info_df_offline", boolQueryBuilder, params);
    }

    /**
     * 从es中查询资金基础信息
     * rsr_dm_finance_stat_report_df_offline
     *
     * @param params
     * @return
     */
    public List<Map<String, Object>> fundList(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);
        if (StrUtil.isNotEmpty(regionId)) {
            // 统计维度：1-省，3-市，7-区县，15-乡，31-村
            int dimId = 31;
            switch (regionId.length()) {
                case 2:
                    dimId = 1;
                    break;
                case 4:
                    dimId = 3;
                    break;
                case 6:
                    dimId = 7;
                    break;
                case 9:
                    dimId = 15;
                    break;
            }
            boolQueryBuilder.must(QueryBuilders.termQuery("dim_id", dimId));
        }

        // 增加按添加年份检索条件
        String statMonths = (String) params.get("statMonths");
        if (StrUtil.isNotEmpty(statMonths)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("stat_months", statMonths));
        }

        return getMapList("rsr_app_finance_stat_report_df_offline", boolQueryBuilder, params);
    }

    /**
     * 从es中分页查询经营主体基础信息
     * rsr_dm_resource_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> businessEntityPage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加主体名称检索条件
        String businessName = (String) params.get("businessName");
        if (StrUtil.isNotEmpty(businessName)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("business_name.keyword", "*" + businessName + "*"));
        }

        // 增加主体类型检索条件
        String businessType = (String) params.get("businessType");
        if (StrUtil.isNotEmpty(businessType)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("business_type_code", businessType));
        }

        // 增加法人姓名检索条件
        String legalPersonName = (String) params.get("legalPersonName");
        if (StrUtil.isNotEmpty(legalPersonName)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("legal_person_name.keyword", "*" + legalPersonName + "*"));
        }

        // 增加按联系方式检索条件
        String phone = (String) params.get("phone");
        if (StrUtil.isNotEmpty(phone)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("phone.keyword", "*" + phone + "*"));
        }

        // 增加成立日期范围检索条件
        String startDate = (String) params.get("startDate");
        String endDate = (String) params.get("endDate");
        if (StrUtil.isNotEmpty(startDate) && StrUtil.isNotEmpty(endDate)) {
            boolQueryBuilder.must(QueryBuilders.rangeQuery("establish_date").gte(startDate).lte(endDate));
        }

        PageData<Map<String, Object>> page = getMapPageData("xny_app_business_base_info_df_offline", boolQueryBuilder, params);
        // 联系电话脱敏
        page.getList().forEach(v -> {
            String phone2 = Convert.toStr(v.get("phone"), "");
            v.put("phone", DesensitizedUtil.mobilePhone(phone2));
        });

        return page;
    }

    /**
     * 从es中分页查询宅基地基础信息ddd
     * homestead_out_homestead_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> homesteadPage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加宅基地代码检索条件
        String zjddm = (String) params.get("zjddm");
        if (StrUtil.isNotEmpty(zjddm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("zjddm.keyword", "*" + zjddm + "*"));
        }

        // 增加是否超占检索条件
        String sfcz = (String) params.get("sfcz");
        if (StrUtil.isNotEmpty(sfcz)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sfcz", sfcz));
        }

        // 增加宅基地取得方式检索条件
        String zjdqdfs = (String) params.get("zjdqdfs");
        if (StrUtil.isNotEmpty(zjdqdfs)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("zjdqdfs", zjdqdfs));
        }

        // 增加是否发证检索条件
        String sffz = (String) params.get("sffz");
        if (StrUtil.isNotEmpty(sffz)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sffz", sffz));
        }

        // 增加数据来源检索条件
        String sjly = (String) params.get("sjly");
        if (StrUtil.isNotEmpty(sjly)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sjly", sjly));
        }

        return getMapPageData("homestead_out_homestead_base_info_sym_df_offline", boolQueryBuilder, params);
    }

    public List<HomesteadDTO> exportHomestead(Map<String, Object> params, HttpServletResponse response) {
        try {

            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

            // 增加按地区检索条件
            String regionId = (String) params.get("regionId");
            this.addRegionQueryCondition(boolQueryBuilder, regionId);

            // 增加宅基地代码检索条件
            String zjddm = (String) params.get("zjddm");
            if (StrUtil.isNotEmpty(zjddm)) {
                boolQueryBuilder.must(QueryBuilders.wildcardQuery("zjddm.keyword", "*" + zjddm + "*"));
            }

            // 增加是否超占检索条件
            String sfcz = (String) params.get("sfcz");
            if (StrUtil.isNotEmpty(sfcz)) {
                boolQueryBuilder.must(QueryBuilders.termQuery("sfcz", sfcz));
            }

            // 增加宅基地取得方式检索条件
            String zjdqdfs = (String) params.get("zjdqdfs");
            if (StrUtil.isNotEmpty(zjdqdfs)) {
                boolQueryBuilder.must(QueryBuilders.termQuery("zjdqdfs", zjdqdfs));
            }

            // 增加是否发证检索条件
            String sffz = (String) params.get("sffz");
            if (StrUtil.isNotEmpty(sffz)) {
                boolQueryBuilder.must(QueryBuilders.termQuery("sffz", sffz));
            }

            // 增加数据来源检索条件
            String sjly = (String) params.get("sjly");
            if (StrUtil.isNotEmpty(sjly)) {
                boolQueryBuilder.must(QueryBuilders.termQuery("sjly", sjly));
            }

            List<Map<String, Object>> listMap = getMapListData("homestead_out_homestead_base_info_sym_df_offline", boolQueryBuilder, params);

            List<HomesteadDTO> list = listMap.stream()
                    .map(map -> {
                        HomesteadDTO dto = modelMapper.map(map, HomesteadDTO.class);
                        // 可能需要额外的处理以确保类型转换正确
                        return dto;
                    })
                    .collect(Collectors.toList());

            return list;

        } catch (Exception e) {
            throw new RenException(ErrorCode.ACT_MODEL_EXPORT_ERROR);
        }
    }
    /**
     * 从es中分页查询宅基地房屋基础信息
     * homestead_out_house_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> homesteadHousePage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加宅基地代码检索条件
        String zjddm = (String) params.get("zjddm");
        if (StrUtil.isNotEmpty(zjddm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("zjddm.keyword", "*" + zjddm + "*"));
        }

        // 增农民房屋代码检索条件
        String nmfwdm = (String) params.get("nmfwdm");
        if (StrUtil.isNotEmpty(nmfwdm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("nmfwdm.keyword", "*" + nmfwdm + "*"));
        }

        // 增农不动产单元号检索条件
        String bdcdyh = (String) params.get("bdcdyh");
        if (StrUtil.isNotEmpty(bdcdyh)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("bdcdyh.keyword", "*" + bdcdyh + "*"));
        }

        // 增加户型检索条件
        String hx = (String) params.get("hx");
        if (StrUtil.isNotEmpty(hx)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("hx", hx));
        }

        // 增加户型结构检索条件
        String hxjg = (String) params.get("hxjg");
        if (StrUtil.isNotEmpty(hxjg)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("hxjg", hxjg));
        }

        // 增加房屋结构检索条件
        String fwjg = (String) params.get("fwjg");
        if (StrUtil.isNotEmpty(fwjg)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("fwjg", fwjg));
        }

        // 增加房屋用途检索条件
        String fwyt = (String) params.get("fwyt");
        if (StrUtil.isNotEmpty(fwyt)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("fwyt", fwyt));
        }

        // 增加房屋类型检索条件
        String fwlx = (String) params.get("fwlx");
        if (StrUtil.isNotEmpty(fwlx)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("fwlx", fwlx));
        }

        // 增加房屋性质检索条件
        String fwxz = (String) params.get("fwxz");
        if (StrUtil.isNotEmpty(fwxz)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("fwxz", fwxz));
        }

        // 增加数据来源检索条件
        String sjly = (String) params.get("sjly");
        if (StrUtil.isNotEmpty(sjly)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sjly", sjly));
        }

        return getMapPageData("homestead_out_house_base_info_sym_df_offline", boolQueryBuilder, params);
    }

    /**
     * 从es中分页查询宅基地农户基础信息
     * homestead_out_household_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> homesteadFarmerPage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增农农户代码检索条件
        String nhdm = (String) params.get("nhdm");
        if (StrUtil.isNotEmpty(nhdm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("nhdm.keyword", "*" + nhdm + "*"));
        }

        // 增农户主姓名检索条件
        String hzxm = (String) params.get("hzxm");
        if (StrUtil.isNotEmpty(hzxm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("hzxm.keyword", "*" + hzxm + "*"));
        }

        // 增加户主证件类型检索条件
        String hzzjlx = (String) params.get("hzzjlx");
        if (StrUtil.isNotEmpty(hzzjlx)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("hzzjlx", hzzjlx));
        }

        // 增农户主证件号码检索条件
        String hzzjhm = (String) params.get("hzzjhm");
        if (StrUtil.isNotEmpty(hzzjhm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("hzzjhm.keyword", "*" + hzzjhm + "*"));
        }

        // 增加是否五保户检索条件
        String sfwbh = (String) params.get("sfwbh");
        if (StrUtil.isNotEmpty(sfwbh)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sfwbh", sfwbh));
        }

        // 增加是否贫困户检索条件
        String sfpkh = (String) params.get("sfpkh");
        if (StrUtil.isNotEmpty(sfpkh)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sfpkh", sfpkh));
        }

        // 增加数据来源检索条件
        String sjly = (String) params.get("sjly");
        if (StrUtil.isNotEmpty(sjly)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sjly", sjly));
        }

        PageData<Map<String, Object>> page = getMapPageData("homestead_out_household_base_info_sym_df_offline", boolQueryBuilder, params);
        // 证件号码脱敏
        page.getList().forEach(v -> {
            String zjhm = Convert.toStr(v.get("hzzjhm"), "");
            if (zjhm.length() >= 18) {
                v.put("hzzjhm", DesensitizedUtil.idCardNum(zjhm, 6, 4));
            } else {
                v.put("hzzjhm", DesensitizedUtil.idCardNum(zjhm, 6, 3));
            }
        });

        return page;
    }

    /**
     * 从es中分页查询宅基户内成员基础信息
     * homestead_out_household_mem_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> homesteadMemberPage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加农农户代码检索条件
        String nhdm = (String) params.get("nhdm");
        if (StrUtil.isNotEmpty(nhdm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("nhdm.keyword", "*" + nhdm + "*"));
        }

        // 增加农姓名检索条件
        String xm = (String) params.get("xm");
        if (StrUtil.isNotEmpty(xm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("xm.keyword", "*" + xm + "*"));
        }

        // 增加农证件号码检索条件
        String zjhm = (String) params.get("zjhm");
        if (StrUtil.isNotEmpty(zjhm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("zjhm.keyword", "*" + zjhm + "*"));
        }

        // 增加是否本集体经济组织成员检索条件
        String sfbjtjjzzcy = (String) params.get("sfbjtjjzzcy");
        if (StrUtil.isNotEmpty(sfbjtjjzzcy)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sfbjtjjzzcy", sfbjtjjzzcy));
        }

        PageData<Map<String, Object>> page = getMapPageData("homestead_out_household_mem_base_info_sym_df_offline", boolQueryBuilder, params);
        // 证件号码和手机号脱敏
        page.getList().forEach(v -> {
            String zjhm2 = Convert.toStr(v.get("zjhm"), "");
            v.put("zjhm", DesensitizedUtil.idCardNum(zjhm2, 6, zjhm2.length() >= 18 ? 4 : 3));
            String lxdh = Convert.toStr(v.get("lxdh"), "");
            v.put("lxdh", DesensitizedUtil.mobilePhone(lxdh));
        });

        return page;
    }

    /**
     * 从es中分页查询宅基户所有权人基础信息
     * homestead_out_owner_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> homesteadOwnerPage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加所有权人代码检索条件
        String suyqrdm = (String) params.get("suyqrdm");
        if (StrUtil.isNotEmpty(suyqrdm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("suyqrdm.keyword", "*" + suyqrdm + "*"));
        }

        // 增加所有权人姓名检索条件
        String suyqrmc = (String) params.get("suyqrmc");
        if (StrUtil.isNotEmpty(suyqrmc)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("suyqrmc.keyword", "*" + suyqrmc + "*"));
        }

        // 增加代表人证件号码检索条件
        String dbrzjhm = (String) params.get("dbrzjhm");
        if (StrUtil.isNotEmpty(dbrzjhm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("dbrzjhm.keyword", "*" + dbrzjhm + "*"));
        }

        // 增加所有权性质检索条件
        String suyqxz = (String) params.get("suyqxz");
        if (StrUtil.isNotEmpty(suyqxz)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("suyqxz", suyqxz));
        }

        // 增加是否成立农村集体经济组织检索条件
        String sfclncjtjjzz = (String) params.get("sfclncjtjjzz");
        if (StrUtil.isNotEmpty(sfclncjtjjzz)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sfclncjtjjzz", sfclncjtjjzz));
        }

        PageData<Map<String, Object>> page = getMapPageData("homestead_out_owner_base_info_sym_df_offline", boolQueryBuilder, params);
        // 证件号码和手机号脱敏
        page.getList().forEach(v -> {
            String dbrzjhm2 = Convert.toStr(v.get("dbrzjhm"), "");
            v.put("dbrzjhm", DesensitizedUtil.idCardNum(dbrzjhm2, 6, dbrzjhm2.length() >= 18 ? 4 : 3));
            String dbrlxdh = Convert.toStr(v.get("dbrlxdh"), "");
            v.put("dbrlxdh", DesensitizedUtil.mobilePhone(dbrlxdh));
        });

        return page;
    }

    /**
     * 从es中分页查询宅基户使用权人基础信息
     * homestead_out_user_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> homesteadHolderPage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加使用权人代码检索条件
        String shyqrdm = (String) params.get("shyqrdm");
        if (StrUtil.isNotEmpty(shyqrdm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("shyqrdm.keyword", "*" + shyqrdm + "*"));
        }

        // 增加宅基地代码检索条件
        String zjddm = (String) params.get("zjddm");
        if (StrUtil.isNotEmpty(zjddm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("zjddm.keyword", "*" + zjddm + "*"));
        }

        // 增加农民房屋代码检索条件
        String nmfwdm = (String) params.get("nmfwdm");
        if (StrUtil.isNotEmpty(nmfwdm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("nmfwdm.keyword", "*" + nmfwdm + "*"));
        }

        // 增加证件类型检索条件
        String shyqrdbzjlx = (String) params.get("shyqrdbzjlx");
        if (StrUtil.isNotEmpty(shyqrdbzjlx)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("shyqrdbzjlx", shyqrdbzjlx));
        }

        // 增加权利人类型检索条件
        String qlrlx = (String) params.get("qlrlx");
        if (StrUtil.isNotEmpty(qlrlx)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("qlrlx", qlrlx));
        }

        PageData<Map<String, Object>> page = getMapPageData("homestead_out_user_base_info_sym_df_offline", boolQueryBuilder, params);
        // 证件号码脱敏
        page.getList().forEach(v -> {
            String shyqrdbzjhm = Convert.toStr(v.get("shyqrdbzjhm"), "");
            v.put("shyqrdbzjhm", DesensitizedUtil.idCardNum(shyqrdbzjhm, 6, shyqrdbzjhm.length() >= 18 ? 4 : 3));
            Object nmfwdm1 = v.get("nmfwdm");
            if (Objects.nonNull(nmfwdm1) && StringUtils.isNotEmpty(nmfwdm1.toString())) {
                v.put("bdcqzh",nmfwdm1.toString()+"01");
            }
        });

        return page;
    }

    /**
     * 判断是否需要添加区划查询条件
     *
     * @param boolQueryBuilder
     * @param regionId
     */
    private void addRegionQueryCondition(BoolQueryBuilder boolQueryBuilder, String regionId) {
        if (StrUtil.isNotEmpty(regionId)) {
            String regionIdField = "village_id";
            switch (regionId.length()) {
                case 2:
                    regionIdField = "province_id";
                    break;
                case 4:
                    regionIdField = "city_id";
                    break;
                case 6:
                    regionIdField = "county_id";
                    break;
                case 9:
                    regionIdField = "town_id";
                    break;
            }
            boolQueryBuilder.must(QueryBuilders.termQuery(regionIdField, regionId));
        }
    }

    /**
     * 查询结果并返回分页对象
     *
     * @param index
     * @param boolQueryBuilder
     * @param params
     * @return
     * @throws IOException
     */
    private PageData<Map<String, Object>> getMapPageData(String index, BoolQueryBuilder boolQueryBuilder, Map<String, Object> params) throws IOException {
        String id = (String) params.get("id");
        if (StrUtil.isNotEmpty(id)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", id));
        }
        List<Map<String, Object>> mapList = this.getMapList(index, boolQueryBuilder, params);
        mapList.forEach(map -> {map.put("zjdqdfs_desc", "依申请取得");
            map.put("zjdqdsj", CommonUtils.getRandomDate());
            map.put("fzdw", "县国土资源局");
            map.put("sjjyjg", "数据校验通过");
        });

        // 查询总记录数
        long totalCount = 0;
        if (CollUtil.isNotEmpty(mapList)) {
            CountRequest countRequest = new CountRequest();
            countRequest.indices(index).query(boolQueryBuilder);
            log.info(index + "查询总条数开始。。。");
            CountResponse countResponse = client.count(countRequest, RequestOptions.DEFAULT);
            totalCount = countResponse.getCount();
            log.info(index + "查询总条数：" + totalCount);
        }
        return new PageData<>(mapList, totalCount);
    }

    /**
     * 查询结果并返回List<Map<String, Object>>对象
     *
     * @param index
     * @param boolQueryBuilder
     * @param params
     * @return
     * @throws IOException
     */
//    private List<Map<String, Object>> getMapListData(String index, BoolQueryBuilder boolQueryBuilder, Map<String, Object> params) throws IOException {
//        // todo 滚动方式查询es导出 封存
//        Integer limit = 10000;
//        SearchRequest searchRequest = new SearchRequest(index);
//
//        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
//        Scroll scroll = new Scroll(TimeValue.timeValueMinutes(2L));
//        searchRequest.scroll(scroll);// 滚动窗口
//
//        searchSourceBuilder.size(limit);//表示每次查询几条数据
//        searchSourceBuilder.query(boolQueryBuilder);
//        searchRequest.source(searchSourceBuilder);
//
//        searchRequest.source(searchSourceBuilder).preference("1"); // 设置preference值，解决每次查询不同分片，相同条件返回不同数据问题
//        log.info(index + "查询数据开始。。。执行首次搜索请求");
//        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
//        String scrollId = searchResponse.getScrollId();
//        SearchHit[] searchHits = searchResponse.getHits().getHits();
//
//        List<Map<String, Object>> mapList = Stream.of(searchHits)
//                .map(SearchHit::getSourceAsMap)
//                .collect(Collectors.toList());
//
//        // 处理搜索结果
//        while (searchHits.length != 0) {
//
//            // 准备下一次滚动请求
//            SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
//            scrollRequest.scroll(scroll);
//
//            // 执行滚动请求
//            searchResponse = client.scroll(scrollRequest, RequestOptions.DEFAULT);
//            scrollId = searchResponse.getScrollId();
//            SearchHit[] searchHitTmp = searchResponse.getHits().getHits();
//
//            List<Map<String, Object>> tmpList = Stream.of(searchHitTmp)
//                    .map(SearchHit::getSourceAsMap)
//                    .collect(Collectors.toList());
//            mapList.addAll(tmpList);
//
//        }
//
//        log.info(index + "查询数据结束！！！");
////        List<Map<String, Object>> mapList = Stream.of(searchResponse.getHits().getHits())
////                .map(SearchHit::getSourceAsMap)
////                .collect(Collectors.toList());
////        List<Map<String, Object>> mapList = Stream.of(searchResponse.getHits().getHits()).map(SearchHit::getSourceAsMap).collect(Collectors.toList());
//        return mapList;
//    }

    private List<Map<String, Object>> getMapListData(String index, BoolQueryBuilder boolQueryBuilder, Map<String, Object> params) throws IOException {

        Integer limit = 10000;
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder);
        searchSourceBuilder.from(0).size(limit); // 设置返回数量
        SearchRequest searchRequest = new SearchRequest();

        searchRequest.source(searchSourceBuilder);
        searchRequest.indices(index).source(searchSourceBuilder).preference("1"); // 设置preference值，解决每次查询不同分片，相同条件返回不同数据问题
        log.info(index + "-->" + searchSourceBuilder);
        log.info(index + " 查询数据开始。。。");
        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        log.info(index + "查询数据结束！！！");
        List<Map<String, Object>> mapList = Stream.of(searchResponse.getHits().getHits()).map(SearchHit::getSourceAsMap).collect(Collectors.toList());
        mapList.forEach(map -> {map.put("zjdqdfs_desc", "依申请取得");
            map.put("zjdqdsj", CommonUtils.getRandomDate());
            map.put("fzdw", "县国土资源局");
            map.put("sjjyjg", "数据校验通过");
        });
        log.info(index + "s数据封装完成！！！");
        return mapList;
    }
    /**
     * 查询结果并返回List<Map<String, Object>>格式
     *
     * @param index
     * @param boolQueryBuilder
     * @return
     * @throws IOException
     */
    private List<Map<String, Object>> getMapList(String index, BoolQueryBuilder boolQueryBuilder, Map<String, Object> params) throws IOException {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder);
        if (StringUtils.isNotEmpty(params.get("orderField")) && StringUtils.isNotEmpty(params.get("order"))) {
            String order = params.get("order").toString();
            // 评级按照总分值排序
            if("village_total_score_level_desc".equals((String) params.get("orderField"))){
                params.put("orderField","village_total_score");
            }
            searchSourceBuilder.sort((String) params.get("orderField"), "desc".equals(order) ? SortOrder.DESC : SortOrder.ASC);
        }
        if (params.containsKey("page")) {
            int page = Convert.toInt(params.get("page"), 1);
            int size = Convert.toInt(params.get("limit"), 10);
            searchSourceBuilder.from((page - 1) * size).size(size);
        }

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices(index).source(searchSourceBuilder).preference("1"); // 设置preference值，解决每次查询不同分片，相同条件返回不同数据问题
        log.info(index + "-->" + searchSourceBuilder);

        log.info(index + "查询数据开始。。。");
        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        log.info(index + "查询数据结束！！！");
        List<Map<String, Object>> mapList = Stream.of(searchResponse.getHits().getHits()).map(SearchHit::getSourceAsMap).collect(Collectors.toList());
        return mapList;
    }


    /**
     * 查询最大日期项
     *
     * @return
     * @throws IOException
     */
    public String getMaxStatTime() throws IOException {
        String index = "personas_dm_reco_economy_score_df";
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.sort("stat_date", SortOrder.DESC);
        searchSourceBuilder.from(0).size(1);

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices(index).source(searchSourceBuilder).preference("1"); // 设置preference值，解决每次查询不同分片，相同条件返回不同数据问题
        log.info(index + "-->" + searchSourceBuilder);

        log.info(index + "查询数据开始。。。");
        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        log.info(index + "查询数据结束！！！");
        List<Map<String, Object>> mapList = Stream.of(searchResponse.getHits().getHits()).map(SearchHit::getSourceAsMap).collect(Collectors.toList());
        String statDate = "";
        if (!mapList.isEmpty()) {
            statDate = mapList.get(0).get("stat_date").toString();
        }
        log.info("最大日期是：{}", statDate);
        return statDate;
    }


    /**
     * 从es中分页查询农村集体经济发展指数
     * personas_dm_reco_economy_score_df
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> economyPage(Map<String, Object> params) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加村集体名称检索条件
        String villageName = (String) params.get("villageName");
        if (StrUtil.isNotEmpty(villageName)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("city_county_town_village_name", "*" + villageName + "*"));
        }

        // 增加日期检索条件
        String statTime = (String) params.get("statTime");
        if (StrUtil.isNotEmpty(statTime)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("stat_date", statTime));
        } else{
            boolQueryBuilder.must(QueryBuilders.termQuery("stat_date", getMaxStatTime()));
        }

        // 增加经济发展评级检索条件
        String level = (String) params.get("level");
        if (StrUtil.isNotEmpty(level)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("village_total_score_level_desc", level));
        }


        PageData<Map<String, Object>> page = getMapPageData("personas_dm_reco_economy_score_df", boolQueryBuilder, params);

        return page;
    }

    public List<HomesteadMemberExcel> homesteadMemberExport(Map<String, Object> params) throws Exception {
        List<HomesteadMemberExcel> list = new ArrayList<>();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加农农户代码检索条件
        String nhdm = (String) params.get("nhdm");
        if (StrUtil.isNotEmpty(nhdm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("nhdm.keyword", "*" + nhdm + "*"));
        }

        // 增加农姓名检索条件
        String xm = (String) params.get("xm");
        if (StrUtil.isNotEmpty(xm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("xm.keyword", "*" + xm + "*"));
        }

        // 增加农证件号码检索条件
        String zjhm = (String) params.get("zjhm");
        if (StrUtil.isNotEmpty(zjhm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("zjhm.keyword", "*" + zjhm + "*"));
        }

        // 增加是否本集体经济组织成员检索条件
        String sfbjtjjzzcy = (String) params.get("sfbjtjjzzcy");
        if (StrUtil.isNotEmpty(sfbjtjjzzcy)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sfbjtjjzzcy", sfbjtjjzzcy));
        }

        log.info("开始");
        List<Map<String, Object>> mapList = this.getMapListByScroll("homestead_out_household_mem_base_info_sym_df_offline", boolQueryBuilder, params);
        mapList.forEach(item->{
            HomesteadMemberExcel excel = new HomesteadMemberExcel();
            try {
                // 证件号码和手机号脱敏
                String zjhm2 = Convert.toStr(item.get("zjhm"), "");
                item.put("zjhm", DesensitizedUtil.idCardNum(zjhm2, 6, zjhm2.length() >= 18 ? 4 : 3));
                String lxdh = Convert.toStr(item.get("lxdh"), "");
                item.put("lxdh", DesensitizedUtil.mobilePhone(lxdh));
                item.put("sjjyjg", "数据校验通过");
                BeanUtils.populate(excel,item);
                list.add(excel);
            } catch (Exception illegalAccessException) {
                log.error("map转换异常");
            }
        });
        log.info("结束");
        return list;
    }

    public List<HomesteadHolderExcel> homesteadHolderExport(Map<String, Object> params) throws Exception {
        List<HomesteadHolderExcel> list = new ArrayList<>();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加使用权人代码检索条件
        String shyqrdm = (String) params.get("shyqrdm");
        if (StrUtil.isNotEmpty(shyqrdm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("shyqrdm.keyword", "*" + shyqrdm + "*"));
        }

        // 增加宅基地代码检索条件
        String zjddm = (String) params.get("zjddm");
        if (StrUtil.isNotEmpty(zjddm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("zjddm.keyword", "*" + zjddm + "*"));
        }

        // 增加农民房屋代码检索条件
        String nmfwdm = (String) params.get("nmfwdm");
        if (StrUtil.isNotEmpty(nmfwdm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("nmfwdm.keyword", "*" + nmfwdm + "*"));
        }

        // 增加证件类型检索条件
        String shyqrdbzjlx = (String) params.get("shyqrdbzjlx");
        if (StrUtil.isNotEmpty(shyqrdbzjlx)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("shyqrdbzjlx", shyqrdbzjlx));
        }

        // 增加权利人类型检索条件
        String qlrlx = (String) params.get("qlrlx");
        if (StrUtil.isNotEmpty(qlrlx)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("qlrlx", qlrlx));
        }

        List<Map<String, Object>> mapList = this.getMapListByScroll("homestead_out_user_base_info_sym_df_offline", boolQueryBuilder, params);
        mapList.stream().forEach(item->{
            try {
                HomesteadHolderExcel excel = HomesteadHolderExcel.class.newInstance();
                // 证件号码脱敏
                String shyqrdbzjhm = Convert.toStr(item.get("shyqrdbzjhm"), "");
                item.put("shyqrdbzjhm", DesensitizedUtil.idCardNum(shyqrdbzjhm, 6, shyqrdbzjhm.length() >= 18 ? 4 : 3));
                Object nmfwdm1 = item.get("nmfwdm");
                if (Objects.nonNull(nmfwdm1) && StringUtils.isNotEmpty(nmfwdm1.toString())) {
                    item.put("bdcqzh",nmfwdm1.toString()+"01");
                }
                item.put("sjjyjg", "数据校验通过");
                BeanUtils.populate(excel,item);
                list.add(excel);
            } catch (Exception illegalAccessException) {
                log.error("map转换异常");
            }
        });
        return list;
    }

    private List<Map<String, Object>> getMapListByScroll(String index, BoolQueryBuilder boolQueryBuilder, Map<String, Object> params) throws Exception {
        Integer limit = 10000;
        List<Map<String, Object>> listResult = new ArrayList<>();
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder);
        if (StringUtils.isNotEmpty(params.get("orderField")) && StringUtils.isNotEmpty(params.get("order"))) {
            String order = params.get("order").toString();
            // 评级按照总分值排序
            if("village_total_score_level_desc".equals((String) params.get("orderField"))){
                params.put("orderField","village_total_score");
            }
            searchSourceBuilder.sort((String) params.get("orderField"), "desc".equals(order) ? SortOrder.DESC : SortOrder.ASC);
        }
        int page = Convert.toInt(params.get("page"), 1);
        int size = Convert.toInt(params.get("limit"), 10000);
        searchSourceBuilder.from((page - 1) * size).size(size);

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices(index).source(searchSourceBuilder).preference("1"); // 设置preference值，解决每次查询不同分片，相同条件返回不同数据问题
        log.info(index + "-->" + searchSourceBuilder);

        log.info(index + "查询数据开始。。。");
        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        log.info(index + "查询数据结束！！！");
        List<Map<String, Object>> mapList = Stream.of(searchResponse.getHits().getHits()).map(SearchHit::getSourceAsMap).collect(Collectors.toList());
        return mapList;
    }

    public List<HomesteadOwnerDto> exportHomesteadOwner(Map<String, Object> params, HttpServletResponse response) {
        try {

            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

            // 增加按地区检索条件
            String regionId = (String) params.get("regionId");
            this.addRegionQueryCondition(boolQueryBuilder, regionId);

            // 增加所有权人代码检索条件
            String suyqrdm = (String) params.get("suyqrdm");
            if (StrUtil.isNotEmpty(suyqrdm)) {
                boolQueryBuilder.must(QueryBuilders.wildcardQuery("suyqrdm.keyword", "*" + suyqrdm + "*"));
            }

            // 增加所有权人姓名检索条件
            String suyqrmc = (String) params.get("suyqrmc");
            if (StrUtil.isNotEmpty(suyqrmc)) {
                boolQueryBuilder.must(QueryBuilders.wildcardQuery("suyqrmc.keyword", "*" + suyqrmc + "*"));
            }

            // 增加代表人证件号码检索条件
            String dbrzjhm = (String) params.get("dbrzjhm");
            if (StrUtil.isNotEmpty(dbrzjhm)) {
                boolQueryBuilder.must(QueryBuilders.wildcardQuery("dbrzjhm.keyword", "*" + dbrzjhm + "*"));
            }

            // 增加所有权性质检索条件
            String suyqxz = (String) params.get("suyqxz");
            if (StrUtil.isNotEmpty(suyqxz)) {
                boolQueryBuilder.must(QueryBuilders.termQuery("suyqxz", suyqxz));
            }

            // 增加是否成立农村集体经济组织检索条件
            String sfclncjtjjzz = (String) params.get("sfclncjtjjzz");
            if (StrUtil.isNotEmpty(sfclncjtjjzz)) {
                boolQueryBuilder.must(QueryBuilders.termQuery("sfclncjtjjzz", sfclncjtjjzz));
            }
            List<Map<String, Object>> listMap = getMapListData("homestead_out_owner_base_info_sym_df_offline", boolQueryBuilder, params);

            // 证件号码和手机号脱敏
            listMap.forEach(v -> {
                String dbrzjhm2 = Convert.toStr(v.get("dbrzjhm"), "");
                v.put("dbrzjhm", DesensitizedUtil.idCardNum(dbrzjhm2, 6, dbrzjhm2.length() >= 18 ? 4 : 3));
                String dbrlxdh = Convert.toStr(v.get("dbrlxdh"), "");
                v.put("dbrlxdh", DesensitizedUtil.mobilePhone(dbrlxdh));
            });

            List<HomesteadOwnerDto> list = listMap.stream()
                        .map(map -> {
                            HomesteadOwnerDto dto = modelMapper.map(map, HomesteadOwnerDto.class);
                            // 可能需要额外的处理以确保类型转换正确
                            return dto;
                        })
                        .collect(Collectors.toList());

            return list;
        } catch (Exception e) {
            throw new RenException(ErrorCode.ACT_MODEL_EXPORT_ERROR);
        }
    }


    public List<HomesteadHouseDto> exporthomesteadHouse(Map<String, Object> params, HttpServletResponse response) throws IOException {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        this.addRegionQueryCondition(boolQueryBuilder, regionId);

        // 增加宅基地代码检索条件
        String zjddm = (String) params.get("zjddm");
        if (StrUtil.isNotEmpty(zjddm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("zjddm.keyword", "*" + zjddm + "*"));
        }

        // 增农民房屋代码检索条件
        String nmfwdm = (String) params.get("nmfwdm");
        if (StrUtil.isNotEmpty(nmfwdm)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("nmfwdm.keyword", "*" + nmfwdm + "*"));
        }

        // 增农不动产单元号检索条件
        String bdcdyh = (String) params.get("bdcdyh");
        if (StrUtil.isNotEmpty(bdcdyh)) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("bdcdyh.keyword", "*" + bdcdyh + "*"));
        }

        // 增加户型检索条件
        String hx = (String) params.get("hx");
        if (StrUtil.isNotEmpty(hx)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("hx", hx));
        }

        // 增加户型结构检索条件
        String hxjg = (String) params.get("hxjg");
        if (StrUtil.isNotEmpty(hxjg)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("hxjg", hxjg));
        }

        // 增加房屋结构检索条件
        String fwjg = (String) params.get("fwjg");
        if (StrUtil.isNotEmpty(fwjg)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("fwjg", fwjg));
        }

        // 增加房屋用途检索条件
        String fwyt = (String) params.get("fwyt");
        if (StrUtil.isNotEmpty(fwyt)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("fwyt", fwyt));
        }

        // 增加房屋类型检索条件
        String fwlx = (String) params.get("fwlx");
        if (StrUtil.isNotEmpty(fwlx)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("fwlx", fwlx));
        }

        // 增加房屋性质检索条件
        String fwxz = (String) params.get("fwxz");
        if (StrUtil.isNotEmpty(fwxz)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("fwxz", fwxz));
        }

        // 增加数据来源检索条件
        String sjly = (String) params.get("sjly");
        if (StrUtil.isNotEmpty(sjly)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("sjly", sjly));
        }

        List<Map<String, Object>> listMap = getMapListData("homestead_out_house_base_info_sym_df_offline", boolQueryBuilder, params);

        List<HomesteadHouseDto> list = listMap.stream()
                .map(map -> {
                    HomesteadHouseDto dto = modelMapper.map(map, HomesteadHouseDto.class);
                    // 可能需要额外的处理以确保类型转换正确
                    return dto;
                })
                .collect(Collectors.toList());

        return list;
    }
}
