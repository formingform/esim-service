package com.topos.esim.service.openapi.response;

import lombok.Data;

import java.util.List;

@Data
public class SaleOrderEsimQrcode {
    private String customer_order_ref;
    private String qrcode_url;
    private List<Qrcode> qrcode;
}
