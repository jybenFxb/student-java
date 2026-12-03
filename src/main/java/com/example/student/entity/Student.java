package com.example.student.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ============================================================
 * 学生实体类（Entity）—— 对应数据库里的一张表
 * ============================================================
 *
 * 【前端类比】
 *   相当于 Prisma 的 schema 定义 + TypeScript 的 interface：
 *     // Prisma
 *     model Student { id Int @id @default(autoincrement()); name String; ... }
 *     // TypeScript
 *     interface Student { id: number; name: string; ... }
 *
 *   这里用 "Java 类 + 注解" 表达同样的意思，JPA/Hibernate 会读取这些注解
 *   自动在数据库里建表、生成 SQL。
 *
 * 【核心注解说明】
 *   @Entity                —— 告诉 JPA：这个类对应一张数据库表，需要被管理
 *   @Table(name="students") —— 指定表名是 students（不写默认用类名小写 student）
 *   @Data                  —— Lombok 注解：编译时自动生成 getter/setter/toString/equals/hashCode
 *                             （省去几十行模板代码，相当于前端的 ... 展开运算符自动生成访问器）
 *   @NoArgsConstructor     —— Lombok：自动生成无参构造函数
 *                             【JPA 强制要求】因为 Hibernate 用反射 new Student() 创建对象
 *   @AllArgsConstructor    —— Lombok：自动生成全参构造函数（方便测试时快速构造对象）
 */
@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    /**
     * 主键字段
     * @Id                                —— 声明这是主键
     * @GeneratedValue(IDENTITY)          —— 主键生成策略：依赖数据库自增
     *                                       相当于 MySQL 的 AUTO_INCREMENT
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * @Column(nullable = false) —— 数据库字段约束：非空
     * 如果插入时 name 为 null，数据库会报错
     */
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer age;

    /**
     * 没有注解 = 使用默认配置
     * 默认：字段可空，String 类型映射为 varchar(255)
     */
    private String email;

    private String school;
}
