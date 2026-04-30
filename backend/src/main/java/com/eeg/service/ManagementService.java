package com.eeg.service;

import com.eeg.common.Result;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface ManagementService {

    Result<Map<String, Object>> listOriginal(long page, long pageSize, Map<String, String> params);

    Result<Map<String, Object>> listResult(long page, long pageSize, Map<String, String> params);

    Result<String> deleteOriginal(Long id);

    Result<String> deleteResult(Long id);

    ResponseEntity<Resource> downloadOriginal(Long id);

    ResponseEntity<Resource> downloadResult(Long id);

    Result<String> reprocess(Long originalFileId);
}

