package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Course;
import com.jxust.grade.mapper.CourseMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 课程管理业务
 */
@Service
public class CourseService {

    private final CourseMapper mapper;

    public CourseService(CourseMapper mapper) {
        this.mapper = mapper;
    }

    public PageResult<Course> page(PageQuery query, String courseType) {
        return PageResult.of(mapper.count(query.getLikeKeyword(), courseType),
                mapper.page(query.getLikeKeyword(), courseType, query.getOffset(), query.getLimit()));
    }

    public List<Course> listAll() {
        return mapper.listAll();
    }

    public void save(Course course) {
        if (course.getCredit() == null || course.getCredit().signum() <= 0) {
            throw new BusinessException("学分必须大于 0");
        }
        if (course.getStatus() == null) {
            course.setStatus(1);
        }
        if (course.getId() == null) {
            mapper.insert(course);
        } else {
            mapper.update(course);
        }
    }

    public void delete(Long id) {
        if (mapper.countTask(id) > 0) {
            throw new BusinessException("该课程已被排课，无法删除");
        }
        mapper.delete(id);
    }
}
