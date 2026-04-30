package com.eeg.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManagementResultVO {
    private Long id;
    private String originalFile;
    private String dataType;
    private Long resultSize;
    private LocalDateTime processTime;
    private String status;
    private String url;
    private String fileName;
    private String fileType;
}

