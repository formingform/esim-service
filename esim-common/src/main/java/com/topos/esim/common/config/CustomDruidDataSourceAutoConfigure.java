package com.topos.esim.common.config;


import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceWrapper;
import com.alibaba.druid.spring.boot.autoconfigure.properties.DruidStatProperties;
import com.alibaba.druid.spring.boot.autoconfigure.stat.DruidFilterConfiguration;
import com.alibaba.druid.spring.boot.autoconfigure.stat.DruidSpringAopConfiguration;
import com.alibaba.druid.spring.boot.autoconfigure.stat.DruidStatViewServletConfiguration;
import com.alibaba.druid.spring.boot.autoconfigure.stat.DruidWebStatFilterConfiguration;
import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.SystemConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import javax.sql.DataSource;

@Configuration
@ConditionalOnProperty(
        name = {"spring.datasource.type"},
        havingValue = "com.alibaba.druid.pool.DruidDataSource",
        matchIfMissing = true
)
@ConditionalOnClass({DruidDataSource.class})
@AutoConfigureBefore({DataSourceAutoConfiguration.class})
@EnableConfigurationProperties({DruidStatProperties.class, DataSourceProperties.class})
@Import({DruidSpringAopConfiguration.class, DruidStatViewServletConfiguration.class, DruidWebStatFilterConfiguration.class, DruidFilterConfiguration.class})
@DependsOn("systemConfig")
public class CustomDruidDataSourceAutoConfigure {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomDruidDataSourceAutoConfigure.class);

    @Resource
    private DataSourceProperties properties;

    @Resource
    private SystemConfig systemConfig;

    public CustomDruidDataSourceAutoConfigure() {
    }

    @Bean
    @ConditionalOnMissingBean({DruidDataSourceWrapper.class, DruidDataSource.class, DataSource.class})
    public DruidDataSourceWrapper dataSource() throws Exception {
        LOGGER.info("Init CustomDruidDataSourceAutoConfigure");
        LOGGER.info("DataSourceProperties encrypted password: {}", properties.getPassword());
        LOGGER.info("DataSourceProperties systemConfig DesPassword: {}", systemConfig.getDesPassword());
        String  decryptedPassword = CipherUtils.decryptByDES(properties.getPassword(), systemConfig.getDesPassword());
        LOGGER.info("DataSourceProperties decrypted password: {}", decryptedPassword);

        properties.setPassword(decryptedPassword);
        LOGGER.info("DataSourceProperties password: {}", properties.getPassword());
        return new DruidDataSourceWrapper();
    }
}
