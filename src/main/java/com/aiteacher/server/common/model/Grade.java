package com.aiteacher.server.common.model;

import com.aiteacher.server.common.exception.BusinessException;
import java.util.Arrays;
import lombok.Getter;

@Getter
public enum Grade {
    PRIMARY_1("PRIMARY_1", "小学一年级"),
    PRIMARY_2("PRIMARY_2", "小学二年级"),
    PRIMARY_3("PRIMARY_3", "小学三年级"),
    PRIMARY_4("PRIMARY_4", "小学四年级"),
    PRIMARY_5("PRIMARY_5", "小学五年级"),
    PRIMARY_6("PRIMARY_6", "小学六年级"),
    MIDDLE_1("MIDDLE_1", "初中一年级"),
    MIDDLE_2("MIDDLE_2", "初中二年级"),
    MIDDLE_3("MIDDLE_3", "初中三年级"),
    HIGH_1("HIGH_1", "高中一年级"),
    HIGH_2("HIGH_2", "高中二年级"),
    HIGH_3("HIGH_3", "高中三年级");

    private final String code;
    private final String desc;

    Grade(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static Grade of(String code) {
        return Arrays.stream(values())
                .filter(item -> item.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new BusinessException("GRADE_INVALID", "年级参数不合法"));
    }
}
