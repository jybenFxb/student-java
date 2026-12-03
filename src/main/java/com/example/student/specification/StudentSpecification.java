package com.example.student.specification;

import com.example.student.dto.StudentQueryDTO;
import com.example.student.entity.Student;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 * 学生动态查询条件构造器
 * ============================================================
 *
 * 【作用】根据 StudentQueryDTO 里"哪些字段不为空"，动态拼接 SQL 的 WHERE 条件
 *
 * 【前端类比】
 *   相当于前端根据表单里"哪些字段填了"，动态拼接 query string：
 *     const params = {}
 *     if (form.name) params.name = form.name
 *     if (form.school) params.school = form.school
 *     ...
 *     axios.get('/api/students/page', { params })
 *   只不过这里是在后端拼接 SQL 的 WHERE 条件
 *
 * 【最终生成的 SQL 示例】
 *   传入 { name: '张', minAge: 18 }
 *   → SELECT * FROM students WHERE name LIKE '%张%' AND age >= 18
 *
 *   传入 {} （全部为空）
 *   → SELECT * FROM students（无 WHERE 条件，查询全部）
 */
public class StudentSpecification {

    /**
     * 构建查询条件
     *
     * 【参数解释】
     *   root          —— 代表查询的实体（Student），用 root.get("字段名") 获取字段
     *   criteriaQuery —— 查询构造器（本项目没用到）
     *   cb            —— CriteriaBuilder，用来构建各种查询条件（like、大于、小于等）
     *
     * 【返回值】
     *   Predicate 数组，最终会被 JPA 翻译成 SQL 的 WHERE 子句
     */
    public static Specification<Student> build(StudentQueryDTO query) {
        return (root, criteriaQuery, cb) -> {
            // 存放所有查询条件，最后用 AND 连接
            List<Predicate> predicates = new ArrayList<>();

            // 姓名模糊查询：name LIKE '%张%'
            if (query.getName() != null && !query.getName().isBlank()) {
                predicates.add(cb.like(root.get("name"), "%" + query.getName().trim() + "%"));
            }
            // 学校模糊查询：school LIKE '%清华%'
            if (query.getSchool() != null && !query.getSchool().isBlank()) {
                predicates.add(cb.like(root.get("school"), "%" + query.getSchool().trim() + "%"));
            }
            // 邮箱模糊查询：email LIKE '%qq%'
            if (query.getEmail() != null && !query.getEmail().isBlank()) {
                predicates.add(cb.like(root.get("email"), "%" + query.getEmail().trim() + "%"));
            }
            // 年龄范围查询：age >= 18
            if (query.getMinAge() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("age"), query.getMinAge()));
            }
            // 年龄范围查询：age <= 25
            if (query.getMaxAge() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("age"), query.getMaxAge()));
            }

            // 用 AND 连接所有条件（相当于 SQL 的 WHERE 条件1 AND 条件2 AND 条件3）
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
