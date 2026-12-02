package com.shxy.langchain4j.tools;

import com.shxy.langchain4j.entity.Appointment;
import com.shxy.langchain4j.entity.DoctorSchedule;
import com.shxy.langchain4j.mapper.DoctorScheduleMapper;
import com.shxy.langchain4j.service.AppointmentService;
import com.shxy.langchain4j.service.DoctorScheduleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentToolsTest {

    @Mock
    private AppointmentService appointmentService;

    @Mock
    private DoctorScheduleService doctorScheduleService;

    @Mock
    private DoctorScheduleMapper doctorScheduleMapper;

    @InjectMocks
    private AppointmentTools appointmentTools;

    @Test
    void bookAppointment_success() {
        Appointment appointment = new Appointment();
        appointment.setUsername("张三");
        appointment.setDepartment("心内科");
        appointment.setDate("2026-12-03");
        appointment.setTime("上午");
        appointment.setDoctorName("李医生");

        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setId(1);
        schedule.setRemainingCount(3);

        when(appointmentService.getOne(appointment)).thenReturn(null);
        when(doctorScheduleService.getScheduleByDoctorName("心内科", "2026-12-03", "上午", "李医生"))
                .thenReturn(schedule);
        when(doctorScheduleMapper.decrementRemainingCount(1)).thenReturn(1);
        when(appointmentService.save(any(Appointment.class))).thenReturn(true);

        String result = appointmentTools.bookAppointment(appointment);
        assertEquals("预约成功，并返回预约详情", result);
        verify(doctorScheduleMapper).decrementRemainingCount(1);
    }

    @Test
    void bookAppointment_soldOut() {
        Appointment appointment = new Appointment();
        appointment.setDepartment("心内科");
        appointment.setDate("2026-12-03");
        appointment.setTime("上午");
        appointment.setDoctorName("李医生");

        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setId(1);
        schedule.setRemainingCount(0);

        when(appointmentService.getOne(appointment)).thenReturn(null);
        when(doctorScheduleService.getScheduleByDoctorName("心内科", "2026-12-03", "上午", "李医生"))
                .thenReturn(schedule);

        String result = appointmentTools.bookAppointment(appointment);
        assertEquals("指定医生在该时间段已约满，请选择其他时间或医生", result);
        verify(appointmentService, never()).save(any());
    }

    @Test
    void cancelAppointment_success() {
        Appointment appointment = new Appointment();
        appointment.setDepartment("心内科");
        appointment.setDate("2026-12-03");
        appointment.setTime("上午");
        appointment.setDoctorName("李医生");

        Appointment dbAppointment = new Appointment();
        dbAppointment.setId(10L);
        dbAppointment.setDepartment("心内科");
        dbAppointment.setDate("2026-12-03");
        dbAppointment.setTime("上午");
        dbAppointment.setDoctorName("李医生");

        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setId(1);

        when(appointmentService.getOne(appointment)).thenReturn(dbAppointment);
        when(appointmentService.removeById(10L)).thenReturn(true);
        when(doctorScheduleService.getScheduleByDoctorName("心内科", "2026-12-03", "上午", "李医生"))
                .thenReturn(schedule);

        String result = appointmentTools.cancelAppointment(appointment);
        assertEquals("取消预约成功", result);
        verify(doctorScheduleMapper).incrementRemainingCount(1);
    }
}
