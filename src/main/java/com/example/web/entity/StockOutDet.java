package com.example.web.entity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.web.dto.StockOutDetDto;
import lombok.Data;
import org.apache.commons.beanutils.BeanUtils;
import com.example.web.dto.*;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
/**
 * 出库明细表
 */
@Data
@TableName("`StockOutDet`")
public class StockOutDet extends BaseEntity {

      
    /**
     * 出库单
     */  
    @JsonProperty("StockOutId")
    @TableField(value="StockOutId",updateStrategy = FieldStrategy.IGNORED)
    private Integer StockOutId;          
      
    /**
     * 商品
     */  
    @JsonProperty("CargoId")
    @TableField(value="CargoId",updateStrategy = FieldStrategy.IGNORED)
    private Integer CargoId;          
      
    /**
     * 仓库
     */  
    @JsonProperty("WarehouseId")
    @TableField(value="WarehouseId",updateStrategy = FieldStrategy.IGNORED)
    private Integer WarehouseId;          
      
    /**
     * 数量
     */  
    @JsonProperty("Qty")
    @TableField(value="Qty",updateStrategy = FieldStrategy.IGNORED)
    private Double Qty;      
      
    /**
     * 库位
     */  
    @JsonProperty("WarehouseBinId")
    @TableField(value="WarehouseBinId",updateStrategy = FieldStrategy.IGNORED)
    private Integer WarehouseBinId;          
  
    /**
     * 把出库明细实体转换成出库明细传输模型
     */
    public StockOutDetDto MapToDto() {
        StockOutDetDto StockOutDetDto = new StockOutDetDto();
         try {
        BeanUtils.copyProperties(StockOutDetDto,this);
          }
        catch (Exception e) {}
        return StockOutDetDto;
    }

}
