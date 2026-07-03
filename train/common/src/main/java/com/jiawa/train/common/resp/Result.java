package com.jiawa.train.common.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class Result<T> implements Serializable {
    private Integer code;//编码：1成功，0和其它数字为失败
    private String message;//错误信息
    private T data;// 数据


    public static<T> Result<T> success(T data){
       Result<T> result = new Result<>();
       result.data = data;
       result.message = "操作成功";
       result.code = 1;
       return result;
    }

    public static<T> Result<T> success(){
        Result<T> result = new Result<>();
        result.code = 1;
        result.message = "操作成功";
        result.data = null;
        return result;
    }

    public static<T> Result<T> error(Integer code,String message){
        Result<T> result = new Result<>();
        result.code = code;
        result.message = message;
        result.data = null;
        return result;
    }
}
