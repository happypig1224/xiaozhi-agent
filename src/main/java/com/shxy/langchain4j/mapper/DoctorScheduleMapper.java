package com.shxy.langchain4j.mapper;

import com.shxy.langchain4j.entity.DoctorSchedule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 33046
* @description 针对表【doctor_schedule(医生排班信息表)】的数据库操作Mapper
* @createDate 2026-01-04 13:18:33
* @Entity com.shxy.langchain4j.entity.DoctorSchedule
*/
@Mapper
public interface DoctorScheduleMapper extends BaseMapper<DoctorSchedule> {

}




