package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.ScoreRule;
import com.jxust.grade.dto.ScoreSaveDTO;
import com.jxust.grade.entity.Score;
import com.jxust.grade.entity.TeachingTask;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.mapper.TaskMapper;
import com.jxust.grade.security.LoginUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 成绩业务：成绩录入、提交锁定、学生查询
 * 核心规则：教师只能录入本人教学任务的成绩；提交后锁定，需管理员解锁
 */
@Service
public class ScoreService {

    private final ScoreMapper scoreMapper;
    private final TaskMapper taskMapper;

    public ScoreService(ScoreMapper scoreMapper, TaskMapper taskMapper) {
        this.scoreMapper = scoreMapper;
        this.taskMapper = taskMapper;
    }

    /** 按教学任务查询学生成绩清单（含未录入学生） */
    public List<Score> listByTask(Long taskId, LoginUser user) {
        TeachingTask task = taskMapper.findById(taskId);
        if (task == null) {
            throw new BusinessException("教学任务不存在");
        }
        checkTeacher(task, user);
        return scoreMapper.listByTask(taskId);
    }

    /** 批量暂存成绩，自动计算总评与绩点 */
    @Transactional
    public void saveBatch(ScoreSaveDTO dto, LoginUser user) {
        TeachingTask task = taskMapper.findById(dto.getTaskId());
        if (task == null) {
            throw new BusinessException("教学任务不存在");
        }
        checkTeacher(task, user);
        if (scoreMapper.countDraft(dto.getTaskId()) == 0 && task.getSubmittedCount() != null
                && task.getSubmittedCount() > 0) {
            throw new BusinessException("该教学任务成绩已提交，如需修改请联系管理员解锁");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException("没有需要保存的成绩");
        }
        for (ScoreSaveDTO.Item item : dto.getItems()) {
            if (item.getUsualScore() == null || item.getExamScore() == null) {
                continue;
            }
            checkRange(item.getUsualScore(), "平时成绩");
            checkRange(item.getExamScore(), "期末成绩");
            Score score = new Score();
            score.setTaskId(dto.getTaskId());
            score.setStudentId(item.getStudentId());
            score.setUsualScore(item.getUsualScore());
            score.setExamScore(item.getExamScore());
            BigDecimal total = ScoreRule.total(item.getUsualScore(), item.getExamScore());
            score.setTotalScore(total);
            score.setGradePoint(ScoreRule.gradePoint(total));
            score.setStatus(0);
            scoreMapper.upsert(score);
        }
    }

    /** 提交成绩：提交后学生可查询，教师不可再修改 */
    @Transactional
    public void submit(Long taskId, LoginUser user) {
        TeachingTask task = taskMapper.findById(taskId);
        if (task == null) {
            throw new BusinessException("教学任务不存在");
        }
        checkTeacher(task, user);
        if (task.getSubmittedCount() != null && task.getSubmittedCount() > 0) {
            throw new BusinessException("该成绩已提交，请勿重复操作");
        }
        int recorded = taskMapper.countScore(taskId);
        int students = task.getStudentCount() == null ? 0 : task.getStudentCount();
        if (recorded < students) {
            throw new BusinessException("还有 " + (students - recorded) + " 名学生未录入成绩，无法提交");
        }
        scoreMapper.submitByTask(taskId);
    }

    /** 管理员解锁已提交的成绩 */
    @Transactional
    public void unlock(Long taskId) {
        scoreMapper.unlockByTask(taskId);
    }

    /** 学生查询本人成绩 */
    public List<Score> listByStudent(Long studentId, Long semesterId) {
        return scoreMapper.listByStudent(studentId, semesterId);
    }

    public Map<String, Object> studentSummary(Long studentId) {
        return scoreMapper.studentSummary(studentId);
    }

    public List<Map<String, Object>> semesterTrend(Long studentId) {
        return scoreMapper.semesterTrend(studentId);
    }

    private void checkTeacher(TeachingTask task, LoginUser user) {
        if ("ADMIN".equals(user.getRole())) {
            return;
        }
        if (!"TEACHER".equals(user.getRole()) || !task.getTeacherId().equals(user.getRefId())) {
            throw new BusinessException(403, "只能操作本人任教的教学任务");
        }
    }

    private void checkRange(BigDecimal value, String label) {
        if (value.signum() < 0 || value.compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessException(label + "必须在 0-100 之间");
        }
    }
}
