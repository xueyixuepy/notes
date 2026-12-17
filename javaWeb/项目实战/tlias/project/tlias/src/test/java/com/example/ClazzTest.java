package com.example;

import static org.mockito.ArgumentMatchers.longThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.mapper.ClazzMapper;
import com.example.pojo.Clazz;
import com.example.pojo.ClazzQueryParam;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
public class ClazzTest {
  
  @Autowired
  private ClazzMapper clazzMapper;
  @Test
  public void test(){
    ClazzQueryParam clazzQueryParam = new ClazzQueryParam();
    clazzQueryParam.setName("java");
    clazzQueryParam.setBegin(LocalDate.of(2020, 1, 1));
    clazzQueryParam.setEnd(LocalDate.of(2026, 1, 1));
    List<Clazz> cList = clazzMapper.getInfo(clazzQueryParam);
    System.out.print("!!!!!!!!!!!!!!!!!!!!!!!!!测试输出"+cList);



  }

}
