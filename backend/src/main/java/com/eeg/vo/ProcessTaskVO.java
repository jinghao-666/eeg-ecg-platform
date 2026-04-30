package com.eeg.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessTaskVO {
    
    private Long id;
    
    private String fileName;
    
    private String dataType;
    
    private String status;
    
    private LocalDateTime uploadTime;
    
    private LocalDateTime startTime;
}
