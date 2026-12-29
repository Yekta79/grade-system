package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Department;
import com.jxust.grade.mapper.DepartmentMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 院系管理业务
 */
@Service
public class DepartmentService {

    private final DepartmentMapper mapper;

    public DepartmentService(DepartmentMapper mapper) {
        this.mapper = mapper;
    }

    public PageResult<Department> page(PageQuery query) {
        List<Department> list = mapper.page(query.getLikeKeyword(), query.getOffset(), query.getLimit());
        return PageResult.of(mapper.count(query.getLikeKeyword()), list);
    }

    public List<Department> listAll() {
        return mapper.listAll();
    }

    public void save(Department dept) {
        validate(dept);
        if (dept.getId() == null) {
            mapper.insert(dept);
        } else {
            mapper.update(dept);
        }
    }

    public void delete(Long id) {
        if (mapper.countMajor(id) > 0) {
            throw new BusinessException("该院系下还有专业，无法删除");
        }
        mapper.delete(id);
    }

    private void validate(Department dept) {
        if (dept.getDeptName() == null || dept.getDeptName().isBlank()) {
            throw new BusinessException("院系名称不能为空");
        }
        if (dept.getDeptCode() == null || dept.getDeptCode().isBlank()) {
            throw new BusinessException("院系编码不能为空");
        }
    }
}
