package com.example.web.dto;
import com.example.web.enums.*;
import com.example.web.entity.InventoryRuningRecord;
import com.example.web.tools.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.web.entity.*;
import org.apache.commons.beanutils.BeanUtils;
import lombok.Data;

/**
 * 库存流水记录类
 */
@Data
public class InventoryRuningRecordDto extends BaseDto
{

    
     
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
     * 货主
     */ 
    @JsonProperty("CustomerId")
    private Integer CustomerId;


    /**
     * 库位
     */
    @JsonProperty("WarehouseBinId")
    private Integer WarehouseBinId;

    /**
     * 库位
     */
    @JsonProperty("WarehouseBinDto")
    private WarehouseBinDto WarehouseBinDto;

    /**
     * 类型
     */ 
    @JsonProperty("Type")
    private String Type;
    
     
    /**
     * 关联单号
     */ 
    @JsonProperty("RelativeNo")
    private String RelativeNo;
    
     
    /**
     * 变动数量
     */ 
    @JsonProperty("Qty")
    private Double Qty;      

     @JsonProperty("WarehouseDto") 
    private WarehouseDto WarehouseDto;                        
   
     @JsonProperty("CargoDto") 
    private CargoDto CargoDto;                        
   
     @JsonProperty("CustomerDto") 
    private CustomerDto CustomerDto;                        
   
 	 /**
     * 把库存流水记录传输模型转换成库存流水记录实体
     */
    public InventoryRuningRecord MapToEntity(){
        InventoryRuningRecord InventoryRuningRecord= new InventoryRuningRecord();
        try {
         BeanUtils.copyProperties(InventoryRuningRecord,this);
          }
        catch (Exception e) {
         }
        return InventoryRuningRecord;
    }

}
