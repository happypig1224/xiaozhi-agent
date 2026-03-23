package com.shxy.langchain4j.service;

import com.shxy.langchain4j.entity.Appointment;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 33046
* @description 针对表【appointment】的数据库操作Service
* @createDate 2026-01-03 20:08:15
*/
public interface AppointmentService extends IService<Appointment> {
    Appointment getOne(Appointment appointment);
}
