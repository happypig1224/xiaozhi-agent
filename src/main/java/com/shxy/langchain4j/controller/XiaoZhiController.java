package com.shxy.langchain4j.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shxy.langchain4j.assistant.XiaoZhiAgent;
import com.shxy.langchain4j.entity.Appointment;
import com.shxy.langchain4j.entity.ChatForm;
import com.shxy.langchain4j.entity.ChatMessages;
import com.shxy.langchain4j.entity.DoctorSchedule;
import com.shxy.langchain4j.mapper.DoctorScheduleMapper;
import com.shxy.langchain4j.service.AppointmentService;
import com.shxy.langchain4j.service.DoctorScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Tag(name = "小智健康助手")
@RestController
@RequestMapping("/xiaozhi")
public class XiaoZhiController {
    @Autowired
    private XiaoZhiAgent xiaozhiAgent;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private DoctorScheduleService doctorScheduleService;

    @Autowired
    private DoctorScheduleMapper doctorScheduleMapper;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Operation(summary = "对话")
    @PostMapping(value = "/chat",produces = "text/html;charset=UTF-8")
    public Flux<String> chat(@RequestBody ChatForm chatForm) {
        return xiaozhiAgent.chat(chatForm.getMemoryId(), chatForm.getMessage());
    }

    @Operation(summary = "查询预约列表")
    @GetMapping("/appointments")
    public List<Appointment> listAppointments(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String idCard) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isBlank()) {
            wrapper.eq(Appointment::getUsername, username.trim());
        }
        if (idCard != null && !idCard.isBlank()) {
            wrapper.eq(Appointment::getIdCard, idCard.trim());
        }
        wrapper.orderByDesc(Appointment::getId);
        return appointmentService.list(wrapper);
    }

    @Operation(summary = "取消预约")
    @Transactional(rollbackFor = Exception.class)
    @DeleteMapping("/appointments/{id}")
    public ResponseEntity<Map<String, Object>> cancelAppointment(@PathVariable Long id) {
        Appointment appointment = appointmentService.getById(id);
        if (appointment == null) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", "预约记录不存在"));
        }
        if (appointmentService.removeById(id)) {
            if (appointment.getDoctorName() != null && !appointment.getDoctorName().isBlank()) {
                DoctorSchedule schedule = doctorScheduleService.getScheduleByDoctorName(
                        appointment.getDepartment(),
                        appointment.getDate(),
                        appointment.getTime(),
                        appointment.getDoctorName()
                );
                if (schedule != null) {
                    doctorScheduleMapper.incrementRemainingCount(schedule.getId());
                }
            }
            return ResponseEntity.ok(Map.of("code", 200, "message", "取消预约成功"));
        }
        return ResponseEntity.internalServerError().body(Map.of("code", 500, "message", "取消预约失败"));
    }

    @Operation(summary = "查询历史会话列表")
    @GetMapping("/sessions")
    public List<Integer> listSessions() {
        return mongoTemplate.findAll(ChatMessages.class).stream()
                .map(ChatMessages::getMessageId)
                .distinct()
                .toList();
    }
}