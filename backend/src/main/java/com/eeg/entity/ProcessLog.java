package com.eeg.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("process_log")
public class ProcessLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private String message;

    private String level;

    private LocalDateTime createTime;
}

