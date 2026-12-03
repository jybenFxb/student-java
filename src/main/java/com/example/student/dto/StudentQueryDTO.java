package com.example.student.dto;

import lombok.Data;

/**
 * ============================================================
 * 学生查询 DTO —— 专门接收前端表格的查询参数
 * ============================================================
 *
 * 【前端类比】
 *   相当于前端表格组件的查询表单对象：
 *     const queryForm = reactive({
 *       name: '',
 *       school: '',
 *       email: '',
 *       minAge: undefined,
 *       maxAge: undefined,
 *       pageNum: 1,
 *       pageSize: 10
 *     })
 *
 * 【用法】
 *   GET /api/students/page?name=张&school=清华&pageNum=1&pageSize=10
 *   Spring 会自动把 URL 上的同名参数绑定到这个对象的字段上
 */
@Data
public class StudentQueryDTO {

    /** 姓名（模糊匹配，LIKE '%xxx%'） */
    private String name;

    /** 学校（模糊匹配） */
    private String school;

    /** 邮箱（模糊匹配） */
    private String email;

    /** 最小年龄（范围查询，age >= minAge） */
    private Integer minAge;

    /** 最大年龄（范围查询，age <= maxAge） */
    private Integer maxAge;

    /** 页码，从 1 开始（前端习惯），默认第 1 页 */
    private Integer pageNum = 1;

    /** 每页条数，默认 10 条 */
    private Integer pageSize = 10;
}
