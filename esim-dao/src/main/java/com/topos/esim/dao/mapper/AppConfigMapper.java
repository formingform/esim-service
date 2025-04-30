package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.AppConfig;
import org.apache.ibatis.annotations.Param;

/**
* @author joey
* @description 针对表【app_config(应用配置)】的数据库操作Mapper
* @createDate 2025-03-03 18:12:51
* @Entity com.topos.esim.dao.entity.AppConfig
*/
public interface AppConfigMapper {

    int insert(AppConfig record);
    AppConfig selectByApiKey(@Param("apiKey") String apiKey);

}
