package com.eeg.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadVO {
    private Long id;
    private String type;
    private String status;
    private String originalName;
    private String storedName;
    private String contentType;
    private Long size;
    /**
     * Public URL for accessing the uploaded file (through static resource mapping).
     * Example: /api/upload/files/eeg/<storedName>
     */
    private String url;
}

