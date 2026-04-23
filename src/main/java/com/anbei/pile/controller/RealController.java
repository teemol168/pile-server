package com.anbei.pile.controller;

import com.anbei.pile.model.PileBase;
import com.anbei.pile.model.StartChargeRequest;
import com.anbei.pile.service.ChargeService;
import com.anbei.pile.service.RealTimeService;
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
@RequestMapping("/v1/realtime")
@Api(tags = "实时数据")
public class RealController {

    @Autowired
    private RealTimeService realTimeService;


    @ApiOperation("发送实时帧")
    @PostMapping("/send")
    public void sendRealTimeCommand(@RequestParam String pileCode, @RequestParam int gunNo) {
        PileBase request = new PileBase();
        request.setPileCode(pileCode);
        request.setGunNo(String.format("%02d", gunNo));
        realTimeService.sendRealTimeCommand(request);
    }
}