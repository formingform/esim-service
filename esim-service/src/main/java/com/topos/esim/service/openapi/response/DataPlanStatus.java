package com.topos.esim.service.openapi.response;

import lombok.Data;

@Data
public class DataPlanStatus {
    /**
     *  "card_uid": "12340000201",
     *         "plan_id": "22340000201",
     *         "plan_name": "东南亚五国-4G-10GB, used-up & stop (3)",
     *         "buy_date": "2024-08-01 12:00:00",
     *         "active_time": "2024-08-01 12:00:00",
     *         "expiry_time": "2024-08-31 12:00:00",
     *         "plan_state": "actived",
     *         "data_size": "1024",
     *         "used_size": "0.00",
     *         "leftover_size": "0.00",
     *         "customer_order_ref": "1000901704872001500",
     *         "customer_order_line_ref": "1000901704872001500-1"
     */

    private String plan_id;
    private String plan_type;
    private String buy_date;
    private String active_time;
    private String expiry_time;
    private String data_size;
    private String used_size;
    private String leftover_size;
    private String plan_state;

}
