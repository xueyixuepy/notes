package com.example.controller;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.pojo.Result;
import com.example.utils.AliyunOSSOperater;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
public class UploadController  {
  
  //报存在本地
  // @PostMapping("/upload")
  // public Result upload(String name,Integer age,MultipartFile file) throws IOException{

  //   //获取原始文件名
  //   String originFilename = file.getOriginalFilename();
    
  //   //获取新的文件名
  //   //用随机UUID+原始文件后缀
  //   //UUID转换之后是一个32位的字符串
  //   //获取后缀是将原名按最后一个.分割。substring(index)从下标 `index` 开始，一直截取到字符串末尾。
  //   String extension = originFilename.substring(originFilename.lastIndexOf('.'));
  //   String newFileName = UUID.randomUUID().toString() + extension;

  //   //存储文件，transferTo会报IOException异常，直接抛出就好
  //   file.transferTo(new File("D:\\notes\\notes\\javaWeb\\项目实战\\tlias\\project\\tlias\\images\\" +newFileName));
  //   log.info("{}",newFileName);

  //   return Result.success();
  // }

  //上传在云端OSS
  @Autowired
  private AliyunOSSOperater aliyunOSSOperater;

  @PostMapping("/upload")
  public Result upload(String name,Integer age,MultipartFile file) throws Exception{

    //获取原始文件名
    String originFilename = file.getOriginalFilename();
    
    String fileUrl = aliyunOSSOperater.upload(file.getBytes(), originFilename);

    log.info("图片上传:{}上传至{}",originFilename,fileUrl);

    return Result.success(fileUrl);
  }




}
