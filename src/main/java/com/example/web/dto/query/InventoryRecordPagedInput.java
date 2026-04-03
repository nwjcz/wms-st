package com.example.web.dto.query;

import com.example.web.tools.dto.PagedInput;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * InventoryRecord查询模型
 */
@NoArgsConstructor
@Data
public class InventoryRecordPagedInput extends PagedInput {
    
    /**
     * Id主键
     */
    @JsonProperty("Id")
    private Integer Id;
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

}
