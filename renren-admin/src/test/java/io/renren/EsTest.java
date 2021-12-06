package io.renren;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Test;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class EsTest {

    @Test
    public void queryTest() throws Exception {
        RestClientBuilder clientBuilder = RestClient.builder(new HttpHost(
                "103.89.185.76", 9200, "http"
        ));
        final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials("rsr_read", "T2ODki4zQ58"));
        clientBuilder.setHttpClientConfigCallback(httpClientBuilder -> {
            httpClientBuilder.disableAuthCaching();
            return httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
        });
        RestHighLevelClient client = new RestHighLevelClient(clientBuilder);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        //searchSourceBuilder.query(QueryBuilders.prefixQuery("id", "130")).size(10000);

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices("rsr_dm_farmer_base_info_df_offline").source(searchSourceBuilder);

        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        System.out.println("------------------------" + searchResponse.getScrollId());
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
