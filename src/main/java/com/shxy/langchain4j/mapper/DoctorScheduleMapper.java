package com.shxy.langchain4j.mapper;

import com.shxy.langchain4j.entity.DoctorSchedule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
* @author 33046
* @description 针对表【doctor_schedule(医生排班信息表)】的数据库操作Mapper
* @createDate 2026-01-04 13:18:33
* @Entity com.shxy.langchain4j.entity.DoctorSchedule
*/
@Mapper
public interface DoctorScheduleMapper extends BaseMapper<DoctorSchedule> {

    @Update("UPDATE doctor_schedule SET booked_count = booked_count + 1, remaining_count = remaining_count - 1 WHERE id = #{id} AND remaining_count > 0")
    int decrementRemainingCount(@Param("id") Integer id);

    @Update("UPDATE doctor_schedule SET booked_count = booked_count - 1, remaining_count = remaining_count + 1 WHERE id = #{id} AND booked_count > 0")
    int incrementRemainingCount(@Param("id") Integer id);
}




