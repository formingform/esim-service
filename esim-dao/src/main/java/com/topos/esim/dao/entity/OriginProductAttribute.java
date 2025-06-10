package com.topos.esim.dao.entity;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 产品属性
 * @TableName product_attribute
 */
@Data
public class OriginProductAttribute {
    /**
     * 产品编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3
     */
    @Schema(title = "产品编号", description = "", example = "93c398f7-735d-4b37-8c54-9278292c29a3")
    private String productCode;

    /**
     * 属性编号，example: billing_period
     */
    @Schema(title = "属性编号", description = "", example = "billing_period")
    private String code;

    /**
     * 属性名称，example: 计费周期
     */
    @Schema(title = "属性名称", description = "", example = "计费周期")
    private String name;

    /**
     * 属性值，example: [1,2,3]
     */
    @Schema(title = "属性值", description = "是个JSON列表", example = "[1,2,3]")
    private String values;



    @JSONField(serialize = false)
    public List<String> getValueList(){
        return JSON.parseObject(values, new TypeReference<List<String>>(){});
    }
}