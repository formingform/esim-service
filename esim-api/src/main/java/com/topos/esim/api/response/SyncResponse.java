package com.topos.esim.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class SyncResponse {

    @Schema(description = "接口处理结果", example = "成功：ok； 失败：error")
    private String status;
    @Schema(description = "接口处理结果说明", example = "操作成功； 操作失败, 失败原因")
    private String message;

    public static SyncResponse success(){
        SyncResponse response = new SyncResponse();
        response.setStatus("ok");
        response.setMessage("操作成功");
        return response;
    }

    public static SyncResponse fail(){
        SyncResponse response = new SyncResponse();
        response.setStatus("error");
        response.setMessage("操作失败");
        return response;
    }

    public static SyncResponse fail(String message){
        SyncResponse response = new SyncResponse();
        response.setStatus("error");
        response.setMessage("操作失败, " + message);
        return response;
    }
}
