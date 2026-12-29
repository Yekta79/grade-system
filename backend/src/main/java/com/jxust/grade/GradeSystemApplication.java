package com.jxust.grade;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 大学成绩管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.jxust.grade.mapper")
public class GradeSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(GradeSystemApplication.class, args);
        System.out.println("""
                ============================================
                  大学成绩管理系统启动成功
                  接口地址: http://localhost:8080/api
                  打开 http://localhost:5173
                ============================================""");
    }
}
