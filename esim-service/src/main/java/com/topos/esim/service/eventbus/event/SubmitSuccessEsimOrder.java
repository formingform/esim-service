package com.topos.esim.service.eventbus.event;

import com.topos.esim.dao.entity.EsimOrder;
import lombok.Data;

@Data
public class SubmitSuccessEsimOrder extends EsimOrder{
    /*private EsimOrder esimOrder;
    public SubmitSuccessEsimOrderEvent(EsimOrder esimOrder) {
        this.esimOrder = esimOrder;
    }*/
}
