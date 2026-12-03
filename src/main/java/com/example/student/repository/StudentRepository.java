package com.example.student.repository;

import com.example.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ============================================================
 * 数据访问层（Repository / DAO）—— 专门负责和数据库打交道
 * ============================================================
 *
 * 【前端类比】
 *   相当于前端的 api/student.ts（封装所有和后端交互的 axios 请求）
 *   只不过这里是后端封装所有和"数据库"交互的方法
 *
 * 【神奇的点】这是一个 interface（接口），没有任何实现代码！
 *   Spring Data JPA 会在启动时自动生成代理实现类，你直接用就行。
 *
 * 【继承的两个接口】
 *   1. JpaRepository<Student, Long>
 *      泛型参数：<实体类型, 主键类型>
 *      自动提供以下方法（不用写代码，直接用）：
 *        findAll()             —— 查询全部
 *        findById(id)          —— 按 ID 查询
 *        save(entity)          —— 新增（无ID）/ 修改（有ID）
 *        deleteById(id)        —— 按 ID 删除
 *        existsById(id)        —— 判断是否存在
 *        count()               —— 统计总数
 *
 *   2. JpaSpecificationExecutor<Student>
 *      提供动态条件查询能力（比如我们的多条件分页查询）
 *      findAll(spec, pageable) —— 按条件 + 分页查询
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {

    /**
     * 按姓名或学校模糊查询（忽略大小写）
     *
     * 【Spring Data JPA 的"方法名推导"能力】
     *   只要按照规范命名方法，不用写 SQL，框架自动生成对应查询！
     *
     *   方法名拆解：
     *     findBy  Name  Containing  IgnoreCase  Or  School  Containing  IgnoreCase
     *     ↓ 自动翻译成 SQL：
     *     SELECT * FROM students
     *     WHERE LOWER(name) LIKE LOWER('%?1%')
     *        OR LOWER(school) LIKE LOWER('%?2%')
     *
     * 【常用关键字】
     *   Containing      —— LIKE '%x%'（模糊匹配）
     *   StartingWith    —— LIKE 'x%'（前缀匹配）
     *   EndingWith      —— LIKE '%x'（后缀匹配）
     *   Equals          —— = 
     *   GreaterThan     —— >
     *   LessThan        —— <
     *   Between         —— BETWEEN x AND y
     *   In              —— IN (...)
     *   OrderByXxxDesc  —— ORDER BY xxx DESC
     *
     * 更多见官方文档：https://docs.spring.io/spring-data/jpa/reference/repositories/query-keywords-reference.html
     */
    List<Student> findByNameContainingIgnoreCaseOrSchoolContainingIgnoreCase(String name, String school);
}
