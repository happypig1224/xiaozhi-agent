package com.shxy.langchain4j.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shxy.langchain4j.entity.DoctorSchedule;
import com.shxy.langchain4j.service.DoctorScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class ScheduleUpdater {

    @Autowired
    private DoctorScheduleService doctorScheduleService;

    // 每天凌晨2点执行排班更新
    @Scheduled(cron = "0 2 * * * ?")
    public void updateSchedules() {
        LocalDate today = LocalDate.now();

        // 获取所有排班日期在当前时间之后的医生排班记录
        LocalDateTime currentDate =today.atStartOfDay();
        LambdaQueryWrapper<DoctorSchedule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.gt(DoctorSchedule::getScheduleDate, currentDate);

        List<DoctorSchedule> existingSchedules = doctorScheduleService.list(queryWrapper);

        // 为每个医生生成新的排班（增加2天）
        for (DoctorSchedule schedule : existingSchedules) {
            // 重置预约数量
            schedule.setBookedCount(0);
            // 使用最大预约数量作为剩余数量
            schedule.setRemainingCount(schedule.getMaxCapacity());

            // 更新排班日期为未来2天的早上八点开始
            LocalDate newScheduleDate = today.plusDays(2);
            schedule.setScheduleDate(newScheduleDate.atTime(8, 0));

            // 保存更新
            doctorScheduleService.updateById(schedule);
        }
    }
}
