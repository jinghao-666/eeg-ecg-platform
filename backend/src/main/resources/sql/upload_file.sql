-- Upload file record table
-- Compatible with MySQL 8.x

CREATE TABLE IF NOT EXISTS `upload_file` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` INT NULL,
  `type` VARCHAR(20) NOT NULL COMMENT 'eeg/ecg/behavior',
  `original_name` VARCHAR(255) NOT NULL,
  `stored_name` VARCHAR(255) NOT NULL,
  `content_type` VARCHAR(100) NULL,
  `size` BIGINT NOT NULL,
  `status` VARCHAR(20) NOT NULL COMMENT 'uploading/success/error (A方案通常只落success/error)',
  `url` VARCHAR(500) NOT NULL,
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_upload_file_type` (`type`),
  KEY `idx_upload_file_user_id` (`user_id`),
  KEY `idx_upload_file_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Seed data (from frontend mock: ManagementOriginal.vue)
-- If you want to re-run, you can clear existing rows first:
-- TRUNCATE TABLE upload_file;

INSERT INTO `upload_file`
  (`id`, `user_id`, `type`, `original_name`, `stored_name`, `content_type`, `size`, `status`, `url`, `created_time`, `updated_time`)
VALUES
  (1, NULL, 'eeg', 'eeg_data_001.edf', 'mock_eeg_data_001.edf', 'application/octet-stream', 13107200, 'processed', '/api/upload/files/eeg/mock_eeg_data_001.edf', '2024-12-20 10:30:15', '2024-12-20 10:30:15'),
  (2, NULL, 'ecg', 'ecg_data_001.csv', 'mock_ecg_data_001.csv', 'text/csv', 8598323, 'pending', '/api/upload/files/ecg/mock_ecg_data_001.csv', '2024-12-20 11:15:30', '2024-12-20 11:15:30'),
  (3, NULL, 'behavior', 'behavior_data_001.xlsx', 'mock_behavior_data_001.xlsx', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', 2202010, 'processing', '/api/upload/files/behavior/mock_behavior_data_001.xlsx', '2024-12-20 14:20:45', '2024-12-20 14:20:45');

