package com.topos.esim.service;


import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.Supplier;
import com.topos.esim.dao.mapper.SupplierMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class SupplierService {
    @Resource
    private SupplierMapper supplierMapper;



    public Supplier findSupplierByCallbackAccessId(String callbackAccessId) {
        return supplierMapper.findSupplierByCallbackAccessId(callbackAccessId);
    }

    public Supplier checkBySupplierId(int supplierId) {
        Supplier supplier = supplierMapper.selectByPrimaryKey(supplierId);
        if(supplier == null) {
            log.error("supplier ID:{} not found", supplierId);
            throw new BizException("cannot find supplier");
        }
        return supplier;
    }
}
