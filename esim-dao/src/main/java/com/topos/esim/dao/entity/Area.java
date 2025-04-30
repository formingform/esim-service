package com.topos.esim.dao.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 区域表
 * @TableName area
 */
@Data
public class Area extends BaseDomain {
    /**
     * id
     */
    @Schema(title = "地区id", description = "地区id", example = "1")
    private Integer id;

    /**
     * 区域名称,欧洲、亚洲、拉美、中东、北美等
     */
    @Schema(title = "地区名称", description = "地区名称", example = "Asia")
    private String name;

    /**
     * 国家名称中文
     */
    @Schema(title = "地区名称（中文）", description = "地区名称（中文）", example = "亚洲")
    private String cnName;


    @Schema(title = "地区包含的国家", description = "地区包含的国家")
    private List<Country> countryList;
}