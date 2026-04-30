package com.eeg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eeg.common.Result;
import com.eeg.entity.UploadFile;
import com.eeg.entity.User;
import com.eeg.mapper.UploadFileMapper;
import com.eeg.service.UploadService;
import com.eeg.vo.UploadVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UploadServiceImpl implements UploadService {

    private static final Set<String> ALLOWED_TYPES = Set.of("eeg", "ecg", "behavior", "analysis");

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    private final UploadFileMapper uploadFileMapper;

    @Override
    public Result<UploadVO> upload(String type, MultipartFile file) throws IOException {
        if (!ALLOWED_TYPES.contains(type)) {
            return Result.fail(400, "不支持的上传类型: " + type);
        }
        if (file == null || file.isEmpty()) {
            return Result.fail(400, "上传文件不能为空");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename());
        String ext = "";
        int dotIdx = originalName.lastIndexOf('.');
        if (dotIdx >= 0 && dotIdx < originalName.length() - 1) {
            ext = originalName.substring(dotIdx);
        }
        String storedName = UUID.randomUUID() + ext;

        Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize(); // 获取绝对路径并规范路径
        Path typeDir = baseDir.resolve(type).normalize(); // 解析类型目录并规范路径
        Files.createDirectories(typeDir); // 创建类型目录

        Path target = typeDir.resolve(storedName).normalize(); // 解析目标路径并规范路径
        if (!target.startsWith(typeDir)) {
            return Result.fail(400, "非法文件路径"); // 检查目标路径是否在类型目录下
        }
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING); // 复制文件到目标路径   

        String url = "/uploads/" + type + "/" + storedName;

        User current = UserServiceImpl.getCurrentUser();
        UploadFile record = new UploadFile();
        record.setUserId(current == null ? null : current.getId());
        record.setType(type);
        record.setOriginalName(originalName);
        record.setStoredName(storedName);
        record.setContentType(file.getContentType());
        record.setSize(file.getSize());
        record.setStatus("success");
        record.setUrl(url);
        uploadFileMapper.insert(record);

        UploadVO vo = new UploadVO(
                record.getId(),
                record.getType(),
                record.getStatus(),
                record.getOriginalName(),
                record.getStoredName(),
                record.getContentType(),
                record.getSize(),
                record.getUrl()
        );
        return Result.success("上传成功", vo);
    }

    @Override
    public Result<Map<String, Object>> list(long page, long pageSize, String type) {
        Page<UploadFile> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<UploadFile> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isBlank()) {
            wrapper.eq(UploadFile::getType, type);
        }
        wrapper.orderByDesc(UploadFile::getCreatedTime);
        IPage<UploadFile> result = uploadFileMapper.selectPage(p, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    @Override
    public Result<String> delete(Long id) throws IOException {
        UploadFile record = uploadFileMapper.selectById(id);
        if (record == null) {
            return Result.fail(404, "文件记录不存在");
        }

        Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path typeDir = baseDir.resolve(record.getType()).normalize();
        Path target = typeDir.resolve(record.getStoredName()).normalize();
        if (target.startsWith(typeDir) && Files.exists(target)) {
            Files.delete(target);
        }
        uploadFileMapper.deleteById(id);
        return Result.success("删除成功", null);
    }
}

