package com.example.web.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.web.dto.*;
import com.example.web.dto.query.*;
import com.example.web.entity.*;
import com.example.web.tools.dto.*;
import com.example.web.enums.*;

import com.example.web.dto.StockOutDetDto;
import com.example.web.dto.query.StockOutDetPagedInput;
import com.example.web.entity.StockOutDet;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;

/**
 * 出库明细功能的Service接口的定义清单
 */
public interface StockOutDetService extends IService<StockOutDet> {

    /**
     * 出库明细的分页查询方法接口定义
     */
    public PagedResult<StockOutDetDto> List(StockOutDetPagedInput input) ;
    /**
     * 出库明细的新增或者修改方法接口定义
     */
    public StockOutDetDto CreateOrEdit(StockOutDetDto input);

     /**
     * 获取出库明细信息
     */
    public StockOutDetDto Get(StockOutDetPagedInput input);
 	 /**
     * 出库明细删除
     */
    public void Delete(IdInput input);

    /**
     * 出库明细批量删除
     */
    public void BatchDelete(IdsInput input);
  

}
