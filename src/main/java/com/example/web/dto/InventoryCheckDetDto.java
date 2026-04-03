package com.example.web.dto;
import com.example.web.enums.*;
import com.example.web.entity.InventoryCheckDet;
import com.example.web.tools.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.web.entity.*;
import org.apache.commons.beanutils.BeanUtils;
import lombok.Data;

/**
 * 盘点明细类
 */
@Data
public class InventoryCheckDetDto extends BaseDto
{

    
     
    /**
     * 盘点单
     */ 
    @JsonProperty("InventoryCheckId")
    private Integer InventoryCheckId;          
    
     
    /**
     * 库位
     */ 
    @JsonProperty("WarehouseBinId")
    private Integer WarehouseBinId;          
    
     
    /**
     * 仓库
     */ 
    @JsonProperty("WarehouseId")
    private Integer WarehouseId;          
    
     
    /**
     * 商品
     */ 
    @JsonProperty("CargoId")
    private Integer CargoId;          
    
     
    /**
     * 数量
     */ 
    @JsonProperty("Qty")
    private Double Qty;      

     @JsonProperty("CargoDto") 
    private CargoDto CargoDto;                        
   
     @JsonProperty("WarehouseBinDto") 
    private WarehouseBinDto WarehouseBinDto;                        
   
     @JsonProperty("InventoryCheckDto") 
    private InventoryCheckDto InventoryCheckDto;                        
   
     @JsonProperty("WarehouseDto") 
    private WarehouseDto WarehouseDto;                        
   
 	 /**
     * 把盘点明细传输模型转换成盘点明细实体
     */
    public InventoryCheckDet MapToEntity(){
        InventoryCheckDet InventoryCheckDet= new InventoryCheckDet();
        try {
         BeanUtils.copyProperties(InventoryCheckDet,this);
          }
        catch (Exception e) {
         }
        return InventoryCheckDet;
    }

}
