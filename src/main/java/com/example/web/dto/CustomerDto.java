package com.example.web.dto;
import com.example.web.enums.*;
import com.example.web.entity.Customer;
import com.example.web.tools.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.web.entity.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.apache.commons.beanutils.BeanUtils;
import lombok.Data;

/**
 * 货主类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDto extends BaseDto
{

    
     
    /**
     * 货主名称
     */ 
    @JsonProperty("OwnerName")
    private String OwnerName;
    
     
    /**
     * 联系人
     */ 
    @JsonProperty("ContactPerson")
    private String ContactPerson;
    
     
    /**
     * 联系电话
     */ 
    @JsonProperty("Phone")
    private String Phone;
    
     
    /**
     * 电子邮箱
     */ 
    @JsonProperty("Email")
    private String Email;
    
     
    /**
     * 地址
     */ 
    @JsonProperty("Address")
    private String Address;
    
     
    /**
     * 仓库
     */ 
    @JsonProperty("WarehouseId")
    private Integer WarehouseId;          

     @JsonProperty("WarehouseDto") 
    private WarehouseDto WarehouseDto;                        
   
 	 /**
     * 把货主传输模型转换成货主实体
     */
    public Customer MapToEntity(){
        Customer Customer= new Customer();
        try {
         BeanUtils.copyProperties(Customer,this);
          }
        catch (Exception e) {
         }
        return Customer;
    }

}
