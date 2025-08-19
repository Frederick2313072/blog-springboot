package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.Mapper.AsyncTaskMapper;
import com.example.demo.constant.AsyncTaskConstants;
import com.example.demo.dto.*;
import com.example.demo.entity.AsyncTask;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AsyncTaskService {
    
    private final AsyncTaskMapper asyncTaskMapper;
    private final AsyncTaskProgressManager progressManager;
    private final ObjectMapper objectMapper;
    private final WebSocketPushService webSocketPushService;
    
    public AsyncTaskService(AsyncTaskMapper asyncTaskMapper, 
                          AsyncTaskProgressManager progressManager, 
                          ObjectMapper objectMapper,
                          WebSocketPushService webSocketPushService) {
        this.asyncTaskMapper = asyncTaskMapper;
        this.progressManager = progressManager;
        this.objectMapper = objectMapper;
        this.webSocketPushService = webSocketPushService;
    }
    
    /**
     * 创建异步任务
     */
    @Transactional
    public AsyncTaskResponseDTO createTask(AsyncTaskCreateDTO createDTO) {
        // 生成唯一任务ID
        String taskId = generateTaskId();
        
        // 创建任务实体
        AsyncTask asyncTask = new AsyncTask();
        asyncTask.setTaskId(taskId);
        asyncTask.setTaskType(createDTO.getTaskType());
        asyncTask.setTaskStatus(AsyncTaskConstants.TaskStatus.PENDING);
        asyncTask.setProgressPercent(0);
        asyncTask.setTotalCount(createDTO.getEstimatedTotal() != null ? createDTO.getEstimatedTotal() : 0);
        asyncTask.setProcessedCount(0);
        asyncTask.setSuccessCount(0);
        asyncTask.setFailureCount(0);
        asyncTask.setUserId(createDTO.getUserId());
        asyncTask.setTaskParams(createDTO.getTaskParams());
        asyncTask.setCreateTime(LocalDateTime.now());
        asyncTask.setUpdateTime(LocalDateTime.now());
        
        // 保存到数据库
        asyncTaskMapper.insert(asyncTask);
        
        // 初始化进度缓存
        progressManager.initProgress(taskId, createDTO.getTaskType(), AsyncTaskConstants.TaskStatus.PENDING);
        
        // 推送任务创建通知
        webSocketPushService.pushTaskCreated(taskId, createDTO.getTaskType(), createDTO.getUserId(), createDTO.getEstimatedTotal());
        
        log.info("创建异步任务: taskId={}, taskType={}, userId={}", taskId, createDTO.getTaskType(), createDTO.getUserId());
        
        return AsyncTaskResponseDTO.from(asyncTask);
    }
    
    /**
     * 开始执行任务
     */
    @Transactional
    public void startTask(String taskId) {
        AsyncTask asyncTask = findTaskByTaskId(taskId);
        if (asyncTask == null) {
            throw new RuntimeException("任务不存在: " + taskId);
        }
        
        if (!AsyncTaskConstants.TaskStatus.PENDING.equals(asyncTask.getTaskStatus())) {
            throw new RuntimeException("任务状态不正确，无法启动: " + asyncTask.getTaskStatus());
        }
        
        // 更新任务状态为运行中
        asyncTask.setTaskStatus(AsyncTaskConstants.TaskStatus.RUNNING);
        asyncTask.setStartTime(LocalDateTime.now());
        asyncTask.setUpdateTime(LocalDateTime.now());
        asyncTaskMapper.updateById(asyncTask);
        
        // 更新进度缓存
        progressManager.setMessage(taskId, "任务开始执行");
        
        // 推送任务开始通知
        webSocketPushService.pushTaskStarted(taskId, asyncTask.getTaskType());
        
        log.info("开始执行异步任务: taskId={}", taskId);
    }
    
    /**
     * 更新任务进度
     */
    @Transactional
    public void updateTaskProgress(String taskId, int processed, int total, int success, int failure) {
        AsyncTask asyncTask = findTaskByTaskId(taskId);
        if (asyncTask == null) {
            log.warn("更新进度时任务不存在: taskId={}", taskId);
            return;
        }
        
        // 计算进度百分比
        int progressPercent = total > 0 ? (int) ((double) processed / total * 100) : 0;
        
        // 更新数据库
        asyncTask.setProgressPercent(progressPercent);
        asyncTask.setTotalCount(total);
        asyncTask.setProcessedCount(processed);
        asyncTask.setSuccessCount(success);
        asyncTask.setFailureCount(failure);
        asyncTask.setUpdateTime(LocalDateTime.now());
        asyncTaskMapper.updateById(asyncTask);
        
        // 更新进度缓存
        progressManager.updateProgress(taskId, processed, total, success, failure);
        
        // 推送任务进度更新
        Optional<AsyncTaskProgressDTO> progressDTO = progressManager.getProgress(taskId);
        if (progressDTO.isPresent()) {
            TaskProgressWebSocketDTO webSocketDTO = TaskProgressWebSocketDTO.from(progressDTO.get());
            webSocketPushService.pushTaskProgress(taskId, webSocketDTO);
        }
        
        log.debug("更新任务进度: taskId={}, progress={}%, processed={}/{}", taskId, progressPercent, processed, total);
    }
    
    /**
     * 完成任务
     */
    @Transactional
    public void completeTask(String taskId, String result) {
        AsyncTask asyncTask = findTaskByTaskId(taskId);
        if (asyncTask == null) {
            log.warn("完成任务时任务不存在: taskId={}", taskId);
            return;
        }
        
        // 更新任务状态为已完成
        asyncTask.setTaskStatus(AsyncTaskConstants.TaskStatus.COMPLETED);
        asyncTask.setProgressPercent(100);
        asyncTask.setTaskResult(result);
        asyncTask.setEndTime(LocalDateTime.now());
        asyncTask.setUpdateTime(LocalDateTime.now());
        asyncTaskMapper.updateById(asyncTask);
        
        // 更新进度缓存
        progressManager.markCompleted(taskId);
        
        // 推送任务完成通知
        Object taskResultObj = fromJson(result, Object.class);
        webSocketPushService.pushTaskCompleted(taskId, asyncTask.getTaskType(), taskResultObj);
        
        log.info("任务执行完成: taskId={}", taskId);
    }
    
    /**
     * 任务执行失败
     */
    @Transactional
    public void failTask(String taskId, String errorMessage) {
        AsyncTask asyncTask = findTaskByTaskId(taskId);
        if (asyncTask == null) {
            log.warn("标记任务失败时任务不存在: taskId={}", taskId);
            return;
        }
        
        // 更新任务状态为失败
        asyncTask.setTaskStatus(AsyncTaskConstants.TaskStatus.FAILED);
        asyncTask.setErrorMessage(errorMessage);
        asyncTask.setEndTime(LocalDateTime.now());
        asyncTask.setUpdateTime(LocalDateTime.now());
        asyncTaskMapper.updateById(asyncTask);
        
        // 更新进度缓存
        progressManager.markFailed(taskId, errorMessage);
        
        // 推送任务失败通知
        webSocketPushService.pushTaskFailed(taskId, asyncTask.getTaskType(), errorMessage);
        
        log.error("任务执行失败: taskId={}, error={}", taskId, errorMessage);
    }
    
    /**
     * 取消任务
     */
    @Transactional
    public void cancelTask(String taskId, Long userId) {
        AsyncTask asyncTask = findTaskByTaskId(taskId);
        if (asyncTask == null) {
            throw new RuntimeException("任务不存在: " + taskId);
        }
        
        // 权限检查
        if (!asyncTask.getUserId().equals(userId)) {
            throw new RuntimeException("无权限取消该任务");
        }
        
        // 只有待执行或执行中的任务可以取消
        if (!AsyncTaskConstants.TaskStatus.PENDING.equals(asyncTask.getTaskStatus()) &&
            !AsyncTaskConstants.TaskStatus.RUNNING.equals(asyncTask.getTaskStatus())) {
            throw new RuntimeException("任务状态不允许取消: " + asyncTask.getTaskStatus());
        }
        
        // 更新任务状态为已取消
        asyncTask.setTaskStatus(AsyncTaskConstants.TaskStatus.CANCELLED);
        asyncTask.setEndTime(LocalDateTime.now());
        asyncTask.setUpdateTime(LocalDateTime.now());
        asyncTaskMapper.updateById(asyncTask);
        
        // 从进度缓存中移除（取消的任务不再跟踪）
        progressManager.removeProgress(taskId);
        
        // 推送任务取消通知
        webSocketPushService.pushTaskCancelled(taskId, asyncTask.getTaskType(), userId);
        
        log.info("取消任务: taskId={}, userId={}", taskId, userId);
    }
    
    /**
     * 根据任务ID获取任务信息
     */
    public Optional<AsyncTaskResponseDTO> getTaskById(String taskId) {
        AsyncTask asyncTask = findTaskByTaskId(taskId);
        if (asyncTask == null) {
            return Optional.empty();
        }
        return Optional.of(AsyncTaskResponseDTO.from(asyncTask));
    }
    
    /**
     * 获取任务进度
     */
    public Optional<AsyncTaskProgressDTO> getTaskProgress(String taskId) {
        return progressManager.getProgress(taskId);
    }
    
    /**
     * 查询任务列表
     */
    public PageResponse<AsyncTaskResponseDTO> queryTasks(AsyncTaskQueryDTO queryDTO) {
        Page<AsyncTask> pageObj = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        LambdaQueryWrapper<AsyncTask> queryWrapper = new LambdaQueryWrapper<>();
        
        // 任务ID列表筛选
        if (queryDTO.getTaskIds() != null && !queryDTO.getTaskIds().isEmpty()) {
            queryWrapper.in(AsyncTask::getTaskId, queryDTO.getTaskIds());
        }
        
        // 任务类型列表筛选
        if (queryDTO.getTaskTypes() != null && !queryDTO.getTaskTypes().isEmpty()) {
            queryWrapper.in(AsyncTask::getTaskType, queryDTO.getTaskTypes());
        }
        
        // 任务状态列表筛选
        if (queryDTO.getTaskStatuses() != null && !queryDTO.getTaskStatuses().isEmpty()) {
            queryWrapper.in(AsyncTask::getTaskStatus, queryDTO.getTaskStatuses());
        } else if (queryDTO.getActiveOnly()) {
            // 只查询活跃任务
            queryWrapper.in(AsyncTask::getTaskStatus, 
                           List.of(AsyncTaskConstants.TaskStatus.PENDING, AsyncTaskConstants.TaskStatus.RUNNING));
        }
        
        // 用户ID列表筛选
        if (queryDTO.getUserIds() != null && !queryDTO.getUserIds().isEmpty()) {
            queryWrapper.in(AsyncTask::getUserId, queryDTO.getUserIds());
        } else if (queryDTO.getCurrentUserId() != null) {
            // 只查询当前用户的任务
            queryWrapper.eq(AsyncTask::getUserId, queryDTO.getCurrentUserId());
        }
        
        // 创建时间范围筛选
        if (queryDTO.getCreateTimeStart() != null) {
            queryWrapper.ge(AsyncTask::getCreateTime, queryDTO.getCreateTimeStart());
        }
        if (queryDTO.getCreateTimeEnd() != null) {
            queryWrapper.le(AsyncTask::getCreateTime, queryDTO.getCreateTimeEnd());
        }
        
        // 执行时间范围筛选
        if (queryDTO.getStartTimeStart() != null) {
            queryWrapper.ge(AsyncTask::getStartTime, queryDTO.getStartTimeStart());
        }
        if (queryDTO.getStartTimeEnd() != null) {
            queryWrapper.le(AsyncTask::getStartTime, queryDTO.getStartTimeEnd());
        }
        
        // 进度范围筛选
        if (queryDTO.getMinProgressPercent() != null) {
            queryWrapper.ge(AsyncTask::getProgressPercent, queryDTO.getMinProgressPercent());
        }
        if (queryDTO.getMaxProgressPercent() != null) {
            queryWrapper.le(AsyncTask::getProgressPercent, queryDTO.getMaxProgressPercent());
        }
        
        // 排序
        if ("asc".equalsIgnoreCase(queryDTO.getOrderDirection())) {
            switch (queryDTO.getOrderBy()) {
                case "createTime" -> queryWrapper.orderByAsc(AsyncTask::getCreateTime);
                case "updateTime" -> queryWrapper.orderByAsc(AsyncTask::getUpdateTime);
                case "startTime" -> queryWrapper.orderByAsc(AsyncTask::getStartTime);
                case "progressPercent" -> queryWrapper.orderByAsc(AsyncTask::getProgressPercent);
                default -> queryWrapper.orderByAsc(AsyncTask::getCreateTime);
            }
        } else {
            switch (queryDTO.getOrderBy()) {
                case "createTime" -> queryWrapper.orderByDesc(AsyncTask::getCreateTime);
                case "updateTime" -> queryWrapper.orderByDesc(AsyncTask::getUpdateTime);
                case "startTime" -> queryWrapper.orderByDesc(AsyncTask::getStartTime);
                case "progressPercent" -> queryWrapper.orderByDesc(AsyncTask::getProgressPercent);
                default -> queryWrapper.orderByDesc(AsyncTask::getCreateTime);
            }
        }
        
        IPage<AsyncTask> result = asyncTaskMapper.selectPage(pageObj, queryWrapper);
        
        List<AsyncTaskResponseDTO> responseDTOs = result.getRecords().stream()
                .map(AsyncTaskResponseDTO::from)
                .collect(Collectors.toList());
        
        log.info("查询异步任务: 页码={}, 大小={}, 总数={}", queryDTO.getPage(), queryDTO.getSize(), result.getTotal());
        
        return PageResponse.of(
                responseDTOs,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }
    
    /**
     * 获取用户的活跃任务数量
     */
    public long getUserActiveTaskCount(Long userId) {
        LambdaQueryWrapper<AsyncTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AsyncTask::getUserId, userId)
                   .in(AsyncTask::getTaskStatus, 
                      List.of(AsyncTaskConstants.TaskStatus.PENDING, AsyncTaskConstants.TaskStatus.RUNNING));
        return asyncTaskMapper.selectCount(queryWrapper);
    }
    
    /**
     * 清理已完成的任务（定期清理）
     */
    @Transactional
    public int cleanupCompletedTasks(int daysToKeep) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(daysToKeep);
        
        LambdaQueryWrapper<AsyncTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(AsyncTask::getTaskStatus, 
                       List.of(AsyncTaskConstants.TaskStatus.COMPLETED, 
                              AsyncTaskConstants.TaskStatus.FAILED, 
                              AsyncTaskConstants.TaskStatus.CANCELLED))
                   .lt(AsyncTask::getUpdateTime, cutoffTime);
        
        int deletedCount = asyncTaskMapper.delete(queryWrapper);
        
        if (deletedCount > 0) {
            log.info("清理已完成的异步任务: 删除了{}个任务", deletedCount);
        }
        
        return deletedCount;
    }
    
    /**
     * 根据taskId查找任务
     */
    private AsyncTask findTaskByTaskId(String taskId) {
        LambdaQueryWrapper<AsyncTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AsyncTask::getTaskId, taskId);
        return asyncTaskMapper.selectOne(queryWrapper);
    }
    
    /**
     * 生成唯一任务ID
     */
    private String generateTaskId() {
        return "TASK_" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }
    
    /**
     * 将对象序列化为JSON字符串
     */
    public String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("对象序列化为JSON失败", e);
            return null;
        }
    }
    
    /**
     * 从JSON字符串反序列化对象
     */
    public <T> T fromJson(String json, Class<T> clazz) {
        if (!StringUtils.hasText(json)) {
            return null;
        }
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("JSON反序列化为对象失败: json={}, class={}", json, clazz.getSimpleName(), e);
            return null;
        }
    }
}
