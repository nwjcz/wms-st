package com.example.web.dto;
import com.example.web.enums.*;
import com.example.web.entity.Warehouse;
import com.example.web.tools.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.web.entity.*;
import org.apache.commons.beanutils.BeanUtils;
import lombok.Data;

/**
 * 仓库类
 */
@Data
public class WarehouseDto extends BaseDto
{

    
     
    /**
     * 仓库名称
     */ 
    @JsonProperty("Name")
    private String Name;
    
     
    /**
     * 地址
     */ 
    @JsonProperty("Address")
    private String Address;
    
     
    /**
     * 城市
     */ 
    @JsonProperty("City")
    private String City;
    
     
    /**
     * 国家
     */ 
    @JsonProperty("Country")
    private String Country;
    
     
    /**
     * 联系人
     */ 
    @JsonProperty("ContactPerson")
    private String ContactPerson;
    
     
    /**
     * 面积
     */ 
    @JsonProperty("Area")
    private Double Area;      
    
     
    /**
     * 仓库类型
     */ 
    @JsonProperty("Type")
    private String Type;
    
     
    /**
     * 环境条件
     */ 
    @JsonProperty("EnvironmentalConditions")
    private String EnvironmentalConditions;
    
     
    /**
     * 联系电话
     */ 
    @JsonProperty("Phone")
    private String Phone;

 	 /**
     * 把仓库传输模型转换成仓库实体
     */
    public Warehouse MapToEntity(){
        Warehouse Warehouse= new Warehouse();
        try {
         BeanUtils.copyProperties(Warehouse,this);
          }
        catch (Exception e) {
         }
        return Warehouse;
    }

}
