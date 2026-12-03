package com.example.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * ============================================================
 * DTO（Data Transfer Object）—— 数据传输对象
 * ============================================================
 *
 * 【作用】专门用来接收"前端提交的数据"，与数据库实体（Entity）分离
 *
 * 【为什么要分 DTO 和 Entity？】
 *   - Entity 是数据库的完整映射，可能包含敏感字段（密码、内部状态、创建时间等）
 *   - DTO 只暴露前端需要提交的字段，可以单独加校验规则
 *   - 好处：安全（不会把数据库所有字段暴露出去）+ 解耦（改表结构不影响接口）
 *
 * 【前端类比】
 *   相当于 TypeScript 里定义的表单类型 + 校验规则：
 *     interface CreateStudentForm {
 *       name: string;   // 必填
 *       age: number;    // 必填
 *       email?: string;
 *       school?: string;
 *     }
 *   类似 Element Plus / Ant Design 表单里的 rules: [{ required: true, message: '...' }]
 *
 * 【校验注解】
 *   @NotBlank —— 字符串：不能为 null，也不能是空串 "" 或纯空格 "   "
 *   @NotNull  —— 任意类型：不能为 null
 *   这些校验在 Controller 的 @Valid 注解触发，失败自动返回 400 错误
 */
@Data
public class StudentDTO {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotNull(message = "年龄不能为空")
    private Integer age;

    private String email;

    private String school;
}
