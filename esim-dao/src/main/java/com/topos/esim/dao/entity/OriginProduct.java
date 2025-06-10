package com.topos.esim.dao.entity;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.topos.esim.dao.entity.enums.ProductType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;



/**
 * 产品
 * @TableName product
 */
@Data
public class OriginProduct extends BaseDomain {
    /**
     * id
     */
    @Schema(title = "记录id", description = "记录id", example = "1")
    private Integer id;

    /**
     * 产品名称
     */
    @Schema(title = "产品名称", description = "产品名称", example = "Pelita 1000MB总量型测试套餐1")
    private String name;

    /**
     * example: 93c398f7-735d-4b37-8c54-9278292c29a3
     */
    @Schema(title = "产品代码", description = "产品代码", example = "93c398f7-735d-4b37-8c54-9278292c29a3")
    private String productCode;

    /**
     * 产品类别, OTA卡 ota-card, eSim卡 esim-card, OTA套餐 data, eSim套餐 esim, 延长卡的有效期 effective_date
     */
    @Schema(title = "产品类型", description = "产品类型", example = "ESIM")
    private ProductType productType;

    /**
     * 销售说明
     */
    @Schema(title = "销售说明", description = "销售说明", example = "")
    private String descriptionSale;

    /**
     * 产品详情
     */
    @Schema(title = "产品详情", description = "产品详情", example = "*本产品不限流量，每日高速流量1GB，之后降速为128kbps <br>*支持热点分享 <br>*本产品覆盖的国家地区及网络运营商如下：<br>中国运营商为China Mobile，网络为4G/5G，APN：plus.4g 身份验证类型：CHAPss, APN类型：ai,sms233；")
    private String websiteDescription;

    /**
     * 产品图片下载链接, 会下载一个压缩包
     */
    @Schema(title = "产品图片下载链接", description = "产品图片下载链接, 会下载一个压缩包", example = "http://cloud.simmesh.com/s/7QMpkgng2iMaN9E/download")
    private String photosLink;

    /**
     * 产品下架, 为true时表示供应商不再售卖此产品
     */
    @Schema(title = "产品下架标识", description = "为true时表示供应商不再售卖此产品", example = "true")
    private Boolean offShelve;

    /**
     * 是否需要UID, 表示套餐产品是否需要卡才能用
     */
    @Schema(title = "是否需要UID", description = "表示套餐产品是否需要卡才能用", example = "true")
    private Boolean requiredUid;

    /**
     * 卡可以充值的套餐，JSON列表
     */
    @Schema(title = "卡可以充值的套餐", description = "JSON列表", example = "['xxx', 'xxx']")
    private String accessoryDataProduct;

    public List<String> getAccessoryDataProductList(){
        return JSON.parseObject(accessoryDataProduct, new TypeReference<List<String>>(){});
    }

    /**
     * 创建时间
     */
    @Schema(title = "记录创建时间", description = "", example = "")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(title = "记录更新时间", description = "", example = "")
    private LocalDateTime updateTime;


    @Schema(title = "产品属性列表", description = "", example = "")
    private List<OriginProductAttribute> originProductAttributes;

    @Schema(title = "产品参数列表", description = "", example = "")
    private List<OriginProductParameter> originProductParameters;

    @Schema(title = "产品变体列表", description = "", example = "")
    private List<OriginVariant> originVariants;

}