package com.example.pojo;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;

@Data
public class Clazz {
  private Integer id;
  private String name;
  private String room;
  private LocalDate beginDate;
  private LocalDate endDate;
  private Integer masterId;
  private Integer subject;
  private LocalDateTime createTime;
  private LocalDateTime updateTime;

  private String status;
  private String masterName;
}
