package com.example.web.controller;

import com.example.web.SysConst;
import com.example.web.dto.AppUserDto;
import com.example.web.dto.query.AppUserPagedInput;
import com.example.web.entity.AppUser;
import com.example.web.mapper.AppUserMapper;
import com.example.web.service.AppUserService;
import com.example.web.service.impl.RedisService;
import com.example.web.tools.BaseContext;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.IdsInput;
import com.example.web.tools.dto.PagedResult;
import com.example.web.tools.dto.ResponseData;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static net.sf.jsqlparser.util.validation.metadata.NamedObject.user;


/**
 * 用户控制器
 */
@RestController()
@RequestMapping("/User")
@Slf4j
public class AppUserController {
    @Autowired()
    private  AppUserService AppUserService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private AppUserMapper appUserMapper;


    /**
     * 用户分页查询接口
     */
    @PostMapping(value = "/List")
    @SneakyThrows
    public PagedResult<AppUserDto> List(@RequestBody AppUserPagedInput input) {

        return AppUserService.List(input);
    }

    /**
     * 用户创建或则修改接口
     */
   @PostMapping(value = "/CreateOrEdit")
    public AppUserDto CreateOrEdit(@RequestBody AppUserDto input)  {
        return AppUserService.CreateOrEdit(input);

    }
    /**
     * 用户删除
     */
    @PostMapping(value = "/Delete")
    public void Delete(@RequestBody IdInput input)
    {
        AppUserService.Delete(input);
    }

    /**
     * 用户批量删除
     */
    @PostMapping(value = "/BatchDelete")
    public void BatchDelete(@RequestBody IdsInput input)
    {
        AppUserService.BatchDelete(input);
    }


    /**
     * 查询单个对用户
     */

    @PostMapping(value = "/Get")
    public AppUserDto Get(@RequestBody AppUserPagedInput input)
    {
        return AppUserService.Get(input);
    }

    /**
     * 用户登录
     */
    @PostMapping(value = "/SignIn")
    public ResponseData<String> SignIn(@RequestBody AppUserDto input, HttpServletRequest request)
    {
        String token= AppUserService.SignIn(input);
        return ResponseData.GetResponseDataInstance(token,"登录成功",true);
    }

    /**
     * 获取用户信息
     */
    @SneakyThrows
    @PostMapping(value = "/GetByToken")
    public AppUserDto GetByToken(@RequestHeader("Authorization") String token){

        Integer userId= BaseContext.getCurrentUserDto().getUserId();
        AppUserPagedInput queryInput=new AppUserPagedInput();
        queryInput.setId(userId);
        AppUserDto AppUserDto=AppUserService.Get(queryInput);

        return AppUserDto;
    }

    /**
     * 用户注册接口
     */
    @PostMapping(value = "/Register")
    public AppUserDto Register(@RequestBody AppUserDto input) throws Exception {

                return AppUserService.Register(input);

    }
  /**
     * 找回密码
     */
    @PostMapping(value = "/ForgetPassword")
    public void ForgetPassword(@RequestBody AppUserDto input) throws Exception {
        AppUserService.ForgetPassword(input);
    }
    /**
     * 用户导出
     */
    @PostMapping(value = "/Export")
    public void Export(@RequestParam String query, HttpServletResponse response) throws IOException {
        AppUserService.Export(query,response);
    }
    /**
     * 冻结员工账号
     */
    @PostMapping("/Freeze")
    public void freezeAccount(@RequestBody IdInput input) {
        AppUserService.freezeAccount(input);
    }

    /**
     * 解冻员工账号
     */
    @PostMapping("/Unfreeze")
    public void unfreezeAccount(@RequestBody IdInput input) {
        AppUserService.unfreezeAccount(input);
    }
    /*
    *
    * 系统启动时初始化AppUser缓存*/
    @PostConstruct

    public void initAppUserCache() {
        try {
            List<AppUser> appUserList = appUserMapper.selectList(null);
            if(appUserList.isEmpty()){
                System.out.println("AppUser表无数据");
                return;
            }
            //批量存入redis，（id,用户名双缓存）
            for (AppUser user : appUserList) {
                // 按ID缓存：appuser:id:1 → 用户对象
                String idKey = SysConst.APP_USER_ID_KEY + user.getId();
                redisService.setValue(idKey,  user, SysConst.APP_USER_CACHE_EXPIRE);

                // 按用户名缓存：appuser:username:admin → 用户对象（登录时常用）
                if (user.getUserName() != null) {
                    String usernameKey = SysConst.APP_USER_USERNAME_KEY + user.getUserName();
                    redisService.setValue(usernameKey, user, SysConst.APP_USER_CACHE_EXPIRE);
                }
            }
            log.info("AppUser缓存初始化完成，共加载" + appUserList.size() + "条用户数据");
        } catch (Exception e) {
            log.error("AppUser缓存初始化失败", e);  // 关键：将异常对象作为第二个参数
        }
    }
}
