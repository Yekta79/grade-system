package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Student;
import com.jxust.grade.mapper.StudentMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 学生管理业务：新增学生时自动开通登录账号
 */
@Service
public class StudentService {

    private final StudentMapper mapper;
    private final AuthService authService;

    public StudentService(StudentMapper mapper, AuthService authService) {
        this.mapper = mapper;
        this.authService = authService;
    }

    public PageResult<Student> page(PageQuery query, Long clazzId) {
        return PageResult.of(mapper.count(query.getLikeKeyword(), clazzId),
                mapper.page(query.getLikeKeyword(), clazzId, query.getOffset(), query.getLimit()));
    }

    public Student findById(Long id) {
        Student student = mapper.findById(id);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        return student;
    }

    public void save(Student student) {
        if (student.getClazzId() == null) {
            throw new BusinessException("请选择所属班级");
        }
        Student exist = mapper.findByNo(student.getStudentNo());
        if (exist != null && !exist.getId().equals(student.getId())) {
            throw new BusinessException("学号 " + student.getStudentNo() + " 已存在");
        }
        if (student.getStatus() == null) {
            student.setStatus("在读");
        }
        if (student.getId() == null) {
            mapper.insert(student);
            authService.createAccount(student.getStudentNo(), student.getName(), "STUDENT", student.getId());
        } else {
            mapper.update(student);
        }
    }

    public void delete(Long id) {
        mapper.delete(id);
        authService.deleteAccount("STUDENT", id);
    }

    public List<Student> listByClazz(Long clazzId) {
        return mapper.listByClazz(clazzId);
    }
}
