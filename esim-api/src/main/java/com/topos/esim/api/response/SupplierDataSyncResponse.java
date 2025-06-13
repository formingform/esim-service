package com.topos.esim.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class SupplierDataSyncResponse {

    @Schema(description = "接口处理结果", example = "成功：ok； 失败：error")
    private String status;
    @Schema(description = "接口处理结果说明", example = "操作成功； 操作失败, 失败原因")
    private String message;

    public static SupplierDataSyncResponse success(){
        SupplierDataSyncResponse response = new SupplierDataSyncResponse();
        response.setStatus("ok");
        response.setMessage("操作成功");
        return response;
    }

    public static SupplierDataSyncResponse fail(){
        SupplierDataSyncResponse response = new SupplierDataSyncResponse();
        response.setStatus("error");
        response.setMessage("操作失败");
        return response;
    }

    public static SupplierDataSyncResponse fail(String message){
        SupplierDataSyncResponse response = new SupplierDataSyncResponse();
        response.setStatus("error");
        response.setMessage("操作失败, " + message);
        return response;
    }
}
