package com.example.web.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.web.entity.*;
import com.example.web.entity.StockIn;
import org.apache.ibatis.annotations.Mapper;

/**
 * 入库单表对应的Mapper
 */
@Mapper
public interface StockInMapper  extends BaseMapper<StockIn> {

}
