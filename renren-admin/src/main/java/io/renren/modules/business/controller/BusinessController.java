package io.renren.modules.business.controller;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.util.PoiPublicUtil;
import io.renren.common.annotation.LogOperation;
import io.renren.common.constant.Constant;
import io.renren.common.page.PageData;
import io.renren.common.utils.ExcelUtils;
import io.renren.common.utils.QrCodeUtils;
import io.renren.common.utils.Result;
import io.renren.modules.business.dto.*;
import io.renren.modules.business.excel.*;
import io.renren.modules.business.service.BusinessService;
import io.renren.modules.security.user.SecurityUser;
import io.renren.modules.security.user.UserDetail;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.RenderedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URLEncoder;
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
    public void farmerExport(@ApiIgnore @RequestParam Map<String, Object> params,@ApiIgnore HttpServletResponse response) throws Exception {
        List<FarmerDTO> list = businessService.farmerExport(params, response);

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

    @GetMapping("exportHomestead")
    @ApiOperation("宅基地基础信息导出")
    @LogOperation("宅基地基础信息导出")
    //    @RequiresPermissions("homestead:homestead:export")
    public void exportHomestead(@ApiIgnore @RequestParam Map<String, Object> params,@ApiIgnore HttpServletResponse response) throws Exception {
        List<HomesteadDTO> list = businessService.exportHomestead(params, response);

        if (params.get("exportStyle").toString().equals("excel")) {
            ExcelUtils.exportExcelToTarget(response, "宅基地信息", list, HomesteadExcel.class);
        } else {
            ExcelUtils.exportTxt(response, "宅基地信息", list, HomesteadExcel.class);
        }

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

    @GetMapping("exporthomesteadHouse")
    @ApiOperation("导出宅基地房屋基础信息")
    @LogOperation("导出宅基地房屋基础信息")
    public void exporthomesteadHouse(@ApiIgnore @RequestParam Map<String, Object> params,@ApiIgnore HttpServletResponse response) throws Exception {
        List<HomesteadHouseDto> list = businessService.exporthomesteadHouse(params, response);

        if (params.get("exportStyle").toString().equals("excel")) {
            ExcelUtils.exportExcelToTarget(response, "宅基地房屋基础信息", list, HomesteadHouseExcel.class);
        } else {
            ExcelUtils.exportTxt(response, "宅基地房屋基础信息", list, HomesteadHouseExcel.class);
        }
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

    @GetMapping("homesteadFarmerExport")
    public void homesteadFarmerExport(@ApiIgnore @RequestParam Map<String, Object> params,@ApiIgnore HttpServletResponse response) throws Exception {
        List<HomesteadFarmerDTO> list = businessService.homesteadFarmerExport(params, response);

        if (params.get("exportStyle").toString().equals("excel")) {
            ExcelUtils.exportExcelToTarget(response, "农户信息", list, HomesteadFarmerExcel.class);
        } else {
            ExcelUtils.exportTxt(response, "农户信息", list, HomesteadFarmerExcel.class);
        }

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
        if(params.get("exportStyle").toString().equals("excel")) {
            ExcelUtils.exportExcelToTarget(response, "宅基地所有权人基础信息", list, HomesteadOwnerExcel.class);
        }else{
            ExcelUtils.exportTxt(response, "宅基地所有权人基础信息", list, HomesteadOwnerExcel.class);
        }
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

        if(params.get("exportStyle").toString().equals("excel")) {
            ExcelUtils.exportExcel(response, "户内成员信息", list, HomesteadMemberExcel.class);
        }else{
            ExcelUtils.exportTxt(response, "户内成员信息", list, HomesteadMemberExcel.class);
        }

    }

    @GetMapping("homesteadHolderExport")
    @ApiOperation("宅基地使用权人基础信息导出")
    @LogOperation("宅基地使用权人基础信息导出")
    public void homesteadHolderExport(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletResponse response) throws Exception {
        List<HomesteadHolderExcel> list = businessService.homesteadHolderExport(params);

        if(params.get("exportStyle").toString().equals("excel")) {
            ExcelUtils.exportExcel(response, "宅基地使用权人信息", list, HomesteadHolderExcel.class);
        }else{
            ExcelUtils.exportTxt(response, "宅基地使用权人信息", list, HomesteadHolderExcel.class);
        }
    }

    @GetMapping("getQRCode")
    @ApiOperation("生成二维码")
    @LogOperation("生成二维码")
    public void getQRCode(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletRequest request, HttpServletResponse response) throws Exception {
        String farmer_id = params.get("farmer_id").toString();
        String token = request.getHeader(Constant.TOKEN_HEADER);

        //如果header中不存在token，则从参数中获取token
        if(StringUtils.isBlank(token)){
            token = request.getParameter(Constant.TOKEN_HEADER);
        }
        InputStream inputStream = QrCodeUtils.createQRcode("http://103.89.185.176:8004/#/farmer-qr_code?token="+token + "&farmer_id="+farmer_id, 120);
//        System.out.println("http://localhost:8004/#/farmer-qr_code?token="+token + "&farmer_id="+farmer_id);
//        InputStream inputStream = QrCodeUtils.createQRcode("http://localhost:8004/#/farmer-qr_code?token="+token + "&farmer_id="+farmer_id, 120);
//        ImageIO.write((RenderedImage) qRcode, QrCodeUtils.FORMAT, response.getOutputStream());
        ServletOutputStream outputStream = response.getOutputStream();
        // 读取输入流并写入输出流
        byte[] buffer = new byte[4096];
        int bytesRead = -1;

        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        // 关闭流
        inputStream.close();
        outputStream.flush();
        outputStream.close();
    }

    @GetMapping("getQRCodeCommon")
    @ApiOperation("生成二维码-共用")
    @LogOperation("生成二维码-共用")
    public void getQRCodeCommon(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletRequest request, HttpServletResponse response) throws Exception {
        String token = request.getHeader(Constant.TOKEN_HEADER);

        //如果header中不存在token，则从参数中获取token
        if(StringUtils.isBlank(token)){
            token = request.getParameter(Constant.TOKEN_HEADER);
        }

        InputStream inputStream = null;
        switch (params.get("page_type").toString()) {
            case "farmer_id":
                inputStream = QrCodeUtils.createQRcode("http://103.89.185.176:8004/#/farmer-qr_code?token="+token + "&farmer_id="+params.get("farmer_id"), 120);
                break;
            case "asset_code":
                inputStream = QrCodeUtils.createQRcode("http://103.89.185.176:8004/#/asset-qr_code?token="+token + "&asset_code="+params.get("asset_code"), 120);
                break;
            case "homestead":
                inputStream = QrCodeUtils.createQRcode("http://103.89.185.176:8004/#/homestead-qr_code?token=" + token + "&zjddm=" + params.get("zjddm"), 120);
                break;
            case "homestead_house":
                inputStream = QrCodeUtils.createQRcode("http://103.89.185.176:8004/#/house-qr_code?token=" + token + "&nmfwdm=" + params.get("nmfwdm"), 120);
                break;
            case "homestead_farmer":
                inputStream = QrCodeUtils.createQRcode("http://103.89.185.176:8004/#/homestead_farmer-qr_code?token=" + token + "&nhdm=" + params.get("nhdm"), 120);
                break;
            case "homestead_member":
                inputStream = QrCodeUtils.createQRcode("http://103.89.185.176:8004/#/member-qr_code?token=" + token + "&nhdm=" + params.get("nhdm") + "&xm" + params.get("xm"), 120);
                break;
            case "homestead_owner":
                inputStream = QrCodeUtils.createQRcode("http://103.89.185.176:8004/#/owner-qr_code?token=" + token + "&suyqrdm=" + params.get("suyqrdm"), 120);
                break;
            case "homestead_holder":
                inputStream = QrCodeUtils.createQRcode("http://103.89.185.176:8004/#/holder-qr_code?token=" + token + "&shyqrdm=" + params.get("shyqrdm"), 120);
                break;
            default:
                inputStream = QrCodeUtils.createQRcode("NULL", 120);
        }
        ServletOutputStream outputStream = response.getOutputStream();
        // 读取输入流并写入输出流
        byte[] buffer = new byte[4096];
        int bytesRead = -1;

        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        // 关闭流
        inputStream.close();
        outputStream.flush();
        outputStream.close();
    }


    @GetMapping("getQRresult")
    @ApiOperation("扫二维码农户基础信息分页")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("business:farmer:page")
    public Result<PageData<Map<String, Object>>> getQRresult(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletResponse response) throws Exception {
        PageData<Map<String, Object>> page = businessService.farmerPage(params);
        List<Map<String, Object>> list = page.getList();
        if(CollectionUtils.isNotEmpty(list)) {
            List<Map<String, Object>> mapList = new ArrayList<>();
            mapList.add(list.get(0));
            page.setList(mapList);
        }
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }

    @GetMapping("getAssetQRPage")
    @ApiOperation("扫二维码农村资产基础信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = Constant.PAGE, value = "当前页码，从1开始", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.LIMIT, value = "每页显示记录数", paramType = "query", required = true, dataType = "int"),
            @ApiImplicitParam(name = Constant.ORDER_FIELD, value = "排序字段", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = Constant.ORDER, value = "排序方式，可选值(asc、desc)", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("business:asset:page")
    public Result<PageData<Map<String, Object>>> getAssetQRPage(@ApiIgnore @RequestParam Map<String, Object> params, HttpServletResponse response) throws Exception {
        PageData<Map<String, Object>> page = businessService.assetPage(params);
        List<Map<String, Object>> list = page.getList();
        if(CollectionUtils.isNotEmpty(list)) {
            List<Map<String, Object>> mapList = new ArrayList<>();
            mapList.add(list.get(0));
            page.setList(mapList);
        }
        return new Result<PageData<Map<String, Object>>>().ok(page);
    }
}
