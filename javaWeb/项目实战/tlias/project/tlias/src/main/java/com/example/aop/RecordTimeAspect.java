package com.example.aop;

import java.time.LocalDateTime;
import java.util.Arrays;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Component;

import com.example.mapper.OperateLogMapper;
import com.example.pojo.OperateLog;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect
@Component
public class RecordTimeAspect {
  

  @Around("execution(* com.example.service.impl.*.*(..))")
  public Object recordTime(ProceedingJoinPoint pjp) throws Throwable{

    Long begin = System.currentTimeMillis();
    Object result =  pjp.proceed();

    Long end = System.currentTimeMillis();
    String methodName = pjp.getSignature().toShortString();
    log.info("方法 {} 执行耗时: {} ms", methodName, end - begin);
    return result;
  }


  

}
