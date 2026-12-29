package com.jxust.grade.mapper;

import com.jxust.grade.entity.Semester;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 学期持久层
 */
@Mapper
public interface SemesterMapper {

    @Select("select * from semester order by start_date desc")
    List<Semester> listAll();

    @Select("select * from semester where id = #{id}")
    Semester findById(Long id);

    @Select("select * from semester where is_current = 1 limit 1")
    Semester findCurrent();

    @Insert("insert into semester(semester_code, semester_name, start_date, end_date, is_current) " +
            "values(#{semesterCode}, #{semesterName}, #{startDate}, #{endDate}, #{isCurrent})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Semester semester);

    @Update("update semester set semester_code = #{semesterCode}, semester_name = #{semesterName}, " +
            "start_date = #{startDate}, end_date = #{endDate}, is_current = #{isCurrent} where id = #{id}")
    int update(Semester semester);

    @Delete("delete from semester where id = #{id}")
    int delete(Long id);

    @Update("update semester set is_current = 0")
    int clearCurrent();

    @Update("update semester set is_current = 1 where id = #{id}")
    int setCurrent(Long id);

    @Select("select count(*) from teaching_task where semester_id = #{id}")
    int countTask(Long id);
}
