package com.example.exception;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.pojo.Result;

import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DuplicateKeyException;
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
  
  //捕获未被其它方法捕捉到的异常
  @ExceptionHandler
  public Result handleException(Exception e){
    log.error("程序出错:{}",e);

    return Result.error("程序出错啦~");
  }
  //捕获DuplicateKeyException异常
  @ExceptionHandler
  public Result handleDuplicateKeyException(DuplicateKeyException e){

    log.error("程序出错啦~");
    String message = e.getMessage();
    log.info("!!!!!!!!!!!!!!!!!"+message+"!!!!!!!!!!!!!!!!!!!!");
    int i = message.indexOf("Duplicate entry");
    String errMsg = message.substring(i);
    String[] arr = errMsg.split(" ");
    return Result.error(arr[2]+"已经存在");
  }
  @ExceptionHandler
  public Result handleBusinessException(BusinessException e){
    return Result.error(e.getMessage());
  }
}
