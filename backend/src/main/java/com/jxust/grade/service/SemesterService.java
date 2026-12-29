package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.mapper.SemesterMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 学期管理业务：全库只能有一个当前学期
 */
@Service
public class SemesterService {

    private final SemesterMapper mapper;

    public SemesterService(SemesterMapper mapper) {
        this.mapper = mapper;
    }

    public List<Semester> listAll() {
        return mapper.listAll();
    }

    public Semester current() {
        return mapper.findCurrent();
    }

    @Transactional
    public void save(Semester semester) {
        if (semester.getSemesterName() == null || semester.getSemesterName().isBlank()) {
            throw new BusinessException("学期名称不能为空");
        }
        if (semester.getIsCurrent() == null) {
            semester.setIsCurrent(0);
        }
        if (semester.getIsCurrent() == 1) {
            mapper.clearCurrent();
        }
        if (semester.getId() == null) {
            mapper.insert(semester);
        } else {
            mapper.update(semester);
        }
    }

    @Transactional
    public void setCurrent(Long id) {
        mapper.clearCurrent();
        mapper.setCurrent(id);
    }

    public void delete(Long id) {
        if (mapper.countTask(id) > 0) {
            throw new BusinessException("该学期已安排教学任务，无法删除");
        }
        mapper.delete(id);
    }
}
