package com.topos.esim.service.openapi.response;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.TypeReference;
import lombok.Data;

import java.util.List;

@Data
public class GetSaleOrderStatusResponse {
    private List<SaleOrder> saleOrders;

    public static void main(String[] args){
        String result = "{\n" +
                "\t\"status\": \"ok\",\n" +
                "\t\"message\": \"操作成功\",\n" +
                "\t\"data\": [{\n" +
                "\t\t\"customer_order_ref\": \"89000002\",\n" +
                "\t\t\"order_lines\": [{\n" +
                "\t\t\t\"customer_order_line_ref\": \"1\",\n" +
                "\t\t\t\"product_code\": \"ca0d3da1-4a9a-4a8b-b087-6265760646a3\",\n" +
                "\t\t\t\"product_name\": \"中国-自选-每日高速1GB-低速128kbps-无限总量+esim（新） (1)\",\n" +
                "\t\t\t\"is_digital\": true,\n" +
                "\t\t\t\"status\": \"delivered\",\n" +
                "\t\t\t\"description\": \"已发货\",\n" +
                "\t\t\t\"delivered_qty\": 2,\n" +
                "\t\t\t\"tracking_number\": \"\",\n" +
                "\t\t\t\"data\": \"test_data\"\n" +
                "\t\t}]\n" +
                "\t}]\n" +
                "}";

        DataResponse<List<SaleOrder>> dataResponse = JSON.parseObject(result, new TypeReference<DataResponse<List<SaleOrder>>>(){}, JSONReader.Feature.SupportSmartMatch);
        System.out.println(JSON.toJSONString(dataResponse.getData()));


        DataResponse<GetSaleOrderStatusResponse> dataResponse2 = JSON.parseObject(result, new TypeReference<DataResponse<GetSaleOrderStatusResponse>>(){}, JSONReader.Feature.SupportArrayToBean);
        System.out.println(JSON.toJSONString(dataResponse2.getData()));
    }
}