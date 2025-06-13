package com.topos.esim.api.request;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

@Data
public class FindProductRequest {
    @Schema(title = "产品编码", description = "产品编码", example = "a1053291-caa4-4229-9a68-ec88abfa6237")
    @NotBlank(message = "product cannot be empty")
    private String productCode;
}
