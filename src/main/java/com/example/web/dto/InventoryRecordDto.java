package com.example.web.dto;
import com.example.web.enums.*;
import com.example.web.entity.InventoryRecord;
import com.example.web.tools.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.web.entity.*;
import org.apache.commons.beanutils.BeanUtils;
import lombok.Data;

/**
 * 库存记录类
 */
@Data
public class InventoryRecordDto extends BaseDto
{

    
     
    /**
     * 仓库
     */ 
    @JsonProperty("WarehouseId")
    private Integer WarehouseId;          
    
     
    /**
     * 货主
     */ 
    @JsonProperty("CustomerId")
    private Integer CustomerId;          
    
     
    /**
     * 商品
     */ 
    @JsonProperty("CargoId")
    private Integer CargoId;          
    
     
    /**
     * 库位
     */ 
    @JsonProperty("WarehouseBinId")
    private Integer WarehouseBinId;          
    
     
    /**
     * 库存数量
     */ 
    @JsonProperty("StockQty")
    private Double StockQty;      

     @JsonProperty("WarehouseBinDto") 
    private WarehouseBinDto WarehouseBinDto;                        
   
     @JsonProperty("WarehouseDto") 
    private WarehouseDto WarehouseDto;                        
   
     @JsonProperty("CustomerDto") 
    private CustomerDto CustomerDto;                        
   
     @JsonProperty("CargoDto") 
    private CargoDto CargoDto;                        
   
 	 /**
     * 把库存记录传输模型转换成库存记录实体
     */
    public InventoryRecord MapToEntity(){
        InventoryRecord InventoryRecord= new InventoryRecord();
        try {
         BeanUtils.copyProperties(InventoryRecord,this);
          }
        catch (Exception e) {
         }
        return InventoryRecord;
    }

}
