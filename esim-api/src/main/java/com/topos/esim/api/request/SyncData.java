package com.topos.esim.api.request;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.Optional;

@Data
public class SyncData {
    @NotNull(message = "action cannot be empty")
    @Schema(description = "'accept_product_info_from_internal': # 接收产品信息 /  'accept_product_price_from_internal': # 接收产品价格 / 'accept_order_status_from_internal': # 接收订单处理状态", example = "accept_product_price_from_internal")
    private Action action;

    @NotNull(message = "data cannot be empty")
    @Schema(description = "相应的推送数据", example = "[{\"product_code\":\"93c398f7-735d-4b37-8c54-9278292c29a3\",\"price\":9.9,\"currency\":\"CNY\"}]")
    private String data;

    @JSONField(serialize = false)
    public String getPlainText() {
        return action + data;
    }

    @JsonDeserialize(using = ActionDeserializer.class)
    public enum Action {
        PRODUCT_INFO("accept_product_info_from_internal"),
        PRODUCT_PRICE("accept_product_price_from_internal"),
        ORDER_STATUS("accept_order_status_from_internal"),
        VARIANT_OFFSHELVE("accept_product_offshelve_from_internal");;

        public final String value;
        Action(String value) {
            this.value = value;
        }

        public String toString(){
            return value;
        }

        public String value() {
            return this.value;
        }

        public static Optional<Action> get(String url) {
            return Arrays.stream(Action.values())
                    .filter(env -> env.value.equals(url))
                    .findFirst();
        }
    }


   /* public static void main(String[] args) {
        SyncData syncData = new SyncData();
        syncData.action = Action.ORDER_STATUS;
        syncData.setData("test data");
        System.out.println(JSON.toJSONString(syncData));
    }*/
}



