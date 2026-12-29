package com.jxust.grade.mapper;

import com.jxust.grade.entity.Clazz;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 班级持久层
 */
@Mapper
public interface ClazzMapper {

    String BASE = "select c.*, m.major_name, d.dept_name, " +
            "(select count(*) from student s where s.clazz_id = c.id) as student_count " +
            "from clazz c left join major m on c.major_id = m.id left join department d on m.dept_id = d.id ";

    @Select("""
            <script>
            """ + BASE + """
            <where>
              <if test="kw != null">and (c.class_name like #{kw} or c.class_code like #{kw})</if>
              <if test="majorId != null">and c.major_id = #{majorId}</if>
            </where>
            order by c.class_code
            limit #{offset}, #{limit}
            </script>
            """)
    List<Clazz> page(@Param("kw") String kw, @Param("majorId") Long majorId,
                     @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            <script>
            select count(*) from clazz c
            <where>
              <if test="kw != null">and (c.class_name like #{kw} or c.class_code like #{kw})</if>
              <if test="majorId != null">and c.major_id = #{majorId}</if>
            </where>
            </script>
            """)
    long count(@Param("kw") String kw, @Param("majorId") Long majorId);

    @Select(BASE + "order by c.class_code")
    List<Clazz> listAll();

    @Select(BASE + "where c.id = #{id}")
    Clazz findById(Long id);

    @Insert("insert into clazz(class_code, class_name, major_id, grade_year, counselor, create_time) " +
            "values(#{classCode}, #{className}, #{majorId}, #{gradeYear}, #{counselor}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Clazz clazz);

    @Update("update clazz set class_code = #{classCode}, class_name = #{className}, major_id = #{majorId}, " +
            "grade_year = #{gradeYear}, counselor = #{counselor} where id = #{id}")
    int update(Clazz clazz);

    @Delete("delete from clazz where id = #{id}")
    int delete(Long id);

    @Select("select count(*) from student where clazz_id = #{id}")
    int countStudent(Long id);
}
