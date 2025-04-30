package com.topos.esim.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.builders.RequestParameterBuilder;
import springfox.documentation.oas.annotations.EnableOpenApi;
import springfox.documentation.schema.Example;
import springfox.documentation.schema.ScalarType;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.ParameterType;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

import java.util.Arrays;

@Configuration
@EnableOpenApi
public class Swagger3Config {

    @Value("${swagger3.enable:false}")
    private boolean swagger3enabled;

    @Bean
    public Docket createRestApi(Environment environment) {

        // 设置要显示swagger的环境
        //Profiles of = Profiles.of("dev", "test");
        // 判断当前是否处于该环境,通过 enable() 接收此参数判断是否要显示
        //boolean isShow = environment.acceptsProfiles(of);


        Example example = new Example("", "", "", "", "", "");


        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())
                .groupName("esim API") // 配置分组
                //是否开启 (true 开启  false隐藏。生产环境建议隐藏)
                .enable(swagger3enabled)
                //通过.select()方法，去配置扫描接口
                .select()
                //扫描的路径包,设置basePackage会将包下的所有被@Api标记类的所有方法作为api
                .apis(RequestHandlerSelectors.basePackage("com.topos.esim.api.controller"))
                //指定路径处理,PathSelectors.any()代表所有的路径
                .paths(PathSelectors.any())
                .build()
                //下面添加在每个请求的header中需要的参数，注意，在controller了中，相应的方法参数需要增加：@ApiIgnore。
                .globalRequestParameters(Arrays.asList(
                        new RequestParameterBuilder()
                                .name("api-key")
                                .description("每个接入方的api-key")
                                .required(true)
                                .in(ParameterType.HEADER)
                                .query(q -> q.model(m -> m.scalarModel(ScalarType.STRING)))
                                .example(example)
                                .build(),

                        new RequestParameterBuilder()
                                .name("nonce")
                                .description("每个接入方的每次请求的nonce需要唯一，可以是时间戳，订单号，UUID等")
                                .required(true)
                                .in(ParameterType.HEADER)
                                .query(q -> q.model(m -> m.scalarModel(ScalarType.STRING)))
                                .example(example)
                                .build(),

                        new RequestParameterBuilder()
                                .name("timestamp")
                                .description("每个请求的时间戳(毫秒），esim将会和服务端系统时间做比较，相差太大（大于5分钟）将认为是非法请求")
                                .required(true)
                                .in(ParameterType.HEADER)
                                .query(q -> q.model(m -> m.scalarModel(ScalarType.STRING)))
                                .example(example)
                                .build(),

                        new RequestParameterBuilder()
                                .name("signature")
                                .description("请求数据的HmacSHA256签名。请求数据的组合规则如下：<br/>api-key + timestamp + nonce + request_param1 + request_param2...<br/>具体需要参考每个接口的说明")
                                .required(true)
                                .in(ParameterType.HEADER)
                                .query(q -> q.model(m -> m.scalarModel(ScalarType.STRING)))
                                .example(example)
                                .build()
                ));
    }

    /**
     * 添加摘要信息
     *
     * @return 返回ApiInfo对象
     */
    private ApiInfo apiInfo() {
        // 用ApiInfoBuilder进行定制
        return new ApiInfoBuilder()
                // 设置标题
                .title("esim API接口文档")
                // 版本
                .version("版本号: 1.0.0")
                .build();
    }

}
