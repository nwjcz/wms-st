package com.example.web.controller;
import com.example.web.dto.*;
import com.example.web.dto.query.*;
import com.example.web.entity.*;
import com.example.web.mapper.*;
import com.example.web.service.*;
import com.example.web.tools.dto.*;
import com.example.web.dto.InventoryCheckDetDto;
import com.example.web.dto.query.InventoryCheckDetPagedInput;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import lombok.SneakyThrows;

/**
 * 盘点明细控制器
 */
@RestController()
@RequestMapping("/InventoryCheckDet")
public class InventoryCheckDetController {
    @Autowired()
    private InventoryCheckDetService InventoryCheckDetService;
    @Autowired()
    private InventoryCheckDetMapper InventoryCheckDetMapper;


    /**
     * 盘点明细分页查询
     */
    @RequestMapping(value = "/List", method = RequestMethod.POST)
    @SneakyThrows
    public PagedResult<InventoryCheckDetDto> List(@RequestBody InventoryCheckDetPagedInput input)  {
        return InventoryCheckDetService.List(input);
    }
     /**
     * 单个盘点明细查询接口
     */
    @RequestMapping(value = "/Get", method = RequestMethod.POST)
    @SneakyThrows
    public InventoryCheckDetDto Get(@RequestBody InventoryCheckDetPagedInput input) {

        return InventoryCheckDetService.Get(input);
    }
  
    /**
     * 盘点明细创建或则修改
     */
    @RequestMapping(value = "/CreateOrEdit", method = RequestMethod.POST)
    public InventoryCheckDetDto CreateOrEdit(@RequestBody InventoryCheckDetDto input) throws Exception {
        return InventoryCheckDetService.CreateOrEdit(input);
    }
    /**
     * 盘点明细删除
     */
    @RequestMapping(value = "/Delete", method = RequestMethod.POST)
    public void Delete(@RequestBody IdInput input)
    {
        InventoryCheckDetService.Delete(input);
    }

    /**
     * 盘点明细批量删除
     */
    @RequestMapping(value = "/BatchDelete", method = RequestMethod.POST)
    public void BatchDelete(@RequestBody IdsInput input)
    {
        InventoryCheckDetService.BatchDelete(input);
    }
  

 
}
