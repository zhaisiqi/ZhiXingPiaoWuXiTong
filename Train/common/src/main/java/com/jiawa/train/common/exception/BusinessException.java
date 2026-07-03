package com.jiawa.train.common.exception;

public class BusinessException extends RuntimeException{
    private BusinessExceptionEnum e;

    public BusinessExceptionEnum getE() {
        return e;
    }

    public void setE(BusinessExceptionEnum e) {
        this.e = e;
    }
    public BusinessException(BusinessExceptionEnum e) {
        super(e.getDesc());
        this.e = e;
    }
}
