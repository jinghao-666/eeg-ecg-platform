package com.eeg.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessLogVO {

    private Long id;

    private Long taskId;

    private String message;

    private String level;

    private LocalDateTime timestamp;
}

