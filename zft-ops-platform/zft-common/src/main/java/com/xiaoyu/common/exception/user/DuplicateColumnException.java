package com.xiaoyu.common.exception.user;

import com.xiaoyu.common.exception.base.BaseException;

/**
 * 重复字段异常
 */
public class DuplicateColumnException extends BaseException {
    public DuplicateColumnException(String message) {
        super(message);
    }
}
