package io.renren.modules.business.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import io.renren.common.page.PageData;
import io.renren.modules.business.dto.FarmerDTO;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 各业务数据服务类
 */
@Service
public class BusinessService {

    @Autowired
    private RestHighLevelClient client;

    /**
     * 从es中分页查询农户信息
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
            boolQueryBuilder.must(QueryBuilders.matchQuery("fname", fname));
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

        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        List<Map<String, Object>> mapList = Stream.of(searchResponse.getHits().getHits()).map(SearchHit::getSourceAsMap).collect(Collectors.toList());
        return new PageData<>(mapList, searchResponse.getHits().getTotalHits().value);
    }

    public static void main(String[] args) {
        Map<String, Object> map = new HashMap<>();
        map.put("sex_desc", "男");

        FarmerDTO farmerDTO = BeanUtil.mapToBean(map, FarmerDTO.class, true);
        System.out.println(farmerDTO.getSexDesc());
    }
}
