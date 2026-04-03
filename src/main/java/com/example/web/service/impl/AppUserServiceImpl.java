package com.example.web.service.impl;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.web.enums.AccountStatusEnum;
import com.example.web.tools.AliyunOSSOperator;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.web.SysConst;
import com.example.web.dto.AppUserDto;
import com.example.web.dto.query.AppUserPagedInput;
import com.example.web.entity.AppUser;
import com.example.web.entity.WarehouseRelativeUser;
import com.example.web.enums.RoleTypeEnum;
import com.example.web.mapper.AppUserMapper;
import com.example.web.mapper.WarehouseRelativeUserMapper;
import com.example.web.service.AppUserService;
import com.example.web.tools.Extension;
import com.example.web.tools.JWTUtils;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;
import com.example.web.tools.exception.CustomException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;

/**
 * 用户功能实现类
 */
@Service
public class AppUserServiceImpl extends ServiceImpl<AppUserMapper, AppUser> implements AppUserService {

    /**
     * 操作数据库的用户表mapper对象
     */
    @Autowired
    private AppUserMapper AppUserMapper;
    /**
     * 操作数据库的WarehouseRelativeUser表mapper对象
     */
    @Autowired
    private WarehouseRelativeUserMapper WarehouseRelativeUserMapper;
    @Autowired
    private RedisService redisService;
    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;
    @Autowired
    private AppUserMapper appUserMapper;

    @Override
    public PagedResult<AppUserDto> List(AppUserPagedInput input) {
        // 声明一个支持用户查询的(拉姆达)表达式
        LambdaQueryWrapper<AppUser> queryWrapper = Wrappers.<AppUser>lambdaQuery()
                .eq(input.getId() != null && input.getId() != 0, AppUser::getId, input.getId())
                .eq(input.getCreatorId() != null, AppUser::getCreatorId, input.getCreatorId());

        // 如果前端搜索传入Name不为空,则进行精确查询
        if (Extension.isNotNullOrEmpty(input.getName())) {
            queryWrapper = queryWrapper.eq(AppUser::getName, input.getName());
        }

        // 如果前端搜索传入Email不为空,则进行精确查询
        if (Extension.isNotNullOrEmpty(input.getEmail())) {
            queryWrapper = queryWrapper.eq(AppUser::getEmail, input.getEmail());
        }

        // 如果前端搜索传入getPhoneNumber不为空,则进行精确查询
        if (Extension.isNotNullOrEmpty(input.getPhoneNumber())) {
            queryWrapper = queryWrapper.eq(AppUser::getPhoneNumber, input.getPhoneNumber());
        }

        // 如果前端搜索传入getRoleType不为空,则进行精确查询
        if (input.getRoleType() != null) {
            queryWrapper = queryWrapper.eq(AppUser::getRoleType, input.getRoleType());
        }
        // 按创建时间从大到小排序 最新的显示在最前面
        queryWrapper = queryWrapper.orderByDesc(AppUser::getCreationTime);
        // 构建一个分页查询的model
        Page<AppUser> page = new Page<>(input.getPage(), input.getLimit());

        // 从数据库进行分页查询获取用户数据
        IPage<AppUser> pageRecords = AppUserMapper.selectPage(page, queryWrapper);

        // 获取所有满足条件的数据行数
        Long totalCount = AppUserMapper.selectCount(queryWrapper);

        // 把用户实体转换成用户传输模型
        List<AppUserDto> items = Extension.copyBeanList(pageRecords.getRecords(), AppUserDto.class);

        // 返回一个分页结构给前端
        return PagedResult.GetInstance(items, totalCount);
    }

    /**
     * 用户创建或者修改
     */
    @SneakyThrows
    @Override
    public AppUserDto CreateOrEdit(AppUserDto input) {

        if (Extension.isNullOrEmpty(input.getUserName())) {
            throw new CustomException("用户名不能为空");
        }

        AppUser appUser = input.MapToEntity();
        // 调用数据库的增加或者修改方法
        saveOrUpdate(appUser);
        // 把传输模型返回给前端
        return appUser.MapToDto();
    }

    /**
     * 用户删除
     */
    @Override
    public void Delete(IdInput input) {
        AppUser entity = AppUserMapper.selectById(input.getId());
        AppUserMapper.deleteById(entity);
        if(entity!=null){
            redisService.deleteValue(SysConst.APP_USER_ID_KEY+entity.getId());
            redisService.deleteValue(SysConst.APP_USER_USERNAME_KEY+entity.getUserName());
        }
    }

    /**
     * 用户批量删除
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
     * 用户单个查询
     */
    @Override
    public AppUserDto Get(AppUserPagedInput input) {
        if (input.getId() == null) {
            return new AppUserDto();
        }
        return List(input).getItems().stream().findFirst().orElse(new AppUserDto());
    }

    /**
     * 登录
     */
    public String SignIn(AppUserDto input) {
        AppUser currentUser = null;

        // 新增：校验角色类型必须传入
        if (input.getRoleType() == null) {
            throw new CustomException("请选择登录身份（管理员/员工）");
        }

        // 1. 优先从缓存中按用户名查询
        String usernameKey = SysConst.APP_USER_USERNAME_KEY + input.getUserName();
        Object cacheObj = redisService.getValue(usernameKey);
        if (cacheObj instanceof AppUser) {
            currentUser = (AppUser) cacheObj;
            // 缓存中检查角色是否匹配
            if (currentUser.getRoleType() != input.getRoleType()) {
                throw new CustomException("身份选择错误，请选择正确的登录身份");
            }
            if(currentUser.getAccountStatus()==AccountStatusEnum.FROZEN.getIndex()){
                //发现缓存状态异常，删除缓存
                redisService.deleteValue(usernameKey);
                redisService.deleteValue(SysConst.APP_USER_ID_KEY + currentUser.getId());
                currentUser=null;
            }
        }

        // 2. 缓存未命中，查询数据库
        if (currentUser == null) {
            // 构建查询条件（强制校验角色）
            LambdaQueryWrapper<AppUser> queryWrapper = Wrappers.<AppUser>lambdaQuery()
                    .eq(Extension.isNotNullOrEmpty(input.getUserName()), AppUser::getUserName, input.getUserName())
                    .eq(Extension.isNotNullOrEmpty(input.getPassword()), AppUser::getPassword, input.getPassword())
                    .eq(AppUser::getRoleType, input.getRoleType()); // 强制校验角色

            // 执行查询
            List<AppUser> items = AppUserMapper.selectList(queryWrapper);
            if (items.isEmpty()) {
                // 先检查该账号是否存在（用于区分账号密码错误和角色错误）
                LambdaQueryWrapper<AppUser> checkUserWrapper = Wrappers.<AppUser>lambdaQuery()
                        .eq(AppUser::getUserName, input.getUserName());
                AppUser existUser = AppUserMapper.selectOne(checkUserWrapper);

                if (existUser != null) {
                    // 账号存在但角色不匹配
                    throw new CustomException("身份选择错误，请选择正确的登录身份");
                } else {
                    // 账号不存在或密码错误
                    throw new CustomException("账号或密码错误");
                }
            }
            currentUser = items.get(0);

            // 3. 将数据库查询结果存入缓存
            redisService.setValue(usernameKey, currentUser, SysConst.APP_USER_CACHE_EXPIRE);
            redisService.setValue(SysConst.APP_USER_ID_KEY + currentUser.getId(), currentUser, SysConst.APP_USER_CACHE_EXPIRE);
        }

        // 4. 校验账号状态
        if (currentUser.getAccountStatus() == AccountStatusEnum.FROZEN.getIndex()) {
            throw new CustomException("账号已被冻结，请联系管理员");
        }

        // 5. 员工仓库绑定校验
        if (currentUser.getRoleType() == RoleTypeEnum.员工.index()) {
            Long bindingCount = WarehouseRelativeUserMapper.selectCount(
                    Wrappers.<WarehouseRelativeUser>lambdaQuery()
                            .eq(WarehouseRelativeUser::getUserId, currentUser.getId())
            );
            if (bindingCount == 0) {
                throw new CustomException("该用户还未绑定仓库");
            }
        }

        // 6. 生成Token
        Map<String, String> tokenMap = new HashMap<>();
        tokenMap.put(SysConst.UserIdClaim, currentUser.getId().toString());
        tokenMap.put(SysConst.RoleTypeClaim, currentUser.getRoleType().toString());
        return JWTUtils.getToken(tokenMap);
    }


    /**
     * 注册
     */
    @Override
    public AppUserDto Register(AppUserDto input) {
        // 1. 校验账号是否已存在
        LambdaQueryWrapper<AppUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppUser::getUserName, input.getUserName());
        AppUser existUser = appUserMapper.selectOne(queryWrapper);
        if (existUser != null) {
            throw new CustomException("账号已存在，请更换账号");
        }

        // 2. 校验邮箱是否已存在
        queryWrapper.clear();
        queryWrapper.eq(AppUser::getEmail, input.getEmail());
        if (appUserMapper.selectCount(queryWrapper) > 0) {
            throw new CustomException("邮箱已被使用，请更换邮箱");
        }

        // 3. DTO转换为实体类
        AppUser appUser = new AppUser();
        appUser.setUserName(input.getUserName());
        appUser.setName(input.getName());
        appUser.setEmail(input.getEmail());
        appUser.setPhoneNumber(input.getPhoneNumber());
        appUser.setBirth(input.getBirth());
        appUser.setImageUrls(input.getImageUrls());

        // 4. 设置角色类型 - 修复判断逻辑
        // 默认设置为员工角色
        Integer roleType = input.getRoleType();
        if (roleType != null && roleType == 1) { // 只有明确传递1才设为管理员
            appUser.setRoleType(RoleTypeEnum.管理员.index());
        } else {
            appUser.setRoleType(RoleTypeEnum.员工.index()); // 默认设为员工
        }

        // 5. 不加密存储密码
        appUser.setPassword(input.getPassword());

        // 6. 设置默认账号状态
        appUser.setAccountStatus(AccountStatusEnum.NORMAL.getIndex());

        // 7. 保存到数据库
        appUserMapper.insert(appUser);

        // 8. 同步缓存
        redisService.setValue(SysConst.APP_USER_ID_KEY + appUser.getId(), appUser, SysConst.APP_USER_CACHE_EXPIRE);
        redisService.setValue(SysConst.APP_USER_USERNAME_KEY + appUser.getUserName(), appUser, SysConst.APP_USER_CACHE_EXPIRE);

        // 9. 实体类转换为DTO并返回
        AppUserDto resultDto = new AppUserDto();
        resultDto.setId(appUser.getId());
        resultDto.setUserName(appUser.getUserName());
        resultDto.setName(appUser.getName());
        resultDto.setEmail(appUser.getEmail());
        resultDto.setPhoneNumber(appUser.getPhoneNumber());
        resultDto.setBirth(appUser.getBirth());
        resultDto.setImageUrls(appUser.getImageUrls());
        resultDto.setRoleType(appUser.getRoleType()); // 正确设置角色类型

        return resultDto;
    }


    /**
     * 找回密码
     */
    @Override
    public void ForgetPassword(AppUserDto input) {

        // 检查用户名是否存在
        AppUser appUser = AppUserMapper.selectList(Wrappers.<AppUser>lambdaQuery()
                .eq(Extension.isNotNullOrEmpty(input.getUserName()), AppUser::getUserName, input.getUserName()))
                .stream().findFirst().orElse(null);

        if (appUser == null) {
            throw new CustomException("该用户名不存在!");
        }
        if (!appUser.getPhoneNumber().equals(input.getPhoneNumber())) {
            throw new CustomException("请输入你绑定的手机号!");
        }
        if (!appUser.getEmail().equals(input.getEmail())) {
            throw new CustomException("请输入你绑定的邮箱!");
        }
        appUser.setPassword(input.getPassword());
        saveOrUpdate(appUser);
    }

    /**
     * 用户导出
     */
    @Override
    public void Export(@RequestParam String query, HttpServletResponse response) throws IOException {

        ObjectMapper mapper = new ObjectMapper();

        AppUserPagedInput input = mapper.readValue(query, AppUserPagedInput.class);

        List<AppUserDto> items = List(input).getItems();

        // 声明一个工作簿
        HSSFWorkbook workbook = new HSSFWorkbook();

        // 生成一个表格，设置表格名称为"用户表"
        HSSFSheet sheet = workbook.createSheet("用户表");

        // 设置表格列宽度为10个字节
        sheet.setDefaultColumnWidth(10);
        // 创建标题的显示样式
        HSSFCellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.YELLOW.index);
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        // 创建第一行表头
        HSSFRow headrow = sheet.createRow(0);

        // 表头数据
        String[] header = { "账户", "密码", "姓名", "邮箱", "手机号码", "用户角色", "出生年月", };
        // 遍历添加表头(下面模拟遍历用户，也是同样的操作过程)
        for (int i = 0; i < header.length; i++) {
            // 创建一个单元格
            HSSFCell cell = headrow.createCell(i);

            // 创建一个内容对象
            HSSFRichTextString text = new HSSFRichTextString(header[i]);

            // 将内容对象的文字内容写入到单元格中
            cell.setCellValue(text);
            cell.setCellStyle(headerStyle);
        }

        for (int i = 0; i < items.size(); i++) {

            AppUserDto appUser = items.get(i);

            // 创建一行
            HSSFRow row = sheet.createRow(i + 1);

            if (appUser.getUserName() != null) {
                row.createCell(0).setCellValue(new HSSFRichTextString(appUser.getUserName()));
            }
            if (appUser.getPassword() != null) {
                row.createCell(1).setCellValue(new HSSFRichTextString(appUser.getPassword()));
            }
            if (appUser.getName() != null) {
                row.createCell(2).setCellValue(new HSSFRichTextString(appUser.getName()));
            }
            if (appUser.getEmail() != null) {
                row.createCell(3).setCellValue(new HSSFRichTextString(appUser.getEmail()));
            }
            if (appUser.getPhoneNumber() != null) {
                row.createCell(4).setCellValue(new HSSFRichTextString(appUser.getPhoneNumber()));
            }
            if (appUser.getRoleType() != null) {
                row.createCell(5).setCellValue(new HSSFRichTextString(appUser.RoleTypeFormat()));
            }
            if (appUser.getBirth() != null) {
                row.createCell(6).setCellValue(
                        new HSSFRichTextString(Extension.LocalDateTimeConvertString(appUser.getBirth(), null)));
            }
        }

        // 准备将Excel的输出流通过response输出到页面下载
        // 八进制输出流
        response.setContentType("application/octet-stream");

        // 这后面可以设置导出Excel的名称
        response.setHeader("Content-disposition", "attachment;filename=" + System.currentTimeMillis() + ".xls");

        // 刷新缓冲
        response.flushBuffer();

        // workbook将Excel写入到response的输出流中，供页面下载
        workbook.write(response.getOutputStream());
    }

    @Override
    public void freezeAccount(IdInput input) {
        AppUser user = AppUserMapper.selectById(input.getId());
        if (user == null) {
            throw new CustomException("用户不存在");
        }
        // 只有员工账号可被冻结
        if (user.getRoleType() != RoleTypeEnum.员工.index()) {
            throw new CustomException("仅能冻结员工账号");
        }
        user.setAccountStatus(AccountStatusEnum.FROZEN.getIndex());
        AppUserMapper.updateById(user);
        // 4. 关键：删除Redis缓存（双缓存都要删）
        redisService.deleteValue(SysConst.APP_USER_ID_KEY + input);
        redisService.deleteValue(SysConst.APP_USER_USERNAME_KEY + user.getUserName());
    }
      /*
      *
      * 员工账号冻结功能*/
    @Override
    public void unfreezeAccount(IdInput input) {
        AppUser user = AppUserMapper.selectById(input.getId());
        if (user == null) {
            throw new CustomException("用户不存在");
        }
        // 只有员工账号可被解冻a
        if (user.getRoleType() != RoleTypeEnum.员工.index()) {
            throw new CustomException("仅能解冻员工账号");
        }
        user.setAccountStatus(AccountStatusEnum.NORMAL.getIndex());
        AppUserMapper.updateById(user);
        // 4. 关键：删除Redis缓存（双缓存都要删）
        redisService.deleteValue(SysConst.APP_USER_ID_KEY + input);
        redisService.deleteValue(SysConst.APP_USER_USERNAME_KEY + user.getUserName());
    }

}
