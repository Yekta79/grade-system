package com.jxust.grade.service;

import com.jxust.grade.entity.Semester;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.mapper.StatsMapper;
import com.jxust.grade.mapper.SemesterMapper;
import com.jxust.grade.mapper.ClazzMapper;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.security.LoginUser;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计分析业务：按角色组装首页仪表盘数据
 */
@Service
public class StatsService {

    private final StatsMapper statsMapper;
    private final ScoreMapper scoreMapper;
    private final SemesterMapper semesterMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;
    private final ClazzMapper clazzMapper;
    private final TaskService taskService;

    public StatsService(StatsMapper statsMapper, ScoreMapper scoreMapper, SemesterMapper semesterMapper,
                        StudentMapper studentMapper, TeacherMapper teacherMapper, CourseMapper courseMapper,
                        ClazzMapper clazzMapper, TaskService taskService) {
        this.statsMapper = statsMapper;
        this.scoreMapper = scoreMapper;
        this.semesterMapper = semesterMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.courseMapper = courseMapper;
        this.clazzMapper = clazzMapper;
        this.taskService = taskService;
    }

    public Map<String, Object> dashboard(LoginUser user) {
        return switch (user.getRole()) {
            case "ADMIN" -> adminDashboard();
            case "TEACHER" -> teacherDashboard(user.getRefId());
            default -> studentDashboard(user.getRefId());
        };
    }

    private Map<String, Object> adminDashboard() {
        Semester current = semesterMapper.findCurrent();
        Long sid = current == null ? null : current.getId();
        long expected = statsMapper.expectedRecords(sid);
        long submitted = statsMapper.submittedRecords(sid);

        Map<String, Object> data = new HashMap<>();
        data.put("studentCount", studentMapper.count(null, null));
        data.put("teacherCount", teacherMapper.count(null, null));
        data.put("courseCount", courseMapper.count(null, null));
        data.put("clazzCount", clazzMapper.count(null, null));
        data.put("taskCount", taskService.page(newQuery(), sid, null, null).getTotal());
        data.put("submitted", submitted);
        data.put("expected", expected);
        data.put("submitRate", expected == 0 ? 0 : Math.round(submitted * 1000.0 / expected) / 10.0);
        data.put("semesterName", current == null ? "未设置" : current.getSemesterName());
        data.put("majorStat", statsMapper.majorStat());
        data.put("semesterStat", statsMapper.semesterStat());
        data.put("courseStat", statsMapper.courseStat(sid));
        data.put("gpaRank", statsMapper.gpaRank(sid, 10));
        return data;
    }

    private Map<String, Object> teacherDashboard(Long teacherId) {
        Map<String, Object> data = new HashMap<>(statsMapper.teacherSummary(teacherId));
        data.put("courseAvg", statsMapper.teacherCourseAvg(teacherId));
        data.put("tasks", taskService.listByTeacher(teacherId));
        return data;
    }

    private Map<String, Object> studentDashboard(Long studentId) {
        Semester current = semesterMapper.findCurrent();
        Long sid = current == null ? null : current.getId();
        Map<String, Object> data = new HashMap<>();
        data.putAll(scoreMapper.studentSummary(studentId));
        data.put("semesterName", current == null ? "" : current.getSemesterName());
        data.put("semesterTrend", scoreMapper.semesterTrend(studentId));
        if (sid != null) {
            data.put("currentCourses", statsMapper.studentCourseScore(studentId, sid));
        }
        return data;
    }

    public Map<String, Object> taskStat(Long taskId) {
        return statsMapper.taskDistribution(taskId);
    }

    public List<Map<String, Object>> classRank(Long clazzId, Long semesterId) {
        return statsMapper.classRank(clazzId, semesterId);
    }

    public List<Map<String, Object>> majorStat() {
        return statsMapper.majorStat();
    }

    public List<Map<String, Object>> semesterStat() {
        return statsMapper.semesterStat();
    }

    public List<Map<String, Object>> courseStat(Long semesterId) {
        return statsMapper.courseStat(semesterId);
    }

    public List<Map<String, Object>> gpaRank(Long semesterId, int limit) {
        return statsMapper.gpaRank(semesterId, limit);
    }

    private com.jxust.grade.common.PageQuery newQuery() {
        com.jxust.grade.common.PageQuery q = new com.jxust.grade.common.PageQuery();
        q.setPage(1);
        q.setSize(1);
        return q;
    }
}
