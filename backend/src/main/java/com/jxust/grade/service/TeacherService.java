package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.mapper.TaskMapper;
import com.jxust.grade.mapper.TeacherMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 教师管理业务：新增教师时自动开通登录账号
 */
@Service
public class TeacherService {

    private final TeacherMapper mapper;
    private final TaskMapper taskMapper;
    private final AuthService authService;

    public TeacherService(TeacherMapper mapper, TaskMapper taskMapper, AuthService authService) {
        this.mapper = mapper;
        this.taskMapper = taskMapper;
        this.authService = authService;
    }

    public PageResult<Teacher> page(PageQuery query, Long deptId) {
        return PageResult.of(mapper.count(query.getLikeKeyword(), deptId),
                mapper.page(query.getLikeKeyword(), deptId, query.getOffset(), query.getLimit()));
    }

    public List<Teacher> listAll() {
        return mapper.listAll();
    }

    public void save(Teacher teacher) {
        if (teacher.getDeptId() == null) {
            throw new BusinessException("请选择所属院系");
        }
        if (teacher.getId() == null) {
            mapper.insert(teacher);
            authService.createAccount(teacher.getTeacherNo(), teacher.getName(), "TEACHER", teacher.getId());
        } else {
            mapper.update(teacher);
        }
    }

    public void delete(Long id) {
        if (taskMapper.countByTeacher(id) > 0) {
            throw new BusinessException("该教师存在开课任务，无法删除");
        }
        mapper.delete(id);
        authService.deleteAccount("TEACHER", id);
    }
}
