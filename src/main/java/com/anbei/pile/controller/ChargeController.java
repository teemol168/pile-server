package com.anbei.pile.controller;

import com.anbei.pile.model.StartChargeRequest;
import com.anbei.pile.model.PileBase;
import com.anbei.pile.service.ChargeService;
import com.anbei.pile.utils.TransactionIdUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * @author shuzhong
 * @Description 充电控制器
 * @createTime 2025/11/03 19:20
 */

@CrossOrigin
@Slf4j
@RestController
@RequestMapping("/v1/charge")
@Api(tags = "充电控制器")
public class ChargeController {

    @Autowired
    private ChargeService chargeService;


    @ApiOperation("发起充电")
    @PostMapping("/startCharge")
    public void startCharge(@RequestParam String pileCode, @RequestParam int gunNo, @RequestParam BigDecimal amount) {
        StartChargeRequest request = new StartChargeRequest();
        request.setPileCode(pileCode);
        request.setGunNo(String.format("%02d", gunNo));
        String transactionId = TransactionIdUtil.generate(pileCode, gunNo);
        request.setTradeNo(transactionId);
        request.setAmount(amount);
        chargeService.startCharge(request);
    }

    @ApiOperation("停止充电")
    @PostMapping("/stopCharge")
    public void stopCharge(@RequestParam String pileCode, @RequestParam int gunNo) {
        PileBase request = new PileBase();
        request.setPileCode(pileCode);
        request.setGunNo(String.format("%02d", gunNo));
        chargeService.stopCharge(request);
    }

    @ApiOperation("设置计费模型")
    @PostMapping("/setfee")
    public void setFeeStrategy(@RequestParam String pileCode) {
        PileBase request = new PileBase();
        request.setPileCode(pileCode);
        chargeService.sendCommand4setfee(request);
    }
}