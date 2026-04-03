package com.example.web.controller;
import com.example.web.dto.*;
import com.example.web.dto.query.*;
import com.example.web.entity.*;
import com.example.web.mapper.*;
import com.example.web.service.*;
import com.example.web.tools.dto.*;
import com.example.web.dto.StockOutDetDto;
import com.example.web.dto.query.StockOutDetPagedInput;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import lombok.SneakyThrows;

/**
 * 出库明细控制器
 */
@RestController()
@RequestMapping("/StockOutDet")
public class StockOutDetController {
    @Autowired()
    private StockOutDetService StockOutDetService;
    @Autowired()
    private StockOutDetMapper StockOutDetMapper;
    /**
     * 出库明细分页查询
     */
    @RequestMapping(value = "/List", method = RequestMethod.POST)
    @SneakyThrows
    public PagedResult<StockOutDetDto> List(@RequestBody StockOutDetPagedInput input)  {
        return StockOutDetService.List(input);
    }
     /**
     * 单个出库明细查询接口
     */
    @RequestMapping(value = "/Get", method = RequestMethod.POST)
    @SneakyThrows
    public StockOutDetDto Get(@RequestBody StockOutDetPagedInput input) {

        return StockOutDetService.Get(input);
    }
  
    /**
     * 出库明细创建或则修改
     */
    @RequestMapping(value = "/CreateOrEdit", method = RequestMethod.POST)
    public StockOutDetDto CreateOrEdit(@RequestBody StockOutDetDto input) throws Exception {
        return StockOutDetService.CreateOrEdit(input);
    }
    /**
     * 出库明细删除
     */
    @RequestMapping(value = "/Delete", method = RequestMethod.POST)
    public void Delete(@RequestBody IdInput input)
    {
        StockOutDetService.Delete(input);
    }

    /**
     * 出库明细批量删除
     */
    @RequestMapping(value = "/BatchDelete", method = RequestMethod.POST)
    public void BatchDelete(@RequestBody IdsInput input)
    {
        StockOutDetService.BatchDelete(input);
    }
  

 
}
