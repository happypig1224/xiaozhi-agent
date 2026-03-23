package com.shxy.langchain4j.tools;

import com.shxy.langchain4j.entity.Appointment;
import com.shxy.langchain4j.entity.DoctorSchedule;
import com.shxy.langchain4j.service.AppointmentService;
import com.shxy.langchain4j.service.DoctorScheduleService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Component
public class AppointmentTools {
    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private DoctorScheduleService doctorScheduleService;

    // ... existing code ...
    @Tool(name="预约挂号", value = "根据参数，先执行工具方法queryDepartment查询是否可预约，并直接给用户回答是否可预约，并让用户确认所有预约信息，用户确认后再进行预约。如果用户没有提供具体的医生姓名，请从向量存储中找到一位医生。")
    public String bookAppointment(Appointment appointment) {
        //查找数据库中是否包含对应的预约记录
        Appointment appointmentDB = appointmentService.getOne(appointment);
        if (appointmentDB == null) {
            appointment.setId(null);//防止大模型幻觉设置了id

            // 如果指定了医生姓名，先查询是否有号源
            if (appointment.getDoctorName() != null && !appointment.getDoctorName().isEmpty()) {
                // 查询医生排班信息
                DoctorSchedule schedule = doctorScheduleService.getScheduleByDoctorName(
                        appointment.getDepartment(),
                        appointment.getDate(),
                        appointment.getTime(),
                        appointment.getDoctorName()
                );
                if (schedule == null) {
                    return "指定的医生在该时间点没有排班，请选择其他医生或时间";
                }
                // 检查是否有剩余预约数量
                if (schedule.getRemainingCount() <= 0) {
                    return "指定医生在该时间段已约满，请选择其他时间或医生";
                }
            } else {
                // 如果没有指定医生，则查询是否有可以预约的医生
                boolean hasAvailableSlot = queryDepartment(
                        appointment.getDepartment(),
                        appointment.getDate(),
                        appointment.getTime(),
                        null
                );
                if (!hasAvailableSlot) {
                    return "当前时段已无号源，请选择其他时间或医生";
                }
            }

            // 保存预约记录
            if (appointmentService.save(appointment)) {
                // 更新医生排班表中的预约数量
                updateDoctorScheduleCount(appointment, true);
                return "预约成功，并返回预约详情";
            } else {
                return "预约失败";
            }
        }
        return "您在相同的科室和时间已有预约";
    }

    @Tool(name = "取消预约挂号", value = "根据参数，查询预约是否存在，如果存在则删除预约记录并返回取消预约成功，否则返回取消预约失败")
    public String cancelAppointment(Appointment appointment) {
        Appointment appointmentDB = appointmentService.getOne(appointment);
        if (appointmentDB != null) {
            // 删除预约记录
            if (appointmentService.removeById(appointmentDB.getId())) {
                // 只有当预约指定了医生时，才更新医生排班表中的预约数量
                if (appointmentDB.getDoctorName() != null && !appointmentDB.getDoctorName().isEmpty()) {
                    // 更新医生排班表中的预约数量
                    updateDoctorScheduleCount(appointmentDB, false);
                }
                return "取消预约成功";
            } else {
                return "取消预约失败";
            }
        }
        //取消失败
        return "您没有预约记录，请核对预约科室和时间";
    }



    @Tool(name = "查询是否有号源", value = "根据科室名称，日期，时间和医生查询是否有号源，并返回给用户")
    public boolean queryDepartment(
            @P(value = "科室名称") String name,
            @P(value = "日期") String date,
            @P(value = "时间，可选值：上午、下午") String time,
            @P(value = "医生名称", required = false) String doctorName
    ) {
        System.out.println("查询是否有号源");
        System.out.println("科室名称：" + name);
        System.out.println("日期：" + date);
        System.out.println("时间：" + time);
        System.out.println("医生名称：" + doctorName);

        // 如果没有指定医生名字，则根据其他条件查询是否有可以预约的医生
        if (doctorName == null || doctorName.isEmpty()) {
            List<DoctorSchedule> schedules = doctorScheduleService.getScheduleByCriteria(name, date, time, null);
            return schedules != null && !schedules.isEmpty();
        } else {
            // 如果指定了医生名字，则判断医生是否有排班
            DoctorSchedule schedule = doctorScheduleService.getScheduleByDoctorName(name, date, time, doctorName);
            if (schedule == null) {
                return false; // 没有排班
            }
            // 判断医生排班时间段是否已约满
            return schedule.getRemainingCount() > 0; // 有空闲时间返回true
        }
    }

    private void updateDoctorScheduleCount(Appointment appointment, boolean isBook) {
        // 根据预约信息查询对应的排班记录
        DoctorSchedule schedule = doctorScheduleService.getScheduleByDoctorName(
                appointment.getDepartment(),
                appointment.getDate(),
                appointment.getTime(),
                appointment.getDoctorName()
        );

        if (schedule != null) {
            if (isBook) {
                // 预约：增加已预约数量，减少剩余数量
                schedule.setBookedCount(schedule.getBookedCount() + 1);
                schedule.setRemainingCount(schedule.getRemainingCount() - 1);
            } else {
                // 取消预约：减少已预约数量，增加剩余数量
                schedule.setBookedCount(schedule.getBookedCount() - 1);
                schedule.setRemainingCount(schedule.getRemainingCount() + 1);
            }

            // 更新排班记录
            doctorScheduleService.updateById(schedule);
        }
    }
}
