package com.example.web.service.impl;

import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

import com.example.web.SysConst;
import com.example.web.tools.RedisDistributedLock;
import com.example.web.tools.Uuid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.web.dto.WarehouseBinDto;
import com.example.web.dto.query.WarehouseBinPagedInput;
import com.example.web.entity.Warehouse;
import com.example.web.entity.WarehouseBin;
import com.example.web.mapper.AppUserMapper;
import com.example.web.mapper.WarehouseBinMapper;
import com.example.web.mapper.WarehouseMapper;
import com.example.web.service.WarehouseBinService;
import com.example.web.tools.Extension;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;
import com.example.web.tools.exception.CustomException;
import lombok.extern.slf4j.Slf4j;
import lombok.SneakyThrows;
import org.springframework.util.DigestUtils;

/**
 * 库位功能实现类
 */
@Slf4j
@Service
public class WarehouseBinServiceImpl extends ServiceImpl<WarehouseBinMapper, WarehouseBin>
        implements WarehouseBinService {

    /**
     * 操作数据库AppUser表mapper对象
     */
    @Autowired
    private AppUserMapper AppUserMapper;
    /**
     * 操作数据库的WarehouseBin表mapper对象
     */
    @Autowired
    private WarehouseBinMapper WarehouseBinMapper;
    @Autowired
    private WarehouseMapper WarehouseMapper;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RedisDistributedLock redisDistributedLock;

    /**
     * 构建表查询sql
     */
    private LambdaQueryWrapper<WarehouseBin> BuilderQuery(WarehouseBinPagedInput input) {
        // 声明一个支持库位查询的(拉姆达)表达式
        LambdaQueryWrapper<WarehouseBin> queryWrapper = Wrappers.<WarehouseBin>lambdaQuery()
                .eq(input.getId() != null && input.getId() != 0, WarehouseBin::getId, input.getId())
                .eq(input.getCreatorId() != null, WarehouseBin::getCreatorId, input.getCreatorId());
        // 如果前端搜索传入查询条件则拼接查询条件
        if (Extension.isNotNullOrEmpty(input.getBinCode())) {
            queryWrapper = queryWrapper.like(WarehouseBin::getBinCode, input.getBinCode());
        }
        if (Extension.isNotNullOrEmpty(input.getType())) {
            queryWrapper = queryWrapper.like(WarehouseBin::getType, input.getType());
        }
        if (Extension.isNotNullOrEmpty(input.getLevel())) {
            queryWrapper = queryWrapper.like(WarehouseBin::getLevel, input.getLevel());
        }

        if (input.getWarehouseId() != null) {
            queryWrapper = queryWrapper.eq(WarehouseBin::getWarehouseId, input.getWarehouseId());
        }
        return queryWrapper;
    }
    /*
    * 生成分页缓存*/
    private String generatePageCacheKey(WarehouseBinPagedInput input) {
        String conditionStr = input.toString() + input.getPage() + ":" + input.getLimit();
        String conditionHash = DigestUtils.md5DigestAsHex(conditionStr.getBytes(StandardCharsets.UTF_8));
        return SysConst.WAREHOUSE_BIN_PAGE_KEY + conditionHash;
    }
    /**
     * 处理外键数据（复用）
     */
    private WarehouseBinDto dispatchItem(WarehouseBinDto item) throws InvocationTargetException, IllegalAccessException {
        Warehouse warehouseEntity = WarehouseMapper.selectById(item.getWarehouseId());
        if (warehouseEntity != null) {
            item.setWarehouseDto(warehouseEntity.MapToDto());
        }
        return item;
    }
    /**
     * 处理库位对于的外键数据
     */
    private WarehouseBinDto DispatchItem(WarehouseBinDto item)
            throws InvocationTargetException, IllegalAccessException {

        // 查询出关联的Warehouse表信息
        Warehouse WarehouseEntity = WarehouseMapper.selectById(item.getWarehouseId());
        if (WarehouseEntity != null) {
            item.setWarehouseDto(WarehouseEntity.MapToDto());
        }

        return item;
    }

    /**
     * 库位分页查询
     */
    @SneakyThrows
    @Override
    public PagedResult<WarehouseBinDto> List(WarehouseBinPagedInput input) {
        // 1. 生成缓存键
        String pageCacheKey = generatePageCacheKey(input);
        System.out.println("库位分页缓存键：" + pageCacheKey);

        // 2. 优先读缓存
        Object cacheObj = redisService.getValue(pageCacheKey);
        if (cacheObj instanceof PagedResult) {
            System.out.println("从缓存命中库位分页数据");
            return (PagedResult<WarehouseBinDto>) cacheObj;
        }

        // 3. 查数据库
        LambdaQueryWrapper<WarehouseBin> queryWrapper = BuilderQuery(input)
                .orderByDesc(WarehouseBin::getCreationTime);
        Page<WarehouseBin> page = new Page<>(input.getPage(), input.getLimit());
        IPage<WarehouseBin> pageRecords = WarehouseBinMapper.selectPage(page, queryWrapper);
        Long totalCount = WarehouseBinMapper.selectCount(queryWrapper);
        List<WarehouseBinDto> items = Extension.copyBeanList(pageRecords.getRecords(), WarehouseBinDto.class);

        for (WarehouseBinDto item : items) {
            dispatchItem(item);
        }

        // 4. 存入缓存
        PagedResult<WarehouseBinDto> result = PagedResult.GetInstance(items, totalCount);
        try {
            redisService.setValue(pageCacheKey, result, SysConst.WAREHOUSE_BIN_CACHE_EXPIRE);
            System.out.println("库位分页数据成功存入缓存");
        } catch (Exception e) {
            System.err.println("库位分页缓存存储失败：" + e.getMessage());
            e.printStackTrace();
        }

        return result;

    }

    /**
     * 单个库位查询
     */
    @SneakyThrows
    @Override
    public WarehouseBinDto Get(WarehouseBinPagedInput input) {
        if (input.getId() == null) {
            return new WarehouseBinDto();
        }

        // 1. 生成缓存键（按ID）
        String idCacheKey = SysConst.WAREHOUSE_BIN_ID_KEY + input.getId();

        // 2. 优先读缓存（之前缺失的步骤）
        Object cacheObj = redisService.getValue(idCacheKey);
        if (cacheObj instanceof WarehouseBin) {
            WarehouseBin cacheBin = (WarehouseBin) cacheObj;
            WarehouseBinDto dto = cacheBin.MapToDto();
            dispatchItem(dto);
            return dto;
        }

        // 3. 缓存未命中，查数据库
        WarehouseBin entity = WarehouseBinMapper.selectById(input.getId());
        if (entity == null) {
            return new WarehouseBinDto();
        }

        // 4. 修复：将数据库结果存入缓存（之前缺失的步骤）
        redisService.setValue(idCacheKey, entity, SysConst.WAREHOUSE_BIN_CACHE_EXPIRE);

        WarehouseBinDto dto = entity.MapToDto();
        dispatchItem(dto);
        return dto;
    }

    /**
     * 库位创建或者修改（加入分布式锁防止并发冲突）
     */
    @SneakyThrows
    @Override
    public WarehouseBinDto CreateOrEdit(WarehouseBinDto input) {
        // 生成分布式锁的唯一标识（基于库位编码，确保同一编码并发操作互斥）
        String lockKey = "lock:warehouse_bin:code:" + input.getBinCode();
        String requestId = Uuid.generate(); // 生成请求唯一ID
        boolean isUpdate = input.getId() != null; // 判断是修改还是新增

        try {
            // 1. 获取分布式锁（5秒自动过期，防止死锁）
            boolean locked = redisDistributedLock.tryLock(lockKey, requestId, 5, TimeUnit.SECONDS);
            if (!locked) {
                throw new CustomException("操作过于频繁，请稍后再试");
            }

            // 2. 双重校验：获取锁后再次检查编码唯一性（核心防并发逻辑）
            Long sameBinCount = WarehouseBinMapper.selectCount(
                    Wrappers.<WarehouseBin>lambdaQuery()
                            .ne(isUpdate, WarehouseBin::getId, input.getId()) // 修改时排除自身
                            .eq(WarehouseBin::getBinCode, input.getBinCode())
            );
            if (sameBinCount > 0) {
                throw new CustomException("库位编码已存在");
            }

            // 3. 执行创建/修改逻辑
            WarehouseBin warehouseBin = input.MapToEntity();
            saveOrUpdate(warehouseBin);

            // 4. 清除相关缓存（保持数据一致性）
            if (isUpdate) {
                // 修改：删除该库位ID缓存 + 所有分页缓存
                redisService.deleteValue(SysConst.WAREHOUSE_BIN_ID_KEY + warehouseBin.getId());
                redisService.deleteKeys(SysConst.WAREHOUSE_BIN_PAGE_KEY + "*");
            } else {
                // 新增：删除所有分页缓存（避免分页结果未更新）
                redisService.deleteKeys(SysConst.WAREHOUSE_BIN_PAGE_KEY + "*");
            }

            return warehouseBin.MapToDto();

        } finally {
            // 5. 无论成功失败，最终释放锁（防止锁泄漏）
            boolean unlocked = redisDistributedLock.unlock(lockKey, requestId);
            if (!unlocked) {
                log.warn("释放库位操作锁失败，lockKey={}, requestId={}", lockKey, requestId);
            }
        }
    }


    /**
     * 库位删除
     */
    @Override
    public void Delete(IdInput input) {
        WarehouseBin entity = WarehouseBinMapper.selectById(input.getId());
        if (entity == null) {
            return;
        }

        // 1. 删除数据库
        WarehouseBinMapper.deleteById(entity);

        // 2. 清缓存
        redisService.deleteValue(SysConst.WAREHOUSE_BIN_ID_KEY + input.getId());
        redisService.deleteKeys(SysConst.WAREHOUSE_BIN_PAGE_KEY + "*");
    }

    /**
     * 库位批量删除
     */
    @Override
    public void BatchDelete(IdsInput input) {
        for (Integer id : input.getIds()) {
            IdInput idInput = new IdInput();
            idInput.setId(id);
            Delete(idInput);
        }
    }
}
