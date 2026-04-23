package com.anbei.pile.controller;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/2 22:10
 */

import com.anbei.pile.model.Result;
import com.anbei.pile.model.db.FeeStrategy;
import com.anbei.pile.service.FeeStrategyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 计费模型策略Controller（协议命令+平台管理接口）
 * 协议依据：6.5~6.8节桩端命令、9.5节平台设置命令
 */
@Slf4j
@RestController
@RequestMapping("/v1/feemodel")
@Api(tags = "计费模型策略（适配云快充协议）")
public class FeeStrategyController {

    @Autowired
    private FeeStrategyService strategyService;


    @ApiOperation("查询 所有计算模型")
    @RequestMapping(value = "/all", method = RequestMethod.GET)
    public Result all() {
        List<FeeStrategy> list = strategyService.list();
        return Result.success(list);
    }

    @ApiOperation("新增 计费模型")
    @RequestMapping(method = RequestMethod.POST)
    public Result save(@RequestBody FeeStrategy feeStrategy) {
        if (strategyService.save(feeStrategy)) {
            return Result.success(feeStrategy);
        } else {
            return Result.error();
        }
    }

    @ApiOperation("修改 计费模型")
    @RequestMapping(value="/{id}",method=RequestMethod.PUT)
    public Result update(@PathVariable("id") Integer id, @RequestBody FeeStrategy strategy) {
        strategy.setId(id);
        if (strategyService.updateById(strategy)) {
            return Result.success();
        } else {
            return Result.error();
        }
    }
    @ApiOperation("删除 计费模型")
    @RequestMapping(value="/{id}",method=RequestMethod.DELETE)
    public Result delete(@PathVariable("id") Integer id) {
        if (strategyService.removeById(id)) {
            return Result.success();
        } else {
            return Result.error();
        }
    }

}