package com.topos.esim.dao.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 国家表
 * @TableName country
 */
@Data
public class Country extends BaseDomain {
    /**
     * id
     */
    @Schema(title = "国家id", description = "国家id", example = "1")
    private Integer id;

    /**
     * 所在区域id
     */
    @Schema(title = "所在区域id", description = "所在区域id", example = "1")
    private String areaId;

    /**
     * 国家的标准缩写
     */
    @Schema(title = "国家ISO编码", description = "国家ISO编码", example = "CN")
    private String iso;

    /**
     * 国家名称
     */
    @Schema(title = "国家名称", description = "国家名称", example = "China")
    private String name;

    /**
     * 国家名称中文
     */

    @Schema(title = "国家名称（中文）", description = "国家名称（中文）", example = "中国")
    private String cnName;
}