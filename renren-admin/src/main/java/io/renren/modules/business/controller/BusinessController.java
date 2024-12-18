package io.renren.modules.business.controller;

import io.renren.common.annotation.LogOperation;
import io.renren.common.constant.Constant;
import io.renren.common.page.PageData;
import io.renren.common.utils.ExcelUtils;
import io.renren.common.utils.Result;
import io.renren.modules.business.excel.HomesteadHolderExcel;
import io.renren.modules.business.excel.HomesteadMemberExcel;
import io.renren.modules.business.dto.FarmerDTO;
import io.renren.modules.business.dto.HomesteadDTO;
import io.renren.modules.business.dto.HomesteadOwnerDto;
import io.renren.modules.business.excel.FarmerExcel;
import io.renren.modules.business.excel.HomesteadOwnerExcel;
import io.renren.modules.business.service.BusinessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 *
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

    @GetMapping("farmerExport")
    @ApiOperation("农户基础信息导出")
    @LogOperation("农户基础信息导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
//    @RequiresPermissions("business:farmer:page")
    public void farmerExport(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletResponse response) throws Exception {
        params.put("page",1);
        params.put("limit",200);
        PageData<Map<String, Object>> page = businessService.farmerPage(params);
        List<FarmerDTO> farmerDTOList = new ArrayList<>();
        List<Map<String, Object>> list = page.getList();
        for (Map<String, Object> map : list) {
            FarmerDTO dto = new FarmerDTO();
            dto.setVillage_name(map.get("village_name").toString());
            dto.setAddress(map.get("address").toString());
            dto.setType_desc(map.get("type_desc").toString());
            dto.setFname(map.get("fname").toString());
            dto.setRelationship_desc(map.get("relationship_desc").toString());
            dto.setPhone(map.get("phone").toString());
            dto.setSexDesc(map.get("sex_desc").toString());
            dto.setIdnumber(map.get("idnumber").toString());
            dto.setNation(map.get("nation").toString());
            dto.setContracted_land_area2(map.get("contracted_land_area2").toString());
            dto.setHomestead_area1(map.get("homestead_area1").toString());
            farmerDTOList.add(dto);
        }
        ExcelUtils.exportExcelToTarget(response, null, farmerDTOList, FarmerExcel.class);
    }

    @GetMapping("exportFarmer")
    public void exportFarmer(@ApiIgnore @RequestParam Map<String, Object> params,@ApiIgnore HttpServletResponse response) throws Exception {
        List<FarmerDTO> list = businessService.exportFarmer(params, response);

        ExcelUtils.exportExcelToTarget(response, "农户基础数据", list, FarmerExcel.class);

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

    @GetMapping("homesteadPage")
    @ApiOperation("宅基地基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("homestead:homestead:page")
    public Result<PageData<Map<String, Object>>> homesteadPage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.homesteadPage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("homesteadExport")
    @ApiOperation("宅基地基础信息导出")
    @LogOperation("宅基地基础信息导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
//    @RequiresPermissions("homestead:homestead:export")
    public void homesteadExport(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletResponse response) throws Exception {
        params.put("page",1);
        params.put("limit",200);
        PageData<Map<String, Object>> page = businessService.homesteadPage(params);
        List<HomesteadDTO> homesteadDTOList = new ArrayList<>();
        List<Map<String, Object>> list = page.getList();
        for (Map<String, Object> map : list) {
            HomesteadDTO dto = new HomesteadDTO();
            dto.setZjddm(map.get("zjddm").toString());
            dto.setZjdpzmj(map.get("zjdpzmj").toString());
            dto.setSfcz_desc(map.get("sfcz_desc").toString());
            dto.setCzmj(map.get("czmj").toString());
            dto.setZjdqdfs(map.get("zjdqdfs").toString());
            dto.setZjdqdsj(map.get("zjdqdsj").toString());
            dto.setSffz_desc(map.get("sffz_desc").toString());
            dto.setZsh(map.get("zsh").toString());
            dto.setFzdw(map.get("fzdw").toString());
            homesteadDTOList.add(dto);
        }
        ExcelUtils.exportExcelToTarget(response, null, homesteadDTOList, FarmerExcel.class);
    }


    @GetMapping("exportHomestead")
    public void exportHomestead(@ApiIgnore @RequestParam Map<String, Object> params,@ApiIgnore HttpServletResponse response) throws Exception {
        List<HomesteadDTO> list = businessService.exportHomestead(params, response);

        ExcelUtils.exportExcelToTarget(response, "宅基地信息", list, FarmerExcel.class);

    }

    @GetMapping("homesteadHousePage")
    @ApiOperation("宅基地房屋基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("homestead:house:page")
    public Result<PageData<Map<String, Object>>> homesteadHousePage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.homesteadHousePage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("homesteadFarmerPage")
    @ApiOperation("宅基地农户基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("homestead:farmer:page")
    public Result<PageData<Map<String, Object>>> homesteadFarmerPage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.homesteadFarmerPage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("homesteadMemberPage")
    @ApiOperation("宅基地户内成员基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("homestead:member:page")
    public Result<PageData<Map<String, Object>>> homesteadMemberPage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.homesteadMemberPage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("homesteadOwnerPage")
    @ApiOperation("宅基地所有权人基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("homestead:owner:page")
    public Result<PageData<Map<String, Object>>> homesteadOwnerPage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.homesteadOwnerPage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("exportHomesteadOwner")
    @ApiOperation("导出宅基地所有权人基础信息")
    @LogOperation("导出宅基地所有权人基础信息")
    public void exportHomesteadOwner(@ApiIgnore @RequestParam Map<String, Object> params,@ApiIgnore HttpServletResponse response) throws Exception {
        List<HomesteadOwnerDto> list = businessService.exportHomesteadOwner(params, response);

        ExcelUtils.exportExcelToTarget(response, "宅基地所有权人基础信息", list, HomesteadOwnerExcel.class);

    }


    @GetMapping("homesteadHolderPage")
    @ApiOperation("宅基地使用权人基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("homestead:holder:page")
    public Result<PageData<Map<String, Object>>> homesteadHolderPage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.homesteadHolderPage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("economyPage")
    @ApiOperation("农村集体经济发展指数分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("business:economy:page")
    public Result<PageData<Map<String, Object>>> economyPage(@ApiIgnore @RequestParam Map<String, Object> params) throws Exception {
        PageData<Map<String, Object>> page = businessService.economyPage(params);
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("getMaxStatTime")
    @ApiOperation("农村集体经济发展指数获取最大日期")
    public Result getMaxStatTime() throws Exception {
        return new Result().ok(businessService.getMaxStatTime());
    }

    @GetMapping("homesteadMemberExport")
    @ApiOperation("宅基地户内成员基础信息导出")
    @LogOperation("宅基地户内成员基础信息导出")
    public void homesteadMemberExport(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletResponse response) throws Exception {
        List<HomesteadMemberExcel> list = businessService.homesteadMemberExport(params);

        ExcelUtils.exportExcel(response, "户内成员信息", list, HomesteadMemberExcel.class);
    }

    @GetMapping("homesteadHolderExport")
    @ApiOperation("宅基地使用权人基础信息导出")
    @LogOperation("宅基地使用权人基础信息导出")
    public void homesteadHolderExport(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletResponse response) throws Exception {
        List<HomesteadHolderExcel> list = businessService.homesteadHolderExport(params);

        ExcelUtils.exportExcel(response, "宅基地使用权人信息", list, HomesteadHolderExcel.class);
    }
}
