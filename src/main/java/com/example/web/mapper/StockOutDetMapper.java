package com.example.web.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.web.entity.*;
import com.example.web.entity.StockOutDet;
import org.apache.ibatis.annotations.Mapper;

/**
 * 出库明细表对应的Mapper
 */
@Mapper
public interface StockOutDetMapper  extends BaseMapper<StockOutDet> {

}
