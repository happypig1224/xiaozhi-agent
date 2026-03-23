package com.shxy.langchain4j;

import com.shxy.langchain4j.entity.Appointment;
import com.shxy.langchain4j.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AppointmentServiceTest {
    @Autowired
    private AppointmentService appointmentService;

    @Test
    void testSave() {
        Appointment appointment = new Appointment();
        appointment.setUsername("小呆呆");
        appointment.setIdCard("4526647284756234");
        appointment.setDepartment("口腔科");
        appointment.setDate("2025-12-31");
        appointment.setTime("上午");
        appointment.setDoctorName("许医生");
        appointmentService.save(appointment);
    }

    @Test
    void testGetOne() {
        Appointment appointment = new Appointment();
        appointment.setUsername("小呆呆");
        appointment.setIdCard("4526647284756234");
        appointment.setDepartment("口腔科");
        appointment.setDate("2025-12-31");
        appointment.setTime("上午");
        Appointment one = appointmentService.getOne(appointment);
        System.out.println(one);
    }

    @Test
    void testRemoveById() {
        appointmentService.removeById(1L);
    }
}