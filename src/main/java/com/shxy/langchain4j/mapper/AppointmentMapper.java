package com.shxy.langchain4j.mapper;

import com.shxy.langchain4j.entity.Appointment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 33046
* @description 针对表【appointment】的数据库操作Mapper
* @createDate 2026-01-03 20:08:15
* @Entity com.shxy.langchain4j.entity.Appointment
*/
@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {

}




