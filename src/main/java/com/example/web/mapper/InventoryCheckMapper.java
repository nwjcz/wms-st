package com.example.web.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.web.entity.*;
import com.example.web.entity.InventoryCheck;
import org.apache.ibatis.annotations.Mapper;

/**
 * 盘点单表对应的Mapper
 */
@Mapper
public interface InventoryCheckMapper  extends BaseMapper<InventoryCheck> {

}
