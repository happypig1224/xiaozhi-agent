create table appointment
(
    id     bigint auto_increment primary key,
    username    varchar(50) not null,
    id_card     varchar(18) not null,
    department  varchar(50) not null,
    date        varchar(10) not null,
    time        varchar(10) not null,
    doctor_name varchar(50) null
);
create table doctor_schedule
(
    id              int auto_increment comment '主键ID，自增'
        primary key,
    department_name varchar(100)                        not null comment '科室名称',
    doctor_name     varchar(100)                        not null comment '医生姓名',
    schedule_time   varchar(50)                         not null comment '排班时间段（如：上午、下午）',
    schedule_date   date                                not null comment '排班日期',
    booked_count    int       default 0                 null comment '已预约数量',
    remaining_count int       default 0                 null comment '剩余预约数量',
    doctor_level    varchar(50)                         null comment '医生等级（如：主任医师、副主任医师等）',
    hire_date       date                                null comment '入职时间',
    max_capacity    int       default 0                 null comment '最大预约容量',
    created_at      timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    updated_at      timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '医生排班信息表';

create index idx_department_date
    on doctor_schedule (department_name, schedule_date, schedule_time);

create index idx_doctor_name
    on doctor_schedule (doctor_name);

create index idx_schedule_date
    on doctor_schedule (schedule_date);


-- 插入口腔科医生排班记录
INSERT INTO doctor_schedule (department_name, doctor_name, schedule_time, schedule_date, booked_count, remaining_count,
                             doctor_level, hire_date, max_capacity)
VALUES ('口腔科', '赵继志', '上午', '2026-01-05', 0, 10, '主任医师', '1988-07-01', 10),
       ('口腔科', '赵继志', '下午', '2026-01-05', 0, 10, '主任医师', '1988-07-01', 10),
       ('口腔科', '赖钦声', '上午', '2026-01-05', 0, 8, '主任医师', '1957-07-01', 8),
       ('口腔科', '赖钦声', '下午', '2026-01-05', 0, 8, '主任医师', '1957-07-01', 8),
       ('口腔科', '万阔', '上午', '2026-01-05', 0, 12, '主任医师', '1993-07-01', 12),
       ('口腔科', '万阔', '下午', '2026-01-05', 0, 12, '主任医师', '1993-07-01', 12),

-- 添加一些额外的医生
       ('口腔科', '张明华', '上午', '2026-01-05', 0, 8, '副主任医师', '2005-07-01', 8),
       ('口腔科', '张明华', '下午', '2026-01-05', 0, 8, '副主任医师', '2005-07-01', 8),
       ('口腔科', '李静', '上午', '2026-01-05', 0, 6, '主治医师', '2010-07-01', 6),
       ('口腔科', '李静', '下午', '2026-01-05', 0, 6, '主治医师', '2010-07-01', 6),
       ('口腔科', '王强', '上午', '2026-01-05', 0, 6, '主治医师', '2012-07-01', 6),
       ('口腔科', '王强', '下午', '2026-01-05', 0, 6, '主治医师', '2012-07-01', 6),

-- 添加其他科室的医生（根据科室信息.md文件）
       ('神经内科', '朱以诚', '上午', '2026-01-05', 0, 10, '主任医师', '1995-07-01', 10),
       ('神经内科', '朱以诚', '下午', '2026-01-05', 0, 10, '主任医师', '1995-07-01', 10),
       ('心内科', '陈伟', '上午', '2026-01-05', 0, 8, '主任医师', '2000-07-01', 8),
       ('心内科', '陈伟', '下午', '2026-01-05', 0, 8, '主任医师', '2000-07-01', 8),
       ('呼吸与危重症医学科', '刘芳', '上午', '2026-01-05', 0, 6, '副主任医师', '2008-07-01', 6),
       ('呼吸与危重症医学科', '刘芳', '下午', '2026-01-05', 0, 6, '副主任医师', '2008-07-01', 6);

-- 为未来几天添加排班记录
INSERT INTO doctor_schedule (department_name, doctor_name, schedule_time, schedule_date, booked_count, remaining_count,
                             doctor_level, hire_date, max_capacity)
VALUES ('口腔科', '赵继志', '上午', '2026-01-06', 0, 10, '主任医师', '1988-07-01', 10),
       ('口腔科', '赵继志', '下午', '2026-01-06', 0, 10, '主任医师', '1988-07-01', 10),
       ('口腔科', '赖钦声', '上午', '2026-01-06', 0, 8, '主任医师', '1957-07-01', 8),
       ('口腔科', '赖钦声', '下午', '2026-01-06', 0, 8, '主任医师', '1957-07-01', 8),
       ('口腔科', '万阔', '上午', '2026-01-06', 0, 12, '主任医师', '1993-07-01', 12),
       ('口腔科', '万阔', '下午', '2026-01-06', 0, 12, '主任医师', '1993-07-01', 12);
