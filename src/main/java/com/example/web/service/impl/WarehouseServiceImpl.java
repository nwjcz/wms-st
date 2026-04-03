package com.example.web.service.impl;

import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.example.web.SysConst;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.web.dto.WarehouseDto;
import com.example.web.dto.query.WarehousePagedInput;
import com.example.web.entity.Warehouse;
import com.example.web.mapper.AppUserMapper;
import com.example.web.mapper.WarehouseMapper;
import com.example.web.service.WarehouseService;
import com.example.web.tools.Extension;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;

import lombok.SneakyThrows;
import org.springframework.util.DigestUtils;

/**
 * 仓库功能实现类
 */
@Service
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse> implements WarehouseService {

  /**
   * 操作数据库AppUser表mapper对象
   */
  @Autowired
  private AppUserMapper AppUserMapper;
  /**
   * 操作数据库的Warehouse表mapper对象
   */
  @Autowired
  private WarehouseMapper WarehouseMapper;
  @Autowired
  private RedisService redisService;

  /**
   * 构建表查询sql
   */
  private LambdaQueryWrapper<Warehouse> BuilderQuery(WarehousePagedInput input) {
    // 声明一个支持仓库查询的(拉姆达)表达式
    LambdaQueryWrapper<Warehouse> queryWrapper = Wrappers.<Warehouse>lambdaQuery()
        .eq(input.getId() != null && input.getId() != 0, Warehouse::getId, input.getId())
        .eq(input.getCreatorId() != null, Warehouse::getCreatorId, input.getCreatorId());
    // 如果前端搜索传入查询条件则拼接查询条件
    if (Extension.isNotNullOrEmpty(input.getName())) {
      queryWrapper = queryWrapper.like(Warehouse::getName, input.getName());
    }
    if (Extension.isNotNullOrEmpty(input.getAddress())) {
      queryWrapper = queryWrapper.like(Warehouse::getAddress, input.getAddress());
    }
    if (Extension.isNotNullOrEmpty(input.getCity())) {
      queryWrapper = queryWrapper.like(Warehouse::getCity, input.getCity());
    }
    if (Extension.isNotNullOrEmpty(input.getCountry())) {
      queryWrapper = queryWrapper.like(Warehouse::getCountry, input.getCountry());
    }
    if (Extension.isNotNullOrEmpty(input.getContactPerson())) {
      queryWrapper = queryWrapper.like(Warehouse::getContactPerson, input.getContactPerson());
    }
    if (Extension.isNotNullOrEmpty(input.getType())) {
      queryWrapper = queryWrapper.like(Warehouse::getType, input.getType());
    }
    if (Extension.isNotNullOrEmpty(input.getEnvironmentalConditions())) {
      queryWrapper = queryWrapper.like(Warehouse::getEnvironmentalConditions, input.getEnvironmentalConditions());
    }
    if (Extension.isNotNullOrEmpty(input.getPhone())) {
      queryWrapper = queryWrapper.like(Warehouse::getPhone, input.getPhone());
    }
    return queryWrapper;
  }

  /**
   * 处理仓库对于的外键数据
   */
  private WarehouseDto DispatchItem(WarehouseDto item) throws InvocationTargetException, IllegalAccessException {
    return item;
  }

  /**
   * 仓库分页查询
   */
  @SneakyThrows
  @Override
  public PagedResult<WarehouseDto> List(WarehousePagedInput input) {
    //生成缓存键
    String pageCacheKey = generatePageCacheKey(input);
    //优先从缓存获取数据
    Object cacheObj = redisService.getValue(pageCacheKey);
    if (cacheObj instanceof PagedResult) {
      PagedResult<WarehouseDto> cacheResult = (PagedResult<WarehouseDto>) cacheObj;
      return cacheResult;
    }
    // 缓存未命中，构建where条件+排序
    LambdaQueryWrapper<Warehouse> queryWrapper = BuilderQuery(input);

    // 按创建时间从大到小排序 最新的显示在最前面
    queryWrapper = queryWrapper.orderByDesc(Warehouse::getCreationTime);
    // 构建一个分页查询的model
    Page<Warehouse> page = new Page<>(input.getPage(), input.getLimit());
    // 从数据库进行分页查询获取仓库数据
    IPage<Warehouse> pageRecords = WarehouseMapper.selectPage(page, queryWrapper);
    // 获取所有满足条件的数据行数
    Long totalCount = WarehouseMapper.selectCount(queryWrapper);
    // 把Warehouse实体转换成Warehouse传输模型
    List<WarehouseDto> items = Extension.copyBeanList(pageRecords.getRecords(), WarehouseDto.class);

    for (WarehouseDto item : items) {
      DispatchItem(item);
    }
    // 4. 同步结果到缓存（设置过期时间）
    PagedResult<WarehouseDto> result = PagedResult.GetInstance(items, totalCount);
    redisService.setValue(pageCacheKey, result, SysConst.WAREHOUSE_CACHE_EXPIRE);

    return result;

  }

  /**
   * 单个仓库查询
   */
  @SneakyThrows
  @Override
  public WarehouseDto Get(WarehousePagedInput input) {
    if (input.getId() == null) {
      return new WarehouseDto();
    }
    //生成缓存键
    String idCacheKey = SysConst.WAREHOUSE_ID_KEY+(input.getId());
    //优先从缓存获取数据
    Object cacheObj = redisService.getValue(idCacheKey);
    if(cacheObj instanceof Warehouse){
      Warehouse warehouse=(Warehouse) cacheObj;
      return warehouse.MapToDto();
    }
    //缓存未命中
    Warehouse entity = WarehouseMapper.selectById(input.getId());
    // 4. 同步到缓存
    redisService.setValue(idCacheKey, entity, SysConst.WAREHOUSE_CACHE_EXPIRE);
    WarehouseDto dto = entity.MapToDto();
    dispatchItem(dto);
    return dto;
  }

  /**
   * 仓库创建或者修改
   */
  @SneakyThrows
  @Override
  public WarehouseDto CreateOrEdit(WarehouseDto input) {
    // 声明一个仓库实体
    Warehouse warehouse = input.MapToEntity();
    //判断是修改还是新增
    boolean isUpdate = warehouse.getId() != null; // 判断是新增还是修改
    // 调用数据库的增加或者修改方法
    saveOrUpdate(warehouse);
    // 2. 清缓存（避免脏数据）
    if (isUpdate) {
      // 修改：删除该仓库的ID缓存 + 所有分页缓存（分页结果可能包含该仓库）
      redisService.deleteValue(SysConst.WAREHOUSE_ID_KEY + warehouse.getId());
      redisService.deleteKeys(SysConst.WAREHOUSE_PAGE_KEY + "*"); // 模糊删除分页缓存
    } else {
      // 新增：删除所有分页缓存（新增会影响分页结果）
      redisService.deleteKeys(SysConst.WAREHOUSE_PAGE_KEY + "*");
    }

    // 3. 返回结果
    return warehouse.MapToDto();
  }

  /**
   * 仓库删除
   */
  @Override
  public void Delete(IdInput input) {
    // 1. 先查数据库（确保存在）
    Warehouse entity = WarehouseMapper.selectById(input.getId());
    if (entity == null) {
      return;
    }

    // 2. 删除数据库记录
    WarehouseMapper.deleteById(entity);

    // 3. 清缓存
    redisService.deleteValue(SysConst.WAREHOUSE_ID_KEY + input.getId());
    redisService.deleteKeys(SysConst.WAREHOUSE_PAGE_KEY + "*"); // 清分页缓存
  }

  /**
   * 仓库批量删除
   */
  @Override
  public void BatchDelete(IdsInput input) {
    for (Integer id : input.getIds()) {
      IdInput idInput = new IdInput();
      idInput.setId(id);
      Delete(idInput);
    }
  }
  /**
   * 生成分页查询的缓存键（根据查询条件哈希，确保唯一）
   */
  private String generatePageCacheKey(WarehousePagedInput input) {
    // 将查询条件转为字符串后哈希，避免键过长
    String conditionStr = input.toString() + input.getPage() + ":" + input.getLimit();
    String conditionHash = DigestUtils.md5DigestAsHex(conditionStr.getBytes(StandardCharsets.UTF_8));
    return SysConst.WAREHOUSE_PAGE_KEY + conditionHash;
  }
  /**
   * 处理外键数据（复用）
   */
  private WarehouseDto dispatchItem(WarehouseDto item) throws InvocationTargetException, IllegalAccessException {
    return item;
  }
}
