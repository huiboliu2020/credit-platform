package io.renren.modules.business.controller;

import io.renren.common.constant.Constant;
import io.renren.common.page.PageData;
import io.renren.common.utils.Result;
import io.renren.modules.business.service.BusinessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;


/**
 * 碳汇测算模型管理
 *
 * @author zp
 * @since 1.0.0 2021-11-17
 */
@RestController
@RequestMapping("business")
@Api(tags = "各业务数据查询统一入口类")
public class BusinessController {
    @Autowired
    private BusinessService businessService;

    @GetMapping("farmerPage")
    @ApiOperation("农户基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("business:farmer:page")
    public Result<PageData<Map<String, Object>>> farmerPage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.farmerPage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("assetPage")
    @ApiOperation("资产基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("business:asset:page")
    public Result<PageData<Map<String, Object>>> assetPage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.assetPage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("resourcePage")
    @ApiOperation("资源基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("business:resource:page")
    public Result<PageData<Map<String, Object>>> resourcePage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.resourcePage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("fundList")
    @ApiOperation("资金基础信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("business:fund:page")
    public Result<List<Map<String, Object>>> fundList(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        List<Map<String, Object>> list = businessService.fundList(params);
        return new Result<List<Map<String, Object>>>().ok(list);
    }

    @GetMapping("businessEntityPage")
    @ApiOperation("经营主体基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("business:entity:page")
    public Result<PageData<Map<String, Object>>> businessEntityPage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.businessEntityPage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }
}
