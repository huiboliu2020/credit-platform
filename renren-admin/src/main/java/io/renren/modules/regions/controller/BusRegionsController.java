package io.renren.modules.regions.controller;

import cn.hutool.core.lang.Dict;
import com.fasterxml.jackson.annotation.JsonView;
import io.renren.common.annotation.LogOperation;
import io.renren.common.utils.ConvertUtils;
import io.renren.common.utils.Result;
import io.renren.common.validator.AssertUtils;
import io.renren.common.validator.ValidatorUtils;
import io.renren.common.validator.group.AddGroup;
import io.renren.common.validator.group.DefaultGroup;
import io.renren.common.validator.group.UpdateGroup;
import io.renren.modules.carbondetail.service.CarbonDetailService;
import io.renren.modules.regions.dto.BusRegionsDTO;
import io.renren.modules.regions.dto.RegionDTO;
import io.renren.modules.regions.entity.BusRegionsEntity;
import io.renren.modules.regions.service.BusRegionsService;
import io.renren.modules.regions.vo.BusRegionsVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @author Brett Wang battle001@qq.com
 * @since 1.0.0 2020-07-18
 */
@RestController
@RequestMapping("regions/busregions")
@Api(tags = "")
public class BusRegionsController {
    @Autowired
    private BusRegionsService busRegionsService;

    @Autowired
    private CarbonDetailService carbonDetailService;

    @GetMapping("list")
    @ApiOperation("列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "type", value = "1查询列表  2查询子地区", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "regionid", value = "地区编码 查询子地区的时候需要传", paramType = "query", dataType = "String")
    })
    @RequiresPermissions("regions:busregions:page")
    public Result<List<BusRegionsDTO>> page(@ApiIgnore @RequestParam Map<String, Object> params) {
        List<BusRegionsDTO> list = busRegionsService.getList(params);

        // 循环每个区划，查询区划下碳排放量和碳汇量总合
        for (BusRegionsDTO busRegionsDTO : list) {
            Dict dict = Dict.create().set("regionId", busRegionsDTO.getRegionid()).set("year", params.get("year"));
            Map<String, BigDecimal> map = carbonDetailService.queryRegionCarbonSourceSum(dict);
            busRegionsDTO.setCarbonDischarge(map.get("carbonDischarge"));
            busRegionsDTO.setCarbonSink(map.get("carbonSink"));
        }

        return new Result<List<BusRegionsDTO>>().ok(list);
    }

    @GetMapping("{id}")
    @ApiOperation("信息")
    @RequiresPermissions("regions:busregions:info")
    public Result<BusRegionsDTO> get(@PathVariable("id") Long id) {
        BusRegionsDTO data = busRegionsService.get(id);
        return new Result<BusRegionsDTO>().ok(data);
    }

    @GetMapping("regionid")
    @ApiOperation("根据上级区划编号获取下级区划列表")
    public Result<List<RegionDTO>> getRegionsByRegionid(@RequestParam("regionid") String regionid, Integer firstInto) {
        List<BusRegionsEntity> data = busRegionsService.getRegionsByRegionid(regionid, firstInto);
        return new Result<List<RegionDTO>>().ok(ConvertUtils.sourceToTarget(data, RegionDTO.class));
    }


    @GetMapping("getAll")
    @ApiOperation("获得所有的省市区村集体")
    public Result<List<BusRegionsVo>> getAll(@RequestParam("regionid") String regionId) {
        List<BusRegionsVo> data = busRegionsService.getAll(regionId);
        return new Result<List<BusRegionsVo>>().ok(data);
    }

    @GetMapping("/getCountyByRegionid")
    @ApiOperation("根据上级区划编号获取下级区划列表(区县)")
    public Result<List<BusRegionsEntity>> getCountyByRegionid(@RequestParam("regionid") String regionid, Integer firstInto) {
        List<BusRegionsEntity> data = busRegionsService.getRegionsByRegionid(regionid, firstInto);
        return new Result<List<BusRegionsEntity>>().ok(data);
    }

    @GetMapping("getOne/{regionId}")
    @ApiOperation("根据区划编号获取区划对象")
    public Result<BusRegionsEntity> getOenRegionsByRegionId(@PathVariable("regionId") String regionId) {
        BusRegionsEntity data = busRegionsService.getOneRegionsByRegionid(regionId);
        return new Result<BusRegionsEntity>().ok(data);
    }

    @GetMapping("getNextRegionId")
    @ApiOperation("根据上级区划编号获取下级区划列表")
    public Result<List<BusRegionsEntity>> getNextRegionId(@RequestParam("regionId") String regionId) {
        List<BusRegionsEntity> data = busRegionsService.getNextRegionId(regionId);
        return new Result<List<BusRegionsEntity>>().ok(data);
    }

    @PostMapping
    @ApiOperation("新增保存行政区划")
    @LogOperation("新增保存行政区划")
    @RequiresPermissions("regions:busregions:save")
    public Result save(@RequestBody BusRegionsDTO dto) {
        //效验数据
        ValidatorUtils.validateEntity(dto, AddGroup.class, DefaultGroup.class);

        //检测行政区编号是否存在
        BusRegionsEntity busRegionsEntity = busRegionsService.getOneRegionsByRegionid(dto.getRegionid());
        if (busRegionsEntity != null) {
            return new Result().error("行政区编号已存在!");
        }

        busRegionsEntity = busRegionsService.getOneRegionsByRegionid(dto.getParentRegionId());
        if (busRegionsEntity == null) {
            return new Result().error("上级区域不存在!");
        }
        //该节点的状态是否是有节点状态
        if (busRegionsEntity.getHashchildarea() != 0) {
            busRegionsEntity.setHashchildarea(0);
            BusRegionsDTO regionsDTO = new BusRegionsDTO();
            BeanUtils.copyProperties(busRegionsEntity, regionsDTO);
            busRegionsService.update(regionsDTO);//更新父节点
        }

        int parentRegionIdLength = dto.getParentRegionId().length();
        //当前地区的行政区编号
        String regionId = dto.getRegionid().substring(0, parentRegionIdLength);
        if (!dto.getParentRegionId().equalsIgnoreCase(regionId)) {
            return new Result().error("行政区编号必须以上级区域编号开头!");
        }
        dto.setHashchildarea(1);
        busRegionsService.save(dto);
        return new Result();
    }

    @PutMapping
    @ApiOperation("修改保存行政区划")
    @LogOperation("修改保存行政区划")
    @RequiresPermissions("regions:busregions:update")
    public Result update(@RequestBody BusRegionsDTO dto) {
        //效验数据
        ValidatorUtils.validateEntity(dto, UpdateGroup.class, DefaultGroup.class);
        Result<BusRegionsEntity> result = getOenRegionsByRegionId(dto.getRegionid());
        if (result.getData() != null) {
            if (!dto.getId().equals(result.getData().getId())) {
                return new Result().error("行政区编号已存在!");
            }
        }
        busRegionsService.update(dto);

        return new Result();
    }

    @DeleteMapping
    @ApiOperation("删除行政区划")
    @LogOperation("删除行政区划")
    @RequiresPermissions("regions:busregions:delete")
    public Result delete(@RequestBody Long[] ids) {
        //效验数据
        AssertUtils.isArrayEmpty(ids, "id");
        for (Long id : ids) {
            BusRegionsDTO dto = busRegionsService.get(id);
            if (dto == null) {
                return new Result().error("该数据不存在!");
            }
            Result<List<BusRegionsEntity>> result = this.getNextRegionId(dto.getRegionid());
            if (result.getData().size() > 0) {
                return new Result().error("地区下有子节点不能删除!");
            }
        }
        busRegionsService.delete(ids);
        return new Result();
    }
}
