package com.example.web.controller;
import com.example.web.dto.*;
import com.example.web.dto.query.*;
import com.example.web.entity.*;
import com.example.web.mapper.*;
import com.example.web.service.*;
import com.example.web.tools.dto.*;
import com.example.web.dto.InventoryRuningRecordDto;
import com.example.web.dto.query.InventoryRuningRecordPagedInput;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import lombok.SneakyThrows;
import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;
/**
 * 库存流水记录控制器
 */
@RestController()
@RequestMapping("/InventoryRuningRecord")
public class InventoryRuningRecordController {
    @Autowired()
    private InventoryRuningRecordService InventoryRuningRecordService;
    @Autowired()
    private InventoryRuningRecordMapper InventoryRuningRecordMapper;
    /**
     * 库存流水记录分页查询
     */
    @RequestMapping(value = "/List", method = RequestMethod.POST)
    @SneakyThrows
    public PagedResult<InventoryRuningRecordDto> List(@RequestBody InventoryRuningRecordPagedInput input)  {
        return InventoryRuningRecordService.List(input);
    }
     /**
     * 单个库存流水记录查询接口
     */
    @RequestMapping(value = "/Get", method = RequestMethod.POST)
    @SneakyThrows
    public InventoryRuningRecordDto Get(@RequestBody InventoryRuningRecordPagedInput input) {

        return InventoryRuningRecordService.Get(input);
    }
  
    /**
     * 库存流水记录创建或则修改
     */
    @RequestMapping(value = "/CreateOrEdit", method = RequestMethod.POST)
    public InventoryRuningRecordDto CreateOrEdit(@RequestBody InventoryRuningRecordDto input) throws Exception {
        return InventoryRuningRecordService.CreateOrEdit(input);
    }
    /**
     * 库存流水记录删除
     */
    @RequestMapping(value = "/Delete", method = RequestMethod.POST)
    public void Delete(@RequestBody IdInput input)
    {
        InventoryRuningRecordService.Delete(input);
    }

    /**
     * 库存流水记录批量删除
     */
    @RequestMapping(value = "/BatchDelete", method = RequestMethod.POST)
    public void BatchDelete(@RequestBody IdsInput input)
    {
        InventoryRuningRecordService.BatchDelete(input);
    }
    // 在 InventoryRuningRecordController 类中
    @RequestMapping(value = "/Export", method = RequestMethod.GET, produces = "application/octet-stream")
    public void Export(@RequestParam String query, HttpServletResponse response) throws IOException {
        InventoryRuningRecordService.Export(query, response);
    }


}
