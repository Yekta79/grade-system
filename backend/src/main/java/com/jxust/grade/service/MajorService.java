package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Major;
import com.jxust.grade.mapper.MajorMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 专业管理业务
 */
@Service
public class MajorService {

    private final MajorMapper mapper;

    public MajorService(MajorMapper mapper) {
        this.mapper = mapper;
    }

    public PageResult<Major> page(PageQuery query, Long deptId) {
        return PageResult.of(mapper.count(query.getLikeKeyword(), deptId),
                mapper.page(query.getLikeKeyword(), deptId, query.getOffset(), query.getLimit()));
    }

    public List<Major> listAll() {
        return mapper.listAll();
    }

    public void save(Major major) {
        if (major.getMajorName() == null || major.getMajorName().isBlank()) {
            throw new BusinessException("专业名称不能为空");
        }
        if (major.getDeptId() == null) {
            throw new BusinessException("请选择所属院系");
        }
        if (major.getId() == null) {
            mapper.insert(major);
        } else {
            mapper.update(major);
        }
    }

    public void delete(Long id) {
        if (mapper.countClazz(id) > 0) {
            throw new BusinessException("该专业下还有班级，无法删除");
        }
        mapper.delete(id);
    }
}
