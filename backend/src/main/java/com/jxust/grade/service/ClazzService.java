package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Clazz;
import com.jxust.grade.mapper.ClazzMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 班级管理业务
 */
@Service
public class ClazzService {

    private final ClazzMapper mapper;

    public ClazzService(ClazzMapper mapper) {
        this.mapper = mapper;
    }

    public PageResult<Clazz> page(PageQuery query, Long majorId) {
        return PageResult.of(mapper.count(query.getLikeKeyword(), majorId),
                mapper.page(query.getLikeKeyword(), majorId, query.getOffset(), query.getLimit()));
    }

    public List<Clazz> listAll() {
        return mapper.listAll();
    }

    public void save(Clazz clazz) {
        if (clazz.getClassName() == null || clazz.getClassName().isBlank()) {
            throw new BusinessException("班级名称不能为空");
        }
        if (clazz.getMajorId() == null) {
            throw new BusinessException("请选择所属专业");
        }
        if (clazz.getId() == null) {
            mapper.insert(clazz);
        } else {
            mapper.update(clazz);
        }
    }

    public void delete(Long id) {
        if (mapper.countStudent(id) > 0) {
            throw new BusinessException("该班级下还有学生，无法删除");
        }
        mapper.delete(id);
    }
}
