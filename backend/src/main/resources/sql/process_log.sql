CREATE TABLE IF NOT EXISTS `process_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `task_id` BIGINT NOT NULL,
  `message` VARCHAR(500) NOT NULL,
  `level` VARCHAR(20) NOT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_process_log_task_id` (`task_id`),
  KEY `idx_process_log_create_time` (`create_time`),
  CONSTRAINT `fk_process_log_task_id` FOREIGN KEY (`task_id`) REFERENCES `process_task` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `process_log` (`id`, `task_id`, `message`, `level`, `create_time`) VALUES
  (1, 3, '开始处理EEG数据', 'info', '2024-12-20 15:30:05'),
  (2, 3, '数据预处理完成', 'info', '2024-12-20 15:45:20'),
  (3, 4, '检测到异常值，已标记', 'warning', '2024-12-20 16:05:30'),
  (4, 4, '处理完成', 'info', '2024-12-20 16:30:45');
