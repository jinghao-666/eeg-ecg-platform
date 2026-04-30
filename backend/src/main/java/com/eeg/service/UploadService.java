package com.eeg.service;

import com.eeg.common.Result;
import com.eeg.vo.UploadVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

public interface UploadService {

    Result<UploadVO> upload(String type, MultipartFile file) throws IOException;

    Result<Map<String, Object>> list(long page, long pageSize, String type);

    Result<String> delete(Long id) throws IOException;
}

