package io.renren;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import org.apache.http.HttpHost;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class EsTest {

    @Test
    public void queryTest() throws Exception {
        RestHighLevelClient client = new RestHighLevelClient(RestClient.builder(new HttpHost(
                "103.89.185.148", 9200, "http"
        )));

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(QueryBuilders.prefixQuery("id", "130")).size(10000);

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices("homestead_homepage").source(searchSourceBuilder);

        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);

        List<Map<String, Object>> maps = Stream.of(searchResponse.getHits().getHits()).map(SearchHit::getSourceAsMap).collect(Collectors.toList());
        System.out.println(maps);
    }

    private Map<String, Object> sumValueOfMap(List<Map<String, Object>> maps) {
        if (CollUtil.isEmpty(maps)) {
            return Collections.emptyMap();
        }
        Map<String, Object> resultMap = maps.get(0);

        for (int i = 1; i < maps.size(); i++) {
            Map<String, Object> map = maps.get(i);
            Set<String> keys = map.keySet();
            for (String key : keys) {
                resultMap.put(key, Convert.toLong(resultMap.get(key), 0l) + Convert.toLong(map.get(key), 0l));
            }
        }
        return resultMap;
    }
}
