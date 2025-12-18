package com.xiaoyu.common.exception.user;

import com.xiaoyu.common.exception.base.BaseException;

/**
 * 不允许删除点位异常
 */
public class DeleteNotNodeException extends BaseException {
    public DeleteNotNodeException(String message) {
        super(message);
    }
}
