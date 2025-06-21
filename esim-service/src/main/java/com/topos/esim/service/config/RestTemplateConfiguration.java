package com.topos.esim.service.config;


import com.alibaba.fastjson2.filter.PropertyFilter;
import com.alibaba.fastjson2.support.config.FastJsonConfig;
import com.alibaba.fastjson2.support.spring.http.converter.FastJsonHttpMessageConverter;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.GsonHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Configuration
public class RestTemplateConfiguration {

    public static final PropertyFilter filter = (source, key, value) -> {
        if (value == null) {
            return false;
        }
        if(value instanceof  String && ((String) value).isEmpty()){
            return false;
        }
        if(value instanceof List && ((List) value).size() == 0){
            return  false;
        }
        if(value instanceof Map && ((Map) value).isEmpty()){
            return  false;
        }
        return true;
    };



    @Value("${topup.openrecharge.connect-timeout:5}")
    private Integer connectTimeout;

    @Value("${topup.openrecharge.read-timeout:10}")
    private Integer readTimeout;

    /*@Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        SimpleClientHttpRequestFactory simpleClientHttpRequestFactory = new SimpleClientHttpRequestFactory();
        simpleClientHttpRequestFactory.setConnectTimeout(connectTimeout * 1000);
        simpleClientHttpRequestFactory.setReadTimeout(readTimeout * 1000);
        return restTemplate;
    }*/

    /**
     * 在com.topos.esim.service.openapi.OpenApiService#createPurchaseOrder(com.topos.esim.service.openapi.request.CreateEsimOrderRequest)方法种，
     * 需要使用ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);来请求第三方API，
     * 在发送的请求前，要对发送的数据做摘要，第三方会用收到的数据，验证这个摘要。
     * 在这个过程中，有两个要求
     * 1. null值，不参与摘要
     * 2. 参与摘要的字段顺序，要和第三方接口中的要求一致。
     *
     * 在做摘要时，我们用了fastjson2，用了filter来过滤null值，并且，为了和接口中的字段顺序保持一致，对请求对象中的字段，使用了@JSONField(ordinal = 1)注解
     * 而在用restTemplate.postForEntity()请求第三方时，为了不把null值发送给第三方，有两种选择：
     * 1. 编程配置restTemplate，参考com.topos.esim.service.config.RestTemplateConfiguration，使用fastjson2（并且用做摘要时同样的filter）来序列化发送给第三方的请求对象，
     * 2. 还是使用spring缺省的Jackson序列化发送给第三方的请求对象，请求对象上需要加上如下声明：
     * @JsonInclude(JsonInclude.Include.NON_NULL)
     * @JsonPropertyOrder({"customer_order_ref", "payment_method", "order_lines"})
     *
     *
     * 总之，如果同时使用fastjson2 / jackson, 为了保证做摘要时的数据， 和发送给第三方的数据，无论时值和顺序一致，需要做到：
     * fastjson2 需使用
     *  @JSONField(ordinal = 1)注解，来保证字段顺序
     *  filter来过滤null值
     * jackson 需使用
     * @JsonPropertyOrder({"name", "aeg"})注解，来保证字段顺序
     * @JsonInclude(JsonInclude.Include.NON_NULL)注解，来过滤null值
     * 用fastjson来序列化/反序列化 json 消息。
     *
     * @return
     */
    /*@Bean
    public RestTemplate restTemplate() {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout * 1000);
        factory.setReadTimeout(readTimeout * 1000);

        RestTemplate restTemplate = new RestTemplate(factory);

        List<HttpMessageConverter<?>> messageConverters= restTemplate.getMessageConverters();
        Iterator<HttpMessageConverter<?>> iterator=messageConverters.iterator();
        while(iterator.hasNext()){
            HttpMessageConverter<?> converter=iterator.next();
            //原有的String是ISO-8859-1编码 去掉
            if(converter instanceof StringHttpMessageConverter){
                iterator.remove();
            }
            //由于系统中默认有jackson 在转换json时自动会启用  但是我们不想使用它 可以直接移除
            if(converter instanceof GsonHttpMessageConverter || converter instanceof MappingJackson2HttpMessageConverter){
                iterator.remove();
            }
        }

        messageConverters.add(new StringHttpMessageConverter(StandardCharsets.UTF_8));
        FastJsonHttpMessageConverter fastJsonHttpMessageConverter = new FastJsonHttpMessageConverter();
        FastJsonConfig fastJsonConfig = new FastJsonConfig();
        fastJsonConfig.setWriterFilters(filter);
        fastJsonHttpMessageConverter.setFastJsonConfig(fastJsonConfig);
        messageConverters.add(fastJsonHttpMessageConverter);

        return restTemplate;
    }*/


    /*@Bean
    public RestTemplate restTemplate() {
        // 创建 CloseableHttpClient
        CloseableHttpClient httpClient = HttpClients.custom()
                    //.setConnectionTimeToLive(50, TimeUnit.SECONDS) // 设置连接连接池中连接存活时间，默认不失效
                .build();

        // 创建 HttpComponentsClientHttpRequestFactory
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);

        // 设置连接超时和读取超时
        factory.setConnectTimeout(connectTimeout * 1000); // 指客户端和服务器建立连接的timeout
        factory.setReadTimeout(readTimeout * 1000);   // 指客户端从服务器读取数据的timeout

        // 返回配置好的 RestTemplate 实例
        return new RestTemplate(factory);
    }*/

    @Bean
    public RestTemplate restTemplate() {
        // 1. 配置HTTP连接池连接池
        PoolingHttpClientConnectionManager pool = new PoolingHttpClientConnectionManager();
        pool.setMaxTotal(20);              // 最大连接数
        pool.setDefaultMaxPerRoute(10);     // 每个路由的最大连接数

        // 2. 每个请求时的超时配置
        RequestConfig config = RequestConfig.custom()
                .setConnectTimeout(connectTimeout * 1000)       // 指客户端和服务器建立连接的timeout
                .setSocketTimeout(readTimeout * 1000)           // 指客户端从服务器读取数据的timeout
                .setConnectionRequestTimeout(2000)              // 指从连接池获取连接的timeout
                .build();

        // 3. 创建HttpClient
        CloseableHttpClient httpClient = HttpClients.custom()
                .setConnectionTimeToLive(50, TimeUnit.SECONDS) // 设置连接连接池中连接存活时间，默认不失效
                .setConnectionManager(pool)
                .setDefaultRequestConfig(config)
                .build();

        // 4. 绑定到RestTemplate
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory(httpClient));

        //可以去掉这些配置，测试下
        List<HttpMessageConverter<?>> messageConverters= restTemplate.getMessageConverters();
        Iterator<HttpMessageConverter<?>> iterator=messageConverters.iterator();
        while(iterator.hasNext()){
            HttpMessageConverter<?> converter=iterator.next();
            //原有的String是ISO-8859-1编码 去掉
            if(converter instanceof StringHttpMessageConverter){
                iterator.remove();
            }
            //由于系统中默认有jackson 在转换json时自动会启用  但是我们不想使用它 可以直接移除
            if(converter instanceof GsonHttpMessageConverter || converter instanceof MappingJackson2HttpMessageConverter){
                iterator.remove();
            }
        }
        //不用fastJson，用gson,单元测试跑不了
        messageConverters.add(new StringHttpMessageConverter(StandardCharsets.UTF_8));
        FastJsonHttpMessageConverter fastJsonHttpMessageConverter = new FastJsonHttpMessageConverter();
        FastJsonConfig fastJsonConfig = new FastJsonConfig();
        fastJsonConfig.setWriterFilters(filter);
        fastJsonHttpMessageConverter.setFastJsonConfig(fastJsonConfig);
        messageConverters.add(fastJsonHttpMessageConverter);

        return restTemplate;

    }



}
