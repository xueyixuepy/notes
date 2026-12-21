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
import com.example.utils.CurrentHolder;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect
@Component
public class RecordOperatorLogAspect {


  @Autowired
  private OperateLogMapper operateLogMapper;

  @Around("@annotation(com.example.anno.Log)")
  public Object recordLog(ProceedingJoinPoint pjp) throws Throwable{
    Long begin = System.currentTimeMillis();

    Object result = pjp.proceed();

    Long end = System.currentTimeMillis();

    OperateLog operateLog = new OperateLog();
    Long costTime = end - begin;
    operateLog.setCostTime(costTime);
    operateLog.setOperateTime(LocalDateTime.now());
    operateLog.setClassName(pjp.getTarget().getClass().getName());
    operateLog.setMethodParams(Arrays.toString(pjp.getArgs()));
    operateLog.setMethodName(pjp.getSignature().getName());
    operateLog.setReturnValue(result != null?result.toString():"void");

    Integer empId = CurrentHolder.getCurrentId();

    operateLog.setOperateEmpId(empId);

    operateLogMapper.addLog(operateLog);
    log.info("新增操作日志:{}",operateLog);

    return result;
  }

}


