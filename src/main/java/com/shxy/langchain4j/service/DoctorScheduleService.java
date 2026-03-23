package com.shxy.langchain4j.service;

import com.shxy.langchain4j.entity.DoctorSchedule;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author 33046
* @description 针对表【doctor_schedule(医生排班信息表)】的数据库操作Service
* @createDate 2026-01-04 13:18:33
*/
public interface DoctorScheduleService extends IService<DoctorSchedule> {

    DoctorSchedule getDoctorByName(String doctorName);
    DoctorSchedule getScheduleByDoctorName(String departmentName, String scheduleDate, String scheduleTime, String doctorName);
    List<DoctorSchedule> getScheduleByCriteria(String name, String date, String time, Object o);
}
