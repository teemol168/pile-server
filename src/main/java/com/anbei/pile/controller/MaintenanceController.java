package com.anbei.pile.controller;

import com.anbei.pile.model.Result;
import com.anbei.pile.model.maintenance.QrCodeConfigCommand;
import com.anbei.pile.model.maintenance.RemoteUpgradeCommand;
import com.anbei.pile.service.MaintenanceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;

/**
 * @author shuzhong
 * @Description 充电控制器
 * @createTime 2025/11/03 19:20
 */

@CrossOrigin
@Slf4j
@RestController
@RequestMapping("/v1/maintenance")
@Api(tags = "维护指令")
public class MaintenanceController {

    @Autowired
    private MaintenanceService maintenanceService;

    @ApiOperation("重启充电桩")
    @PostMapping("/restart")
    public void restart(@RequestParam String pileCode, @RequestParam int value) {
        maintenanceService.restart(pileCode, value);
    }

    @PostMapping("/upgrade")
    @ApiOperation("远程升级（推荐）")
    public Result<Void> upgrade(@Valid @RequestBody RemoteUpgradeCommand command) {
        maintenanceService.remoteUpgrade(command);
        return Result.success("升级指令下发成功");
    }

    @PostMapping("/setparam")
    @ApiOperation("设置充电桩工作参数")
    public Result<Void> setPileWorkParam(String pileCode, int enable, int maxPower) {
        maintenanceService.setPileWorkParam(pileCode, enable, maxPower);
        return Result.success("设置参数 指令下发成功");
    }

    @PostMapping("/sync-time")
    @ApiOperation("手动对时")
    public Result<Void> syncTime(@RequestParam String pileCode) {
        maintenanceService.syncTime(pileCode, LocalDateTime.now());
        return Result.success("对时指令已下发");
    }

    @PostMapping("/setqr")
    @ApiOperation("手设置二维码")
    public Result<Void> setQrCodePrefix(@RequestParam String pileCode, Integer format, String prefix) {
        QrCodeConfigCommand cmd = QrCodeConfigCommand.builder()
                .pileCode(pileCode)
                .format(format == null ? 1 : 0)
                .prefix(prefix).build();
        maintenanceService.sendQrCodePrefix(cmd);
        return Result.success("对时指令已下发");
    }
}