-- 处理任务表
CREATE TABLE `process_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `user_id` INT NOT NULL COMMENT '用户ID',
  `file_id` BIGINT NOT NULL COMMENT '关联的原始上传文件ID',
  `data_type` VARCHAR(50) DEFAULT NULL COMMENT '数据类型：eeg/ecg/behavior',
  `task_type` VARCHAR(50) DEFAULT NULL COMMENT '任务类型：analysis等',
  `status` VARCHAR(50) DEFAULT NULL COMMENT '任务状态：pending/running/completed/failed',
  `upload_time` DATETIME DEFAULT NULL COMMENT '文件上传时间',
  `start_time` DATETIME DEFAULT NULL COMMENT '任务开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '任务结束时间',
  PRIMARY KEY (`id`),
  KEY `fk_user_id` (`user_id`),
  KEY `fk_file_id` (`file_id`),
  CONSTRAINT `fk_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_file_id` FOREIGN KEY (`file_id`) REFERENCES `upload_file` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='处理任务表';

-- 插入测试数据
INSERT INTO `process_task` (id, user_id, file_id, data_type, task_type, status, upload_time, start_time) VALUES
(4, 1, 1, 'eeg', 'analysis', 'running', '2024-12-20 15:25:00', '2024-12-20 15:30:00'),
(5, 1, 2, 'ecg', 'analysis', 'completed', '2024-12-20 15:55:00', '2024-12-20 16:00:15');
