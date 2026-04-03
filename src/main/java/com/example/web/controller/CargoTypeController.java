package com.example.web.controller;
import com.example.web.dto.*;
import com.example.web.dto.query.*;
import com.example.web.entity.*;
import com.example.web.mapper.*;
import com.example.web.service.*;
import com.example.web.tools.dto.*;
import com.example.web.dto.CargoTypeDto;
import com.example.web.dto.query.CargoTypePagedInput;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import lombok.SneakyThrows;

/**
 * 商品分类控制器
 */
@RestController()
@RequestMapping("/CargoType")
public class CargoTypeController {
    @Autowired()
    private CargoTypeService CargoTypeService;
    @Autowired()
    private CargoTypeMapper CargoTypeMapper;
    /**
     * 商品分类分页查询
     */
    @PostMapping(value = "/List")
    @SneakyThrows
    public PagedResult<CargoTypeDto> List(@RequestBody CargoTypePagedInput input)  {
        return CargoTypeService.List(input);
    }
     /**
     * 单个商品分类查询接口
     */
    @PostMapping(value = "/Get")
    @SneakyThrows
    public CargoTypeDto Get(@RequestBody CargoTypePagedInput input) {

        return CargoTypeService.Get(input);
    }
  
    /**
     * 商品分类创建或则修改
     */
    @PostMapping(value = "/CreateOrEdit")
    public CargoTypeDto CreateOrEdit(@RequestBody CargoTypeDto input) throws Exception {
        return CargoTypeService.CreateOrEdit(input);
    }
    /**
     * 商品分类删除
     */
    @RequestMapping(value = "/Delete", method = RequestMethod.POST)
    public void Delete(@RequestBody IdInput input)
    {
        CargoTypeService.Delete(input);
    }

    /**
     * 商品分类批量删除
     */
    @RequestMapping(value = "/BatchDelete", method = RequestMethod.POST)
    public void BatchDelete(@RequestBody IdsInput input)
    {
        CargoTypeService.BatchDelete(input);
    }
  

 
}
