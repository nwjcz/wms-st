package com.example.web;

public class SysConst {

    //业务成功
    public final static String STATUS_200 = "200";

    //业务失败
    public final static String STATUS_500 = "500";


    //没有认证授权
    public final static String STATUS_401 = "401";


    public static final  String UserIdClaim="UserId";

    public static final  String RoleTypeClaim="RoleType";
    // AppUser缓存Key前缀
    public static final String APP_USER_ID_KEY = "appuser:id:";       // 按ID缓存：appuser:id:1
    public static final String APP_USER_USERNAME_KEY = "appuser:username:"; // 按用户名缓存：appuser:username:admin
    public static final long APP_USER_CACHE_EXPIRE = 24 * 60 * 60;
    // 新增：仓库缓存常量
    public static final String WAREHOUSE_ID_KEY = "warehouse:id:";       // 按ID缓存
    public static final String WAREHOUSE_PAGE_KEY = "warehouse:page:";   // 分页查询缓存
    public static final long WAREHOUSE_CACHE_EXPIRE = 3600; // 1小时

    // 新增：库位缓存常量
    public static final String WAREHOUSE_BIN_ID_KEY = "warehouseBin:id:"; // 按ID缓存
    public static final String WAREHOUSE_BIN_PAGE_KEY = "warehouseBin:page:"; // 分页查询缓存
    public static final long WAREHOUSE_BIN_CACHE_EXPIRE = 3600; // 1小时
}
