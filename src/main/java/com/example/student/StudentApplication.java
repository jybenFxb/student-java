package com.example.student;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ============================================================
 * 项目启动入口类（相当于前端项目的 main.js / index.js）
 * ============================================================
 *
 * 【前端类比】
 *   前端：npm run dev → vite/webpack 启动 dev server
 *   后端：java StudentApplication.main() → Spring Boot 启动内嵌 Tomcat
 *
 * 【@SpringBootApplication 是一个"三合一"复合注解】
 *   1. @Configuration          —— 声明这是一个配置类，可以定义 Bean
 *   2. @EnableAutoConfiguration —— 开启"自动配置"（Spring Boot 的核心魔法）
 *                                 它会根据 pom.xml 里引入的依赖，自动帮你配好：
 *                                   引入了 spring-boot-starter-web  → 自动配好 Tomcat + Spring MVC
 *                                   引入了 spring-boot-starter-data-jpa → 自动配好 Hibernate + 数据源
 *                                 所以你不用像传统 SSM 项目那样写一堆 XML 配置
 *   3. @ComponentScan          —— 自动扫描"当前包及子包"下的所有组件
 *                                 扫描 @Component / @Service / @Repository / @Controller 等注解
 *                                 找到后自动创建对象放进 Spring 容器（IoC 容器）
 *
 * 【重要约定】
 *   启动类必须放在"最外层包"（com.example.student），
 *   其他代码都放在它的子包下（controller/service/repository...），
 *   否则 @ComponentScan 扫不到，启动时会报"找不到 Bean"的错误。
 */
@SpringBootApplication
public class StudentApplication {

    /**
     * main 方法 —— Java 程序的唯一入口
     *
     * 【SpringApplication.run() 启动时做了什么】
     *   1. 读取 application.yml 配置（端口、数据源等）
     *   2. 创建 Spring 容器（IoC 容器，负责创建和管理所有 Bean 对象）
     *   3. 扫描并实例化所有 @Component/@Service/@Repository/@Controller 标注的类
     *   4. 自动配置数据源（HikariCP 连接池 → 连接 H2 数据库）
     *   5. 根据 @Entity 实体类自动建表（ddl-auto: update）
     *   6. 启动内嵌 Tomcat，监听 8080 端口
     *   7. 打印 "Started StudentApplication in x.x seconds" 表示启动成功
     *
     * 【前端类比】
     *   相当于执行了：npm install（自动装配依赖）+ npm run dev（启动服务）
     */
    public static void main(String[] args) {
        SpringApplication.run(StudentApplication.class, args);
    }
}
