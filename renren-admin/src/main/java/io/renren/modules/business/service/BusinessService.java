package io.renren.modules.business.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import io.renren.common.page.PageData;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.rest.RestStatus;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    /**
     * 从es中分页查询农户基础信息
     * rsr_dm_farmer_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> farmerPage(Map<String, Object> params) throws Exception {

        int page = Convert.toInt(params.get("page"), 1);
        int size = Convert.toInt(params.get("limit"), 10);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        if (StrUtil.isNotEmpty(regionId)) {
            boolQueryBuilder.must(QueryBuilders.prefixQuery("village_id", regionId));
        }

        // 增加按农户姓名检索条件
        String fname = (String) params.get("fname");
        if (StrUtil.isNotEmpty(fname)) {
            boolQueryBuilder.must(QueryBuilders.matchPhraseQuery("fname", fname));
        }

        // 增加按身份证号检索条件
        String idnumber = (String) params.get("idnumber");
        if (StrUtil.isNotEmpty(idnumber)) {
            boolQueryBuilder.must(QueryBuilders.matchQuery("idnumber", idnumber));
        }

        // 增加按联系方式检索条件
        String phone = (String) params.get("phone");
        if (StrUtil.isNotEmpty(phone)) {
            boolQueryBuilder.must(QueryBuilders.matchQuery("phone", phone));
        }

        searchSourceBuilder.query(boolQueryBuilder).from((page - 1) * size).size(size);
        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices("rsr_dm_farmer_base_info_df_offline").source(searchSourceBuilder);

        return getMapPageData(searchRequest);
    }

    /**
     * 从es中分页查询资产基础信息
     * rsr_dm_asset_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> assetPage(Map<String, Object> params) throws Exception {

        int page = Convert.toInt(params.get("page"), 1);
        int size = Convert.toInt(params.get("limit"), 10);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        if (StrUtil.isNotEmpty(regionId)) {
            boolQueryBuilder.must(QueryBuilders.prefixQuery("village_id", regionId));
        }

        // 增加按农户姓名检索条件
        String assetCode = (String) params.get("assetCode");
        if (StrUtil.isNotEmpty(assetCode)) {
            boolQueryBuilder.must(QueryBuilders.matchQuery("asset_code", assetCode));
        }

        searchSourceBuilder.query(boolQueryBuilder).from((page - 1) * size).size(size);
        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices("rsr_dm_asset_base_info_df_offline").source(searchSourceBuilder);

        return getMapPageData(searchRequest);
    }

    /**
     * 从es中分页查询资源基础信息
     * rsr_dm_resource_base_info_df_offline
     *
     * @param params
     * @return
     */
    public PageData<Map<String, Object>> resourcePage(Map<String, Object> params) throws Exception {

        int page = Convert.toInt(params.get("page"), 1);
        int size = Convert.toInt(params.get("limit"), 10);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        if (StrUtil.isNotEmpty(regionId)) {
            boolQueryBuilder.must(QueryBuilders.prefixQuery("village_id", regionId));
        }

        // 增加按添加年份检索条件
        String createDate = (String) params.get("createDate");
        if (StrUtil.isNotEmpty(createDate)) {
            boolQueryBuilder.must(QueryBuilders.prefixQuery("create_date", createDate));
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

        searchSourceBuilder.query(boolQueryBuilder).from((page - 1) * size).size(size);
        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices("rsr_dm_resource_base_info_df_offline").source(searchSourceBuilder);

        return getMapPageData(searchRequest);
    }

    private PageData<Map<String, Object>> getMapPageData(SearchRequest searchRequest) throws IOException {
        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        List<Map<String, Object>> mapList = Stream.of(searchResponse.getHits().getHits()).map(SearchHit::getSourceAsMap).collect(Collectors.toList());

        // 查询总记录数
        long totalCount = 0;
        if (CollUtil.isNotEmpty(mapList)) {
            CountRequest countRequest = new CountRequest();
            countRequest.indices(searchRequest.indices()).query(searchRequest.source().query());
            CountResponse countResponse = client.count(countRequest, RequestOptions.DEFAULT);
            totalCount = countResponse.getCount();
            // 数据脱敏
            this.dataMasking(mapList);
        }
        return new PageData<>(mapList, totalCount);
    }

    /**
     * 对返回数据中手机号，身份证号等敏感信息脱敏
     *
     * @param mapList
     */
    private void dataMasking(List<Map<String, Object>> mapList) {
        mapList.forEach(v -> {
            // 手机号脱敏
            String phone = (String) v.get("phone");
            if (phone != null) {
                v.put("phone", StrUtil.replace(phone, 3, 7, '*'));
            }
            // 身份证号脱敏
            String idnumber = (String) v.get("idnumber");
            if (idnumber != null) {
                if(idnumber.length() >= 18) {
                    v.put("idnumber", StrUtil.replace(idnumber, 6, 14, '*'));
                } else {
                    v.put("idnumber", StrUtil.replace(idnumber, 6, 12, '*'));
                }
            }
        });
    }

    /**
     * 从es中查询资金基础信息
     * rsr_dm_finance_stat_report_df_offline
     *
     * @param params
     * @return
     */
    public List<Map<String, Object>> fundList(Map<String, Object> params) throws Exception {

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 增加按地区检索条件
        String regionId = (String) params.get("regionId");
        if (StrUtil.isNotEmpty(regionId)) {
            // 统计维度：1-省，3-市，7-区县，15-乡，31-村
            int dimId = 31;
            String regionIdField = "village_id";
            switch (regionId.length()) {
                case 2:
                    dimId = 1;
                    regionIdField = "province_id";
                    break;
                case 4:
                    dimId = 3;
                    regionIdField = "city_id";
                    break;
                case 6:
                    dimId = 7;
                    regionIdField = "county_id";
                    break;
                case 9:
                    dimId = 15;
                    regionIdField = "town_id";
                    break;
            }
            boolQueryBuilder.must(QueryBuilders.prefixQuery(regionIdField, regionId));
            boolQueryBuilder.must(QueryBuilders.termQuery("dim_id", dimId));
        }

        // 增加按添加年份检索条件
        String statMonths = (String) params.get("statMonths");
        if (StrUtil.isNotEmpty(statMonths)) {
            boolQueryBuilder.must(QueryBuilders.termQuery("stat_months", statMonths));
        }

        searchSourceBuilder.query(boolQueryBuilder);
        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices("rsr_dm_finance_stat_report_df_offline").source(searchSourceBuilder);

        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        List<Map<String, Object>> mapList = Stream.of(searchResponse.getHits().getHits()).map(SearchHit::getSourceAsMap).collect(Collectors.toList());
        return mapList;
    }

    public static void main(String[] args) {
        String s = "13588888888";
        System.out.println(StrUtil.fill(s, '*', 20, false));
        System.out.println(StrUtil.replace(s, 3, 7, '*'));
        System.out.println(StrUtil.replace("-", 3, 7, '*'));
    }
}
