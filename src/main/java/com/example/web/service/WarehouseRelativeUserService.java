package com.example.web.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.web.dto.*;
import com.example.web.dto.query.*;
import com.example.web.entity.*;
import com.example.web.tools.dto.*;
import com.example.web.enums.*;

import com.example.web.dto.WarehouseRelativeUserDto;
import com.example.web.dto.query.WarehouseRelativeUserPagedInput;
import com.example.web.entity.WarehouseRelativeUser;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;

/**
 * 仓库用户功能的Service接口的定义清单
 */
public interface  WarehouseRelativeUserService extends IService<WarehouseRelativeUser> {

    /**
     * 仓库用户的分页查询方法接口定义
     */
    public PagedResult<WarehouseRelativeUserDto> List(WarehouseRelativeUserPagedInput input) ;
    /**
     * 仓库用户的新增或者修改方法接口定义
     */
    public WarehouseRelativeUserDto CreateOrEdit(WarehouseRelativeUserDto input);

     /**
     * 获取仓库用户信息
     */
    public WarehouseRelativeUserDto Get(WarehouseRelativeUserPagedInput input);
 	 /**
     * 仓库用户删除
     */
    public void Delete(IdInput input);

    /**
     * 仓库用户批量删除
     */
    public void BatchDelete(IdsInput input);
  

}
