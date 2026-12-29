-- ============================================================
-- 大学成绩管理系统 数据库建表脚本
-- 数据库：MySQL 8.0    字符集：utf8mb4
-- 执行方式：mysql -uroot -p < schema.sql
-- ============================================================

DROP DATABASE IF EXISTS grade_system;
CREATE DATABASE grade_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE grade_system;

-- ------------------------------------------------------------
-- 1. 院系表
-- ------------------------------------------------------------
CREATE TABLE department (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    dept_code   VARCHAR(20)  NOT NULL COMMENT '院系编码',
    dept_name   VARCHAR(50)  NOT NULL COMMENT '院系名称',
    dean        VARCHAR(30)           COMMENT '院长',
    phone       VARCHAR(20)           COMMENT '联系电话',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dept_code (dept_code)
) ENGINE = InnoDB COMMENT = '院系表';

-- ------------------------------------------------------------
-- 2. 专业表
-- ------------------------------------------------------------
CREATE TABLE major (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    major_code  VARCHAR(20) NOT NULL COMMENT '专业编码',
    major_name  VARCHAR(50) NOT NULL COMMENT '专业名称',
    dept_id     BIGINT      NOT NULL COMMENT '所属院系',
    degree      VARCHAR(10)          COMMENT '授予学位',
    duration    INT         DEFAULT 4 COMMENT '学制（年）',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_major_code (major_code),
    KEY idx_major_dept (dept_id),
    CONSTRAINT fk_major_dept FOREIGN KEY (dept_id) REFERENCES department (id)
) ENGINE = InnoDB COMMENT = '专业表';

-- ------------------------------------------------------------
-- 3. 班级表
-- ------------------------------------------------------------
CREATE TABLE clazz (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    class_code  VARCHAR(20) NOT NULL COMMENT '班级编码',
    class_name  VARCHAR(50) NOT NULL COMMENT '班级名称',
    major_id    BIGINT      NOT NULL COMMENT '所属专业',
    grade_year  INT         NOT NULL COMMENT '年级（入学年份）',
    counselor   VARCHAR(30)          COMMENT '辅导员',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_class_code (class_code),
    KEY idx_class_major (major_id),
    CONSTRAINT fk_class_major FOREIGN KEY (major_id) REFERENCES major (id)
) ENGINE = InnoDB COMMENT = '班级表';

-- ------------------------------------------------------------
-- 4. 学生表
-- ------------------------------------------------------------
CREATE TABLE student (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_no  VARCHAR(20) NOT NULL COMMENT '学号',
    name        VARCHAR(30) NOT NULL COMMENT '姓名',
    gender      VARCHAR(4)  DEFAULT '男' COMMENT '性别',
    clazz_id    BIGINT      NOT NULL COMMENT '所属班级',
    enroll_year INT                  COMMENT '入学年份',
    birthday    DATE                 COMMENT '出生日期',
    phone       VARCHAR(20)          COMMENT '联系电话',
    email       VARCHAR(60)          COMMENT '电子邮箱',
    status      VARCHAR(10) DEFAULT '在读' COMMENT '学籍状态：在读/休学/毕业',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_student_class (clazz_id),
    CONSTRAINT fk_student_class FOREIGN KEY (clazz_id) REFERENCES clazz (id)
) ENGINE = InnoDB COMMENT = '学生表';

-- ------------------------------------------------------------
-- 5. 教师表
-- ------------------------------------------------------------
CREATE TABLE teacher (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    teacher_no  VARCHAR(20) NOT NULL COMMENT '工号',
    name        VARCHAR(30) NOT NULL COMMENT '姓名',
    gender      VARCHAR(4)  DEFAULT '男' COMMENT '性别',
    title       VARCHAR(20)          COMMENT '职称',
    dept_id     BIGINT      NOT NULL COMMENT '所属院系',
    phone       VARCHAR(20)          COMMENT '联系电话',
    email       VARCHAR(60)          COMMENT '电子邮箱',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_teacher_no (teacher_no),
    KEY idx_teacher_dept (dept_id),
    CONSTRAINT fk_teacher_dept FOREIGN KEY (dept_id) REFERENCES department (id)
) ENGINE = InnoDB COMMENT = '教师表';

-- ------------------------------------------------------------
-- 6. 课程表
-- ------------------------------------------------------------
CREATE TABLE course (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_code VARCHAR(20) NOT NULL COMMENT '课程号',
    course_name VARCHAR(60) NOT NULL COMMENT '课程名称',
    credit      DECIMAL(3, 1) NOT NULL COMMENT '学分',
    hours       INT                  COMMENT '学时',
    course_type VARCHAR(10) DEFAULT '必修' COMMENT '课程性质：必修/选修/实践',
    dept_id     BIGINT               COMMENT '开课院系',
    status      TINYINT     DEFAULT 1 COMMENT '状态：1启用 0停用',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_code (course_code),
    KEY idx_course_dept (dept_id),
    CONSTRAINT fk_course_dept FOREIGN KEY (dept_id) REFERENCES department (id)
) ENGINE = InnoDB COMMENT = '课程表';

-- ------------------------------------------------------------
-- 7. 学期表
-- ------------------------------------------------------------
CREATE TABLE semester (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    semester_code VARCHAR(20) NOT NULL COMMENT '学期编码，如 2025-2026-1',
    semester_name VARCHAR(40) NOT NULL COMMENT '学期名称',
    start_date    DATE        NOT NULL COMMENT '开始日期',
    end_date      DATE        NOT NULL COMMENT '结束日期',
    is_current    TINYINT     DEFAULT 0 COMMENT '是否当前学期：1是 0否',
    PRIMARY KEY (id),
    UNIQUE KEY uk_semester_code (semester_code)
) ENGINE = InnoDB COMMENT = '学期表';

-- ------------------------------------------------------------
-- 8. 教学任务表（排课记录）
-- ------------------------------------------------------------
CREATE TABLE teaching_task (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    semester_id BIGINT      NOT NULL COMMENT '学期',
    course_id   BIGINT      NOT NULL COMMENT '课程',
    teacher_id  BIGINT      NOT NULL COMMENT '任课教师',
    clazz_id    BIGINT      NOT NULL COMMENT '授课班级',
    class_time  VARCHAR(60)          COMMENT '上课时间，如 周一 1-2节',
    classroom   VARCHAR(40)          COMMENT '上课地点',
    status      TINYINT     DEFAULT 1 COMMENT '状态：1正常 0停开',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_task (semester_id, course_id, teacher_id, clazz_id),
    KEY idx_task_teacher (teacher_id),
    KEY idx_task_class (clazz_id),
    CONSTRAINT fk_task_semester FOREIGN KEY (semester_id) REFERENCES semester (id),
    CONSTRAINT fk_task_course FOREIGN KEY (course_id) REFERENCES course (id),
    CONSTRAINT fk_task_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id),
    CONSTRAINT fk_task_class FOREIGN KEY (clazz_id) REFERENCES clazz (id)
) ENGINE = InnoDB COMMENT = '教学任务表';

-- ------------------------------------------------------------
-- 9. 成绩表
-- ------------------------------------------------------------
CREATE TABLE score (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    task_id      BIGINT      NOT NULL COMMENT '教学任务',
    student_id   BIGINT      NOT NULL COMMENT '学生',
    usual_score  DECIMAL(4, 1) COMMENT '平时成绩',
    exam_score   DECIMAL(4, 1) COMMENT '期末成绩',
    total_score  DECIMAL(4, 1) COMMENT '总评成绩 = 平时×30% + 期末×70%',
    grade_point  DECIMAL(2, 1) COMMENT '绩点（五分制）',
    status       TINYINT     DEFAULT 0 COMMENT '状态：0暂存 1已提交',
    submit_time  DATETIME             COMMENT '提交时间',
    update_time  DATETIME             COMMENT '最后修改时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_score (task_id, student_id),
    KEY idx_score_student (student_id),
    CONSTRAINT fk_score_task FOREIGN KEY (task_id) REFERENCES teaching_task (id),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student (id)
) ENGINE = InnoDB COMMENT = '成绩表';

-- ------------------------------------------------------------
-- 10. 系统用户表
-- ------------------------------------------------------------
CREATE TABLE sys_user (
    id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    username        VARCHAR(30) NOT NULL COMMENT '登录账号（管理员账号/学号/工号）',
    password        VARCHAR(120) NOT NULL COMMENT '密码密文（PBKDF2 + 盐）',
    real_name       VARCHAR(30) NOT NULL COMMENT '真实姓名',
    role            VARCHAR(10) NOT NULL COMMENT '角色：ADMIN/TEACHER/STUDENT',
    ref_id          BIGINT               COMMENT '关联学生或教师ID',
    status          TINYINT     DEFAULT 1 COMMENT '状态：1正常 0停用',
    last_login_time DATETIME             COMMENT '最后登录时间',
    create_time     DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB COMMENT = '系统用户表';

-- 常用统计视图：学生课程成绩明细（供统计分析使用）
CREATE OR REPLACE VIEW v_score_detail AS
SELECT sc.id,
       sc.task_id,
       sc.student_id,
       s.student_no,
       s.name        AS student_name,
       cl.class_name,
       m.major_name,
       d.dept_name,
       c.course_name,
       c.course_code,
       c.credit,
       c.course_type,
       te.name       AS teacher_name,
       se.semester_name,
       sc.usual_score,
       sc.exam_score,
       sc.total_score,
       sc.grade_point,
       sc.status
FROM score sc
         JOIN student s ON sc.student_id = s.id
         JOIN clazz cl ON s.clazz_id = cl.id
         JOIN major m ON cl.major_id = m.id
         JOIN department d ON m.dept_id = d.id
         JOIN teaching_task t ON sc.task_id = t.id
         JOIN course c ON t.course_id = c.id
         JOIN teacher te ON t.teacher_id = te.id
         JOIN semester se ON t.semester_id = se.id;
