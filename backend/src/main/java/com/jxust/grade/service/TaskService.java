package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.TeachingTask;
import com.jxust.grade.mapper.TaskMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 教学任务（排课）业务
 */
@Service
public class TaskService {

    private final TaskMapper mapper;

    public TaskService(TaskMapper mapper) {
        this.mapper = mapper;
    }

    public PageResult<TeachingTask> page(PageQuery query, Long semesterId, Long teacherId, Long clazzId) {
        return PageResult.of(mapper.count(query.getLikeKeyword(), semesterId, teacherId, clazzId),
                mapper.page(query.getLikeKeyword(), semesterId, teacherId, clazzId,
                        query.getOffset(), query.getLimit()));
    }

    public TeachingTask findById(Long id) {
        TeachingTask task = mapper.findById(id);
        if (task == null) {
            throw new BusinessException("教学任务不存在");
        }
        return task;
    }

    public List<TeachingTask> listByTeacher(Long teacherId) {
        return mapper.listByTeacher(teacherId);
    }

    public void save(TeachingTask task) {
        int dup = mapper.countDuplicate(task.getSemesterId(), task.getCourseId(),
                task.getTeacherId(), task.getClazzId());
        if (task.getId() == null) {
            if (dup > 0) {
                throw new BusinessException("该学期已存在相同的开课任务");
            }
            mapper.insert(task);
        } else {
            TeachingTask old = findById(task.getId());
            if (dup > 0 && !old.getCourseId().equals(task.getCourseId())) {
                throw new BusinessException("该学期已存在相同的开课任务");
            }
            mapper.update(task);
        }
    }

    public void delete(Long id) {
        if (mapper.countScore(id) > 0) {
            throw new BusinessException("该教学任务已录入成绩，无法删除，请先清理成绩数据");
        }
        mapper.delete(id);
    }
}
