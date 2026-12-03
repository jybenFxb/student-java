package com.example.student.service;

import com.example.student.dto.StudentDTO;
import com.example.student.dto.StudentQueryDTO;
import com.example.student.entity.Student;
import com.example.student.repository.StudentRepository;
import com.example.student.specification.StudentSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * 业务逻辑层（Service）—— 专门处理业务规则和流程
 * ============================================================
 *
 * 【前端类比】
 *   相当于前端的 store（Pinia/Vuex）+ composables 的组合：
 *     - 对外提供语义化的业务方法（createStudent、updateStudent）
 *     - 对内编排数据访问、数据转换、业务校验
 *
 * 【为什么要分层？】
 *   Controller —— 只管"接收请求、返回响应"（类似前端的 route handler）
 *   Service    —— 管"业务逻辑"（比如：创建学生前要不要先检查重名？）
 *   Repository —— 管"和数据库交互"（类似前端的 axios 封装）
 *
 *   好处：职责清晰、便于测试、便于复用（多个 Controller 可以调用同一个 Service）
 */
@Service  // 告诉 Spring：把这个类注册为一个 Bean，放进容器管理（类似 Vue 的 provide）
public class StudentService {

    private final StudentRepository studentRepository;

    /**
     * 【构造函数注入 —— 依赖注入（DI）】
     *
     * Spring 启动时会自动把容器里的 StudentRepository 实例传进来，
     * 不需要自己手动 new StudentRepository()。
     *
     * 【前端类比】
     *   类似 Vue 的 inject() 或 React 的 useContext()：
     *     // Vue
     *     const studentRepository = inject('studentRepository')
     *   Spring 通过构造函数自动完成这个"注入"动作。
     *
     * 【好处】解耦 + 易测试（测试时可以传入 mock 的 Repository）
     */
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    /**
     * 查询全部学生
     * 直接调用 Repository 继承的方法，无需自己实现
     */
    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    /**
     * 按 ID 查询
     * 返回 Optional<Student> —— 防止空指针的容器（类似前端的 null | Student）
     */
    public Optional<Student> findById(Long id) {
        return studentRepository.findById(id);
    }

    /**
     * 按关键字查询：关键字为空时返回全部
     * 这是一个简单的业务逻辑示例
     */
    public List<Student> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return studentRepository.findAll();
        }
        String k = keyword.trim();
        return studentRepository.findByNameContainingIgnoreCaseOrSchoolContainingIgnoreCase(k, k);
    }

    /**
     * 多条件分页查询，供前端表格调用
     *
     * 【分页参数说明】
     *   前端习惯：页码从 1 开始（第 1 页、第 2 页...）
     *   Spring 习惯：页码从 0 开始（第 0 页、第 1 页...）
     *   所以要 pageNum - 1 做转换
     */
    public Page<Student> pageSearch(StudentQueryDTO query) {
        // 页码容错：非法值统一回退到第 1 页、每页 10 条
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1 ? 10 : query.getPageSize();
        // PageRequest.of(页码, 每页条数, 排序规则) —— 按 id 倒序（最新的在前面）
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "id"));
        // Specification —— 动态拼接 WHERE 条件（根据 query 里哪些字段不为空决定拼哪些条件）
        Specification<Student> spec = StudentSpecification.build(query);
        return studentRepository.findAll(spec, pageable);
    }

    /**
     * 【@Transactional —— 事务注解】
     *
     * 事务 = 一组数据库操作"要么全部成功，要么全部失败"（原子性）
     * 如果方法执行中途抛异常，所有数据库操作自动回滚，不会出现"一半成功一半失败"
     *
     * 【前端类比】
     *   类似数据库版的 Promise.all + 失败回滚：
     *     try { await db.begin(); ...; await db.commit(); }
     *     catch { await db.rollback(); }
     *   @Transactional 自动帮你完成这个 try-catch-rollback 流程
     */
    @Transactional
    public Student create(StudentDTO dto) {
        // DTO → Entity 的转换（相当于前端把表单数据整理成提交给后端的 payload）
        Student student = new Student();
        student.setName(dto.getName());
        student.setAge(dto.getAge());
        student.setEmail(dto.getEmail());
        student.setSchool(dto.getSchool());
        return studentRepository.save(student);
    }

    /**
     * 更新学生
     *
     * 【Optional.map 的用法】
     *   findById(id) 返回 Optional<Student>
     *   .map(existing -> {...}) —— 如果查到了，就执行括号里的逻辑并返回新 Optional
     *                           —— 如果没查到，直接返回空 Optional
     *   相当于前端的：
     *     const student = await findById(id)
     *     if (student) { ...更新...; return updated } else { return null }
     */
    @Transactional
    public Optional<Student> update(Long id, StudentDTO dto) {
        return studentRepository.findById(id).map(existing -> {
            existing.setName(dto.getName());
            existing.setAge(dto.getAge());
            existing.setEmail(dto.getEmail());
            existing.setSchool(dto.getSchool());
            return studentRepository.save(existing);
        });
    }

    /**
     * 删除学生
     * 先判断是否存在，存在才删除，返回是否删除成功
     */
    @Transactional
    public boolean delete(Long id) {
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
