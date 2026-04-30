-- Result file record table (processing outputs)
-- Compatible with MySQL 8.x

CREATE TABLE IF NOT EXISTS `result_file` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `task_id` BIGINT NULL COMMENT '关联的处理任务（可为空）',
  `source_file_id` BIGINT NULL COMMENT '关联的原始上传文件ID（可为空）',
  `data_type` VARCHAR(20) NOT NULL COMMENT 'eeg/ecg/behavior/analysis',
  `original_name` VARCHAR(255) NOT NULL COMMENT '结果文件原始名（给用户展示/下载）',
  `stored_name` VARCHAR(255) NOT NULL COMMENT '磁盘存储名',
  `content_type` VARCHAR(100) NULL,
  `size` BIGINT NOT NULL,
  `status` VARCHAR(20) NOT NULL COMMENT 'completed/processing/failed',
  `url` VARCHAR(500) NOT NULL COMMENT '静态访问URL，如 /api/result/files/eeg/<storedName>',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_result_file_user_id` (`user_id`),
  KEY `idx_result_file_data_type` (`data_type`),
  KEY `idx_result_file_created_time` (`created_time`),
  KEY `idx_result_file_task_id` (`task_id`),
  KEY `idx_result_file_source_file_id` (`source_file_id`),
  CONSTRAINT `fk_result_file_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_result_file_task_id` FOREIGN KEY (`task_id`) REFERENCES `process_task` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_result_file_source_file_id` FOREIGN KEY (`source_file_id`) REFERENCES `upload_file` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

