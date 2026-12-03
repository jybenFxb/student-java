package com.example.student.controller;

import com.example.student.dto.StudentDTO;
import com.example.student.dto.StudentQueryDTO;
import com.example.student.entity.Student;
import com.example.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ============================================================
 * 控制器层（Controller）—— 接收 HTTP 请求、返回 HTTP 响应
 * ============================================================
 *
 * 【前端类比】
 *   相当于前端 Express/Koa 里的路由定义：
 *     router.get('/api/students', async (req, res) => { ... })
 *   或 Next.js 的 API Routes：
 *     export async function GET(request: Request) { ... }
 *
 * 【核心注解说明】
 *   @RestController = @Controller + @ResponseBody
 *     表示这个类的所有方法返回值都会自动转成 JSON 返回给前端
 *     （不需要手动 JSON.stringify）
 *
 *   @RequestMapping("/api/students") —— 类级别的路径前缀
 *     这个类下所有接口的 URL 都会自动加上这个前缀
 *
 *   @CrossOrigin(origins = "*") —— 允许所有来源跨域
 *     相当于前端 Vite 配置里的 server.proxy 或后端的 CORS 中间件
 *     【生产环境建议】不要用 *，改成具体的前端域名，如 "http://localhost:5173"
 */
@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {

    private final StudentService studentService;

    /**
     * 构造函数注入 Service（Spring 自动完成，无需手动 new）
     * 和 Service 里注入 Repository 是同一个机制（依赖注入 DI）
     */
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    /**
     * GET /api/students - 查询学生列表
     *
     * 【前端类比】
     *   axios.get('/api/students')
     *
     * @GetMapping —— 只响应 GET 请求
     * ResponseEntity.ok(data) —— 返回 HTTP 200 + JSON 响应体
     */
    @GetMapping
    public ResponseEntity<List<Student>> list() {
        return ResponseEntity.ok(studentService.findAll());
    }

    /**
     * GET /api/students/search?keyword=张三 - 按姓名/学校模糊查询
     *
     * 【前端类比】
     *   axios.get('/api/students/search', { params: { keyword: '张三' } })
     *
     * @RequestParam —— 获取 URL 问号后面的查询参数
     *   相当于前端的 new URLSearchParams(location.search).get('keyword')
     *   required = false 表示这个参数可传可不传
     */
    @GetMapping("/search")
    public ResponseEntity<List<Student>> search(@RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(studentService.search(keyword));
    }

    /**
     * GET /api/students/page?name=张&pageNum=1&pageSize=10 - 多条件分页查询（供前端表格调用）
     *
     * 【前端类比】
     *   axios.get('/api/students/page', { params: { name: '张', pageNum: 1, pageSize: 10 } })
     *
     * 【参数绑定的魔法】
     *   StudentQueryDTO 没有加任何注解，Spring 会自动把 URL 上的"同名参数"绑定到对象字段：
     *     ?name=张&pageNum=1  →  query.getName() = "张", query.getPageNum() = 1
     *   相当于前端把 query string 自动 parse 成一个对象
     */
    @GetMapping("/page")
    public ResponseEntity<Page<Student>> page(StudentQueryDTO query) {
        return ResponseEntity.ok(studentService.pageSearch(query));
    }

    /**
     * GET /api/students/{id} - 查询单个学生详情
     *
     * 【前端类比】
     *   axios.get(`/api/students/${id}`)
     *
     * @PathVariable —— 获取 URL 路径里的占位符
     *   相当于前端的 /users/:id → useParams().id 或 req.params.id
     *
     * 【Optional 的链式处理】
     *   .map(ResponseEntity::ok)         —— 查到了 → 200 + 数据
     *   .orElse(notFound().build())      —— 没查到 → 404
     */
    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable Long id) {
        return studentService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/students - 新增学生
     *
     * 【前端类比】
     *   axios.post('/api/students', { name: '张三', age: 20, ... })
     *
     * @RequestBody —— 把前端提交的 JSON 请求体自动反序列化成 StudentDTO 对象
     *   相当于前端的 JSON.parse(req.body)，但全自动，还自动做类型转换
     *
     * @Valid —— 触发 StudentDTO 上定义的校验规则（@NotBlank、@NotNull）
     *   校验失败会自动返回 HTTP 400 + 错误信息（不用手写 if-else 校验）
     *
     * ResponseEntity.status(201) —— HTTP 201 Created（新增成功的标准状态码）
     */
    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody StudentDTO dto) {
        Student created = studentService.create(dto);
        return ResponseEntity.status(201).body(created);
    }

    /**
     * PUT /api/students/{id} - 修改学生
     *
     * 【前端类比】
     *   axios.put(`/api/students/${id}`, { name: '李四', age: 21, ... })
     *
     * 【RESTful 语义】
     *   PUT   —— 全量更新（前端要传完整对象，缺的字段会被覆盖为 null）
     *   PATCH —— 部分更新（只传要改的字段，本项目没实现，实际项目按需添加）
     */
    @PutMapping("/{id}")
    public ResponseEntity<Student> update(@PathVariable Long id,
                                          @Valid @RequestBody StudentDTO dto) {
        return studentService.update(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /api/students/{id} - 删除学生
     *
     * 【前端类比】
     *   axios.delete(`/api/students/${id}`)
     *
     * ResponseEntity.noContent() —— HTTP 204 No Content（删除成功的标准返回，无响应体）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (studentService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
