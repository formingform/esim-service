package com.topos.esim.service.openapi.request;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

@Data
public class ShippingAddress{
    @JSONField(ordinal = 1)
    private String name;

    @JSONField(ordinal = 2)
    private String country;

    @JSONField(ordinal = 3)
    private String city;

    @JSONField(ordinal = 4)
    private String zip;

    @JSONField(ordinal = 5)
    private String address;

    @JSONField(ordinal = 6)
    private String address2;

    @JSONField(ordinal = 7)
    private String phone;

    @JSONField(ordinal = 8)
    private String mobile;

}