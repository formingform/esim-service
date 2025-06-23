package com.topos.esim.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class ListProductRequest extends PagingRequest{

    @Schema(description = "支持的国家代码，如果为空，则查询支持的所有国家的产品", example = "EIP3009")
    private String countryCode;
}
