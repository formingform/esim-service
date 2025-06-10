package com.topos.esim.service.eventbus.event;

import com.topos.esim.dao.entity.Orders;
import lombok.Data;

@Data
public class SubmitSuccessOrders extends Orders {
    /*private EsimOrder esimOrder;
    public SubmitSuccessEsimOrderEvent(EsimOrder esimOrder) {
        this.esimOrder = esimOrder;
    }*/
}
