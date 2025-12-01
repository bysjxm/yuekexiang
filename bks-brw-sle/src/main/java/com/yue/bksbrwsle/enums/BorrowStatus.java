package com.yue.bksbrwsle.enums;

import lombok.Getter;

/**
 * 借阅状态枚举类
 */

@Getter
public enum BorrowStatus {
    BORROWING(0, "借阅中"),
    RETURNED(1, "已归还"),
    NOT_RETURNED(2, "未归还"),
    OVERDUE(3, "已超期");

    private final Integer code;
    private final String desc;

    BorrowStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static BorrowStatus getByCode(Integer code) {
        for (BorrowStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        BorrowStatus status = getByCode(code);
        return status != null ? status.getDesc() : "未知状态";
    }
}