package io.renren.common.config;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.action.ActionListener;
import org.elasticsearch.action.bulk.*;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.unit.ByteSizeUnit;
import org.elasticsearch.common.unit.ByteSizeValue;
import org.elasticsearch.common.unit.TimeValue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

@Slf4j
@Configuration
public class ElasticsearchConfig {

    @Value("${es.config.nodes}")
    private String nodes;
    @Value("${es.config.username}")
    private String username;
    @Value("${es.config.password}")
    private String password;

    @Bean
    public RestHighLevelClient restHighLevelClient() {
        String[] nodeArr = nodes.split(",");
        List<HttpHost> httpHostList = new ArrayList<>();

        for (String nodeStr : nodeArr) {
            if (StrUtil.isNotBlank(nodeStr)) {
                String[] node = nodeStr.trim().split(":");
                httpHostList.add(new HttpHost(node[0].trim(), Integer.valueOf(node[1].trim()), "http"));
            }
        }

        RestClientBuilder clientBuilder = RestClient.builder(ArrayUtil.toArray(httpHostList, HttpHost.class));

        //如果有用户名和密码
        if (StrUtil.isNotBlank(username)) {
            final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(username, password));
            clientBuilder.setHttpClientConfigCallback(httpClientBuilder -> {
                httpClientBuilder.disableAuthCaching();
                return httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
            });
        }

        RestHighLevelClient client = new RestHighLevelClient(clientBuilder);
        return client;
    }


    /**
     * 可以封装为一个bean，非常方便其余地方来进行 写入 操作
     * <p>
     * == 关闭 ==
     * 将所有请求添加到BulkProcessor之后，需要使用两种可用的关闭方法之一关闭它的实例。
     * awaitClose()方法可以用来等待，直到所有的请求都被处理完毕或者指定的等待时间过去：
     * boolean terminated = bulkProcessor.awaitClose(30L, TimeUnit.SECONDS);
     * 如果所有bulk请求都已完成，则该方法返回true，如果在所有bulk请求完成之前的等待时间已经过去，则返回false。
     * close()方法可用于立即关闭BulkProcessor：
     * 这两种方法都在关闭处理器之前刷新添加到处理器的请求，并且禁止向处理器添加任何新请求。
     */
    @Bean(name = "bulkProcessor")
    public BulkProcessor bulkProcessor(RestHighLevelClient restHighLevelClient) {
        BiConsumer<BulkRequest, ActionListener<BulkResponse>> bulkConsumer =
                (request, bulkListener) -> restHighLevelClient.bulkAsync(request, RequestOptions.DEFAULT, bulkListener);

        return BulkProcessor.builder(bulkConsumer, new BulkProcessor.Listener() {
            // beforeBulk在执行BulkRequest的每次执行之前调用，这个方法允许知道将要在BulkRequest中执行的操作的数量。
            @Override
            public void beforeBulk(long executionId, BulkRequest request) {
                log.info("序号：{} ，开始执行 {} 条数据批量操作。", executionId, request.numberOfActions());
            }

            // afterBulk在每次执行BulkRequest之后调用，这个方法允许知道BulkResponse是否包含错误。
            @Override
            public void afterBulk(long executionId, BulkRequest request, BulkResponse response) {
                // 在每次执行BulkRequest后调用，通过此方法可以获取BulkResponse是否包含错误
                if (response.hasFailures()) {
                    log.error("Bulk {} executed with failures", executionId);
                    for (BulkItemResponse item : response.getItems()) {
                        if (item.isFailed()) {
                            log.error("error id={}, msg={}", item.getId(), item.getFailureMessage());
                        }
                    }
                } else {
                    log.info("序号：{} ，执行 {} 条数据批量操作成功，共耗费{}毫秒。", executionId, request.numberOfActions(), response.getTook().getMillis());
                }
            }

            // 如果BulkRequest失败，则调用带failure参数的afterBulk方法，该方法允许知道失败。
            @Override
            public void afterBulk(long executionId, BulkRequest request, Throwable failure) {
                log.error("序号：{} 批量操作失败，总记录数：{} ，报错信息为：{}", executionId, request.numberOfActions(), failure.getMessage());
            }
        }).setBulkActions(1000) // 根据当前添加的操作数量设置刷新新bulk请求的时间（默认为1000，使用-1禁用它）  // 每添加1000个request，执行一次bulk操作
                .setBulkSize(new ByteSizeValue(1, ByteSizeUnit.MB)) // 根据当前添加的操作大小设置刷新新bulk请求的时间（默认为5Mb，使用-1禁用）
                .setFlushInterval(TimeValue.timeValueSeconds(5)) // 设置刷新间隔，如果间隔通过，则刷新任何挂起的BulkRequest（默认为未设置）
                .setConcurrentRequests(1) //设置允许执行的并发请求数量（默认为1，使用0只允许执行单个请求）
                .setBackoffPolicy(BackoffPolicy.exponentialBackoff(TimeValue.timeValueMillis(100), 3)) // 设置一个常量后退策略，该策略最初等待1秒并重试最多3次，有关更多选项，请参见BackoffPolicy.noBackoff()、BackoffPolicy.constantBackoff()和BackoffPolicy.exponentialBackoff()。
                .build();
    }

}
