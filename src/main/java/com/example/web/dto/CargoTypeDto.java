package com.example.web.dto;
import com.example.web.enums.*;
import com.example.web.entity.CargoType;
import com.example.web.tools.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.web.entity.*;
import org.apache.commons.beanutils.BeanUtils;
import lombok.Data;

/**
 * 商品分类类
 */
@Data
public class CargoTypeDto extends BaseDto
{

    
     
    /**
     * 名称
     */ 
    @JsonProperty("Name")
    private String Name;
    
     
    /**
     * 仓库
     */ 
    @JsonProperty("WarehouseId")
    private Integer WarehouseId;          

     @JsonProperty("WarehouseDto") 
    private WarehouseDto WarehouseDto;                        
   
 	 /**
     * 把商品分类传输模型转换成商品分类实体
     */
    public CargoType MapToEntity(){
        CargoType CargoType= new CargoType();
        try {
         BeanUtils.copyProperties(CargoType,this);
          }
        catch (Exception e) {
         }
        return CargoType;
    }

}
