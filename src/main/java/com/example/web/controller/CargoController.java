package com.example.web.controller;
import com.example.web.dto.*;
import com.example.web.dto.query.*;
import com.example.web.entity.*;
import com.example.web.mapper.*;
import com.example.web.service.*;
import com.example.web.tools.dto.*;
import com.example.web.dto.CargoDto;
import com.example.web.dto.query.CargoPagedInput;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import lombok.SneakyThrows;

/**
 * 商品控制器
 */
@RestController()
@RequestMapping("/Cargo")
public class CargoController {
    @Autowired()
    private CargoService CargoService;
    @Autowired()
    private CargoMapper CargoMapper;
    /**
     * 商品分页查询
     */
    @PostMapping(value = "/List")
    @SneakyThrows
    public PagedResult<CargoDto> List(@RequestBody CargoPagedInput input)  {
        return CargoService.List(input);
    }
     /**
     * 单个商品查询接口
     */
    @PostMapping(value = "/Get")
    @SneakyThrows
    public CargoDto Get(@RequestBody CargoPagedInput input) {

        return CargoService.Get(input);
    }
  
    /**
     * 商品创建或则修改
     */
    @PostMapping(value = "/CreateOrEdit")
    public CargoDto CreateOrEdit(@RequestBody CargoDto input) throws Exception {
        return CargoService.CreateOrEdit(input);
    }
    /**
     * 商品删除
     */
    @PostMapping(value = "/Delete")
    public void Delete(@RequestBody IdInput input)
    {
        CargoService.Delete(input);
    }

    /**
     * 商品批量删除
     */
    @PostMapping(value = "/BatchDelete")
    public void BatchDelete(@RequestBody IdsInput input)
    {
        CargoService.BatchDelete(input);
    }
  

 
}
