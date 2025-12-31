package com.xiaoyu.enums;

import lombok.Getter;

/**
 * 支付类型枚举
 */
@Getter
public enum PayType {
    ALIPAY(1, "alipay", "支付宝"),
    WECHAT_PAY(2, "wxpay", "微信支付"),
    BALANCE(3, "余额", "余额");

    private final Integer code;
    private final String value;
    private final String description;

    PayType(Integer code, String value, String description) {
        this.code = code;
        this.value = value;
        this.description = description;
    }

    /**
     * 根据代码获取支付类型
     */
    public static PayType getByCode(Integer code) {
        for (PayType payType : values()) {
            if (payType.getCode().equals(code)) {
                return payType;
            }
        }
        throw new IllegalArgumentException("无效的支付类型代码: " + code);
    }

    /**
     * 根据值获取支付类型
     */
    public static PayType getByValue(String value) {
        for (PayType payType : values()) {
            if (payType.getValue().equals(value)) {
                return payType;
            }
        }
        throw new IllegalArgumentException("无效的支付类型值: " + value);
    }
}