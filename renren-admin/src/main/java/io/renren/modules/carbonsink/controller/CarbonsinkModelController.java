package io.renren.modules.carbonsink.controller;

import io.renren.common.annotation.LogOperation;
import io.renren.common.constant.Constant;
import io.renren.common.page.PageData;
import io.renren.common.utils.ExcelUtils;
import io.renren.common.utils.Result;
import io.renren.common.validator.AssertUtils;
import io.renren.common.validator.ValidatorUtils;
import io.renren.common.validator.group.AddGroup;
import io.renren.common.validator.group.DefaultGroup;
import io.renren.common.validator.group.UpdateGroup;
import io.renren.modules.carbonsink.dto.CarbonsinkModelDTO;
import io.renren.modules.carbonsink.excel.CarbonsinkModelExcel;
import io.renren.modules.carbonsink.service.CarbonsinkModelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;


/**
 * 碳汇测算模型管理
 *
 * @author zp
 * @since 1.0.0 2021-11-05
 */
@RestController
@RequestMapping("carbonsink/carbonsinkmodel")
@Api(tags = "碳汇测算模型管理")
public class CarbonsinkModelController {
    @Autowired
    private CarbonsinkModelService carbonsinkModelService;

    @GetMapping("page")
    @ApiOperation("分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("carbonsink:carbonsinkmodel:page")
    public Result<PageData<CarbonsinkModelDTO>> page(@ApiIgnore @RequestParam Map<String, Object> params) {
        PageData<CarbonsinkModelDTO> page = carbonsinkModelService.page(params);

        return new Result<PageData<CarbonsinkModelDTO>>().ok(page);
    }

    @GetMapping("{id}")
    @ApiOperation("信息")
    @RequiresPermissions("carbonsink:carbonsinkmodel:info")
    public Result<CarbonsinkModelDTO> get(@PathVariable("id") Long id) {
        CarbonsinkModelDTO data = carbonsinkModelService.get(id);

        return new Result<CarbonsinkModelDTO>().ok(data);
    }

    @PostMapping
    @ApiOperation("保存")
    @LogOperation("保存")
    @RequiresPermissions("carbonsink:carbonsinkmodel:save")
    public Result save(@RequestBody CarbonsinkModelDTO dto) {
        //效验数据
        ValidatorUtils.validateEntity(dto, AddGroup.class, DefaultGroup.class);

        carbonsinkModelService.save(dto);

        return new Result();
    }

    @PutMapping
    @ApiOperation("修改")
    @LogOperation("修改")
    @RequiresPermissions("carbonsink:carbonsinkmodel:update")
    public Result update(@RequestBody CarbonsinkModelDTO dto) {
        //效验数据
        ValidatorUtils.validateEntity(dto, UpdateGroup.class, DefaultGroup.class);

        carbonsinkModelService.update(dto);

        return new Result();
    }

    @DeleteMapping
    @ApiOperation("删除")
    @LogOperation("删除")
    @RequiresPermissions("carbonsink:carbonsinkmodel:delete")
    public Result delete(@RequestBody Long[] ids) {
        //效验数据
        AssertUtils.isArrayEmpty(ids, "id");

        carbonsinkModelService.delete(ids);

        return new Result();
    }

    @GetMapping("export")
    @ApiOperation("导出")
    @LogOperation("导出")
    @RequiresPermissions("carbonsink:carbonsinkmodel:export")
    public void export(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletResponse response) throws Exception {
        List<CarbonsinkModelDTO> list = carbonsinkModelService.list(params);

        ExcelUtils.exportExcelToTarget(response, null, list, CarbonsinkModelExcel.class);
    }

}
