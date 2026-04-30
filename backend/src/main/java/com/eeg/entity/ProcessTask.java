package com.eeg.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("process_task")
public class ProcessTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long fileId;

    private Long userId;

    private String dataType;

    private String taskType;

    private String status;

    private LocalDateTime uploadTime;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
