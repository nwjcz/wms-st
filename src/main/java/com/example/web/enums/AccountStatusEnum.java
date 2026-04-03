// com/example/web/enums/AccountStatusEnum.java
package com.example.web.enums;

import lombok.Getter;

/**
 * 账号状态枚举
 */
@Getter
public enum AccountStatusEnum {
    NORMAL(1, "正常"),
    FROZEN(2, "冻结");

    private final int index;
    private final String desc;

    AccountStatusEnum(int index, String desc) {
        this.index = index;
        this.desc = desc;
    }

    // 根据索引获取枚举
    public static AccountStatusEnum getEnum(int index) {
        for (AccountStatusEnum status : values()) {
            if (status.index == index) {
                return status;
            }
        }
        return NORMAL; // 默认正常
    }
}