package io.renren.modules.basic.controller;

import cn.hutool.core.util.StrUtil;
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
import io.renren.modules.basic.dto.PlantCultureTypeDTO;
import io.renren.modules.basic.excel.PlantCultureTypeExcel;
import io.renren.modules.basic.service.PlantCultureTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 种植/养殖品种表
 *
 * @author lcr
 * @since 1.0.0 2021-11-02
 */
@RestController
@RequestMapping("basic/plantculturetype")
@Api(tags="种植/养殖品种表")
public class PlantCultureTypeController {
    @Autowired
    private PlantCultureTypeService plantCultureTypeService;

    @GetMapping("page")
    @ApiOperation("分页")
    @ApiImplicitParams({
        @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType="int") ,
        @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query",required = true, dataType="int") ,
        @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType="String") ,
        @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType="String")
    })
    @RequiresPermissions("basic:plantculturetype:page")
    public Result<PageData<PlantCultureTypeDTO>> page(@ApiIgnore @RequestParam Map<String, Object> params){
        PageData<PlantCultureTypeDTO> page = plantCultureTypeService.page(params);

        return new Result<PageData<PlantCultureTypeDTO>>().ok(page);
    }

    @GetMapping("{id}")
    @ApiOperation("信息")
    @RequiresPermissions("basic:plantculturetype:info")
    public Result<PlantCultureTypeDTO> get(@PathVariable("id") Long id){
        PlantCultureTypeDTO data = plantCultureTypeService.get(id);

        return new Result<PlantCultureTypeDTO>().ok(data);
    }

    @PostMapping
    @ApiOperation("保存")
    @LogOperation("保存")
    @RequiresPermissions("basic:plantculturetype:save")
    public Result save(@RequestBody PlantCultureTypeDTO dto){
        //效验数据
        ValidatorUtils.validateEntity(dto, AddGroup.class, DefaultGroup.class);

        plantCultureTypeService.save(dto);

        return new Result();
    }

    @PutMapping
    @ApiOperation("修改")
    @LogOperation("修改")
    @RequiresPermissions("basic:plantculturetype:update")
    public Result update(@RequestBody PlantCultureTypeDTO dto){
        //效验数据
        ValidatorUtils.validateEntity(dto, UpdateGroup.class, DefaultGroup.class);

        plantCultureTypeService.update(dto);

        return new Result();
    }

    @DeleteMapping
    @ApiOperation("删除")
    @LogOperation("删除")
    @RequiresPermissions("basic:plantculturetype:delete")
    public Result delete(@RequestBody Long[] ids){
        //效验数据
        AssertUtils.isArrayEmpty(ids, "id");

        plantCultureTypeService.delete(ids);

        return new Result();
    }

    @GetMapping("export")
    @ApiOperation("导出")
    @LogOperation("导出")
    @RequiresPermissions("basic:plantculturetype:export")
    public void export(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletResponse response) throws Exception {
        List<PlantCultureTypeDTO> list = plantCultureTypeService.list(params);

        ExcelUtils.exportExcelToTarget(response, null, list, PlantCultureTypeExcel.class);
    }

    @GetMapping("allType")
    @ApiOperation("根据用地类型，碳类型查询种植养殖品种")
    public Result<List<PlantCultureTypeDTO>> getAllType(@RequestParam("landType") String landType,@RequestParam("carbonType") Integer carbonType){
        if (StrUtil.isEmpty(landType)){
            return new Result<List<PlantCultureTypeDTO>>().error("参数landType不能为空");
        }
        if (null == carbonType){
            return new Result<List<PlantCultureTypeDTO>>().error("参数carbonType不能为空");
        }
        Map<String,Object> params = new HashMap<>();
        params.put("landType",landType);
        params.put("isUsed", 0);
        params.put("carbonType", carbonType);
        List<PlantCultureTypeDTO> data = plantCultureTypeService.list(params);

        return new Result<List<PlantCultureTypeDTO>>().ok(data);
    }

}