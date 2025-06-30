package com.topos.esim.api.controller;


import com.topos.esim.api.request.*;
import com.topos.esim.api.response.BaseResp;
import com.topos.esim.api.response.PagingData;
import com.topos.esim.common.exception.OderPlanNotFound;
import com.topos.esim.common.exception.OrderNotFound;
import com.topos.esim.service.NotifyService;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.pojo.OrderStatusPojo;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.OrderQrcodeMapper;
import com.topos.esim.service.MerchantService;
import com.topos.esim.service.pojo.*;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/esim")
@Slf4j
public class EsimController {


    @Resource
    private OrderQrcodeMapper orderQrcodeMapper;

    @Resource
    private MerchantService merchantService;


    @Resource
    private OrderService orderService;
    @Autowired
    private NotifyService notifyService;

    /**
     *
     * @param headers 需要加上 @ApiIgnore 声明，这样就不会在DOC文档中展示headers这个参数了。然后在com.topos.esim.api.config.Swagger3Config中，配置每个请求的header需要的参数
     * @return
     */
    @Operation(summary = "查询支持的国家信息列表", description = "只需列出目前上架商品支持的国家")
    @PostMapping("/listCountry")
    @ApiUser(target = "merchant")
    public BaseResp<PagingData<CountryPojo>> listCountry(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody PagingRequest request) {
        log.debug("start listCountry");

        String merchantId = headers.get("merchant-id");

        BaseResp<PagingData<CountryPojo>> resp = new BaseResp<>();

        List<Country> countryList = merchantService.listCountryByMerchantId(merchantId);
        List<CountryPojo> countryPojoList  = CountryPojo.convert(countryList);

        int total = merchantService.listCountryByMerchantIdCount(merchantId);
        resp.setData(new PagingData<CountryPojo>(countryPojoList, total, request));
        return resp;
    }


    /**
     *
     * @param headers 需要加上 @ApiIgnore 声明，这样就不会在DOC文档中展示headers这个参数了。然后在com.topos.esim.api.config.Swagger3Config中，配置每个请求的header需要的参数
     * @param request
     * @return
     */
    @Operation(summary = "查询单个商品信息", description = "只会返回上架的商品")
    @PostMapping("/findProduct")
    @ApiUser(target = "merchant")
    public BaseResp<ProductPojo> findProduct(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody FindProductRequest request) {
        log.debug("start findProduct");
        String merchantId = headers.get("merchant-id");
        BaseResp<ProductPojo> resp = new BaseResp<>();
        MerchantProduct merchantProduct = merchantService.checkMerchantProductDetailByMerchantIdAndProductCode(merchantId, request.getProductCode());

        resp.setData(ProductPojo.convert(merchantProduct));
        return resp;
    }


    @Operation(summary = "查询上架商品的概要数据", description = "统计商户支持的国家的上架商品数量")
    @PostMapping("/listProductSummary")
    @ApiUser(target = "merchant")
    public BaseResp<List<ProductSummaryPojo>> listProduct(@ApiIgnore @RequestHeader Map<String, String> headers, @RequestBody Object temp) {
        log.debug("start listProductSummary");
        String merchantId = headers.get("merchant-id");

        List<Map<String, Object>> merchantProductMapList = merchantService.listMerchantProductSummaryByMerchantId(merchantId);


        List<ProductSummaryPojo> productSummaryPojoList  = ProductSummaryPojo.convert(merchantProductMapList);

        BaseResp<List<ProductSummaryPojo>> resp = new BaseResp<>();
        resp.setData(productSummaryPojoList);

        return resp;
    }


    @Operation(summary = "查询上架商品列表", description = "只会返回上架的商品")
    @PostMapping("/listProduct")
    @ApiUser(target = "merchant")
    public BaseResp<PagingData<ProductPojo>> listProduct(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody ListProductRequest request) {
        log.debug("start listProduct");
        String merchantId = headers.get("merchant-id");
        BaseResp<PagingData<ProductPojo>> resp = new BaseResp<>();
        //List<MerchantProduct> merchantProductList = merchantService.listMerchantProductDetailByMerchantId(merchantId, request.getCountryCode(), request.getStartRowNo(), request.getPageSize());
        List<RichMerchantProduct> richMerchantProductList = merchantService.listRichMerchantProductDetailByMerchantIdBest(merchantId, request.getCountryCode(), request.getStartRowNo(), request.getPageSize());

        int total = merchantService.listMerchantProductDetailByMerchantIdCount(merchantId, request.getCountryCode());

        List<ProductPojo> productPojoList  = ProductPojo.convert(richMerchantProductList);
        resp.setData(new PagingData<ProductPojo>(productPojoList, total, request));

        return resp;
    }



    /**
     *
     * @param headers 需要加上 @ApiIgnore 声明，这样就不会在DOC文档中展示headers这个参数了。然后在com.topos.esim.api.config.Swagger3Config中，配置每个请求的header需要的参数
     * @param request
     * @return
     */
    @Operation(summary = "充值下单", description = "充值下单")
    @PostMapping("/order/create")
    @ApiUser(target = "merchant")
    public BaseResp<CreateOrderResultPojo> create(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody CreateOrderRequest request) {

        log.debug("start orderCreate");

        String merchantId = headers.get("merchant-id");

        Orders order = merchantService.createOrder(merchantId, request.getMerchantOrderRef(), request.getProductCode(), request.getPayType(), request.getPayCurrency(), request.getReceiveAuthorization(), request.getCallBackUrl());

        CreateOrderResultPojo response = new CreateOrderResultPojo();
        response.setMerchantOrderRef(request.getMerchantOrderRef());
        response.setRetailPrice(order.getRetailPrice());
        response.setRetailCurrency(request.getPayCurrency());
        BaseResp<CreateOrderResultPojo> resp = new BaseResp<>();
        resp.setData(response);
        return resp;
    }


    /**
     * 客户端查询过，即认为通知过
     * @param headers 需要加上 @ApiIgnore 声明，这样就不会在DOC文档中展示headers这个参数了。。然后在com.topos.esim.api.config.Swagger3Config中，配置每个请求的header需要的参数
     * @param request
     * @return
     */
    @Operation(summary = "查询订单状态", description = "查询订单状态.")
    @PostMapping("/order/getStatus")
    @ApiUser(target = "merchant")
    public BaseResp<List<OrderStatusPojo>> getStatus(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody GetOrderStatusRequest request) {
        log.debug("start getOrderStatus:");

        String merchantId = headers.get("merchant-id");
        //Orders order = merchantService.findOrderByMerchantIdAndMerchantOrderRef(merchantId, request.getMerchantOrderRef());

        /*if(order==null){
            log.error("order not found, merchantId:{}, merchantOrderRef:{}", merchantId, request.getMerchantOrderRef());
            throw new BizException("cannot find order");
        }

        OrderQrcode orderQrcode = orderService.findOrderQrcode(order.getId());

        OrderStatusPojo orderStatusPojo = OrderStatusPojo.convert(order, orderQrcode);*/

        List<RichOrders> richOrderList = notifyService.listRichOrderWithQrCodeAndLatestStatus(merchantId, request.getMerchantOrderRef());
        if(richOrderList.isEmpty()){
            log.error("no order found, merchantId:{}, merchantOrderRef:{}", merchantId, request);
            throw new OrderNotFound();
        }


        List<OrderStatusPojo> orderStatusPojoList = richOrderList.stream().map(OrderStatusPojo::convertFromDynamicFields).toList();

        //OrderStatusPojo orderStatusPojo = OrderStatusPojo.convertFromDynamicFields(order);
        BaseResp<List<OrderStatusPojo>> resp = new BaseResp<>();
        resp.setData(orderStatusPojoList);

        // notifyService.updateOrderNotifyResult(richOrderList);
        return resp;

    }


    @Operation(summary = "查询订单中产品的套餐状态", description = "查询订单中产品的套餐状态.")
    @PostMapping("/order/getPlanStatus")
    @ApiUser(target = "merchant")
    public BaseResp<OrderPlanPojo> getPlanStatus(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody GetOrderPlanStatusRequest request) {
        log.debug("start getPlanStatus");

        String merchantId = headers.get("merchant-id");

        Orders order = merchantService.findOrderByMerchantIdAndMerchantOrderRef(merchantId, request.getMerchantOrderRef());
        if(order==null){
            log.error("order not found, merchantId:{}, merchantOrderRef:{}", merchantId, request.getMerchantOrderRef());
            throw new OrderNotFound();
        }

        if(order.getStatus()!=Orders.Status.COMPLETED){
            //订单状态不是成功状态，不返回订单中的套餐信息
            throw new OderPlanNotFound();
        }

        OrderPlan orderPlan = orderService.findOrderPlan(order);
        if(orderPlan==null){
            log.error("order plan not found, merchantId:{}, merchantOrderRef:{}", merchantId, request.getMerchantOrderRef());
            throw new OderPlanNotFound();
        }

        OrderPlanPojo orderPlanPojo = OrderPlanPojo.convert(request.getMerchantOrderRef(), orderPlan);
        BaseResp<OrderPlanPojo> resp = new BaseResp<>();
        resp.setData(orderPlanPojo);
        return resp;

    }


    /**
     *
     * @param headers 需要加上 @ApiIgnore 声明，这样就不会在DOC文档中展示headers这个参数了。然后在com.topos.esim.api.config.Swagger3Config中，配置每个请求的header需要的参数
     * @param request
     * @return
     */
    @Operation(summary = "查询预付费余额", description = "查询预付费余额")
    @PostMapping("/getBalance")
    @ApiUser(target = "merchant")
    public BaseResp<BalancePojo> getBalance(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody GetBalanceRequest request) {

        log.debug("start getBalance");

        String merchantId = headers.get("merchant-id");
        String balance = merchantService.getBalance(merchantId, request.getCurrency());

        BaseResp<BalancePojo> resp = new BaseResp<>();
        resp.setData(BalancePojo.convert(balance));
        return resp;
    }
}
