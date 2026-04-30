package com.eeg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eeg.entity.ProcessTask;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.eeg.vo.ProcessTaskVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProcessTaskMapper extends BaseMapper<ProcessTask> {

    IPage<ProcessTaskVO> selectTasksWithFileName(IPage<ProcessTaskVO> page, @Param("userId") Long userId, @Param("statuses") List<String> statuses);
}
