package com.eeg.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManagementOriginalVO {
    private Long id;
    private String fileName;
    private String dataType;
    private Long size;
    private LocalDateTime uploadTime;
    private String status;
    private String url;
}

