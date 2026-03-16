package com.bite.forum.exception;

import com.bite.forum.common.AppResult;

/**
 * 自定义异常
 * @Author 光学补偿
 */
public class ApplicationException extends RuntimeException{
    //在异常中持有一个错误对象
    protected AppResult errorResult;

    public AppResult getErrorResult() {
        return errorResult;
    }

    /**
     * 构造方法
     * @return
     */
    public ApplicationException(AppResult errorResult) {
        super(errorResult.getMessage());
        this.errorResult = errorResult;
    }

    public ApplicationException(String message) {
        super(message);
    }

    public ApplicationException(String message, Throwable cause) {
        super(message, cause);
    }

    public ApplicationException(Throwable cause) {
        super(cause);
    }
}
