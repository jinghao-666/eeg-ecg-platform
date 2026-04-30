CREATE TABLE `process_task` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `file_id` bigint NOT NULL,
  `data_type` varchar(50) DEFAULT NULL,
  `task_type` varchar(50) DEFAULT NULL,
  `status` varchar(50) DEFAULT NULL,
  `upload_time` datetime DEFAULT NULL,
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_user_id` (`user_id`),
  KEY `fk_file_id` (`file_id`),
  CONSTRAINT `fk_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_file_id` FOREIGN KEY (`file_id`) REFERENCES `upload_file` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `process_task` (id, user_id, file_id, data_type, task_type, status, upload_time, start_time) VALUES
(4, 1, 1, 'eeg', 'analysis', 'running', '2024-12-20 15:25:00', '2024-12-20 15:30:00'),
(5, 1, 2, 'ecg', 'analysis', 'completed', '2024-12-20 15:55:00', '2024-12-20 16:00:15');
