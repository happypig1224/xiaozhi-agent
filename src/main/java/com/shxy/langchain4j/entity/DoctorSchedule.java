package com.shxy.langchain4j.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;
import java.util.Date;
import lombok.Data;

/**
 * 医生排班信息表
 * @TableName doctor_schedule
 */
@TableName(value ="doctor_schedule")
@Data
public class DoctorSchedule {
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 科室名称
     */
    private String departmentName;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 排班时间段（如：上午、下午）
     */
    private String scheduleTime;

    /**
     * 排班日期
     */
    private LocalDateTime scheduleDate;

    /**
     * 已预约数量
     */
    private Integer bookedCount;

    /**
     * 剩余预约数量
     */
    private Integer remainingCount;

    /**
     * 医生等级（如：主任医师、副主任医师等）
     */
    private String doctorLevel;

    /**
     * 入职时间
     */
    private Date hireDate;

    /**
     * 最大预约容量
     */
    private Integer maxCapacity;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}