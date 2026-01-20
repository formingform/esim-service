package com.topos.esim.service;


import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.Supplier;
import com.topos.esim.dao.mapper.SupplierMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.List;

@Service
@Slf4j
public class SupplierService {
    @Resource
    private SupplierMapper supplierMapper;



    public Supplier findSupplierByCallbackAccessId(String callbackAccessId) {
        return supplierMapper.findSupplierByCallbackAccessId(callbackAccessId);
    }

    public Supplier checkBySupplierName(String supplierName) {
        Supplier supplier = supplierMapper.findBySupplierName(supplierName);
        if(supplier == null) {
            log.error("supplier name:{} not found", supplierName);
            throw new BizException("cannot find supplier");
        }
        return supplier;
    }

    public Supplier checkCurrentSupplier() {
        List<Supplier> supplierList = supplierMapper.findCurrentSupplier();
        if(supplierList == null || supplierList.isEmpty()) {
            throw new BizException("cannot find enabled supplier");
        }
        if(supplierList.size() != 1) {
            throw new BizException("find multi enabled supplier");
        }
        log.debug("current supplier name:{},  url: {}", supplierList.get(0).getSupplierName(), supplierList.get(0).getAccessUrl());
        return supplierList.get(0);
    }


    public void initSupplier(String supplierName, String accessUrl, String accessId, String encryptedAccessKey, String callbackAccessId, String encryptedCallbackAccessKey, String productType) {
        Supplier supplier = supplierMapper.findBySupplierName(supplierName);
        if(supplier != null) {
            throw new BizException("supplier name exists");
        }

        List<Supplier> supplierList = supplierMapper.findCurrentSupplier();
        if(supplierList != null && !supplierList.isEmpty()) {
            throw new BizException("enabled supplier exists");
        }

        supplier = new Supplier();
        supplier.setSupplierName(supplierName);
        supplier.setAccessUrl(accessUrl);
        supplier.setAccessId(accessId);
        supplier.setAccessKey(encryptedAccessKey);
        supplier.setCallbackAccessId(callbackAccessId);
        supplier.setCallbackAccessKey(encryptedCallbackAccessKey);
        supplier.setProductType(productType);
        supplier.setEnable(true);

        supplierMapper.insert(supplier);
    }
}
