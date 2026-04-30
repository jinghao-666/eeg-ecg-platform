-- 上传文件记录表
CREATE TABLE IF NOT EXISTS `upload_file` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `user_id` BIGINT NULL COMMENT '上传用户ID',
  `type` VARCHAR(20) NOT NULL COMMENT '文件类型：eeg/ecg/behavior',
  `original_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
  `stored_name` VARCHAR(255) NOT NULL COMMENT '存储文件名（唯一）',
  `content_type` VARCHAR(100) NULL COMMENT '文件MIME类型',
  `size` BIGINT NOT NULL COMMENT '文件大小（字节）',
  `status` VARCHAR(20) NOT NULL COMMENT '状态：uploading/success/error',
  `url` VARCHAR(500) NOT NULL COMMENT '文件访问URL路径',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_upload_file_type` (`type`),
  KEY `idx_upload_file_user_id` (`user_id`),
  KEY `idx_upload_file_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='上传文件记录表';

-- 插入测试数据
INSERT INTO `upload_file`
  (`id`, `user_id`, `type`, `original_name`, `stored_name`, `content_type`, `size`, `status`, `url`, `created_time`, `updated_time`)
VALUES
  (1, NULL, 'eeg', 'eeg_data_001.edf', 'mock_eeg_data_001.edf', 'application/octet-stream', 13107200, 'processed', '/api/upload/files/eeg/mock_eeg_data_001.edf', '2024-12-20 10:30:15', '2024-12-20 10:30:15'),
  (2, NULL, 'ecg', 'ecg_data_001.csv', 'mock_ecg_data_001.csv', 'text/csv', 8598323, 'pending', '/api/upload/files/ecg/mock_ecg_data_001.csv', '2024-12-20 11:15:30', '2024-12-20 11:15:30'),
  (3, NULL, 'behavior', 'behavior_data_001.xlsx', 'mock_behavior_data_001.xlsx', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', 2202010, 'processing', '/api/upload/files/behavior/mock_behavior_data_001.xlsx', '2024-12-20 14:20:45', '2024-12-20 14:20:45');
