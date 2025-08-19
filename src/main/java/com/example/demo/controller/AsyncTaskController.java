package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.*;
import com.example.demo.service.AsyncTaskService;
import com.example.demo.service.AsyncTaskProgressManager;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Collection;

@RestController
@RequestMapping("/api/async-tasks")
@CrossOrigin(origins = "http://localhost:5173")
public class AsyncTaskController {
    
    private final AsyncTaskService asyncTaskService;
    private final AsyncTaskProgressManager progressManager;
    
    public AsyncTaskController(AsyncTaskService asyncTaskService, 
                             AsyncTaskProgressManager progressManager) {
        this.asyncTaskService = asyncTaskService;
        this.progressManager = progressManager;
    }
    
    /**
     * 创建异步任务
     */
    @PostMapping
    public ApiResponse<AsyncTaskResponseDTO> createTask(@Valid @RequestBody AsyncTaskCreateDTO createDTO) {
        AsyncTaskResponseDTO task = asyncTaskService.createTask(createDTO);
        return ApiResponse.success(task);
    }
    
    /**
     * 根据任务ID获取任务详情
     */
    @GetMapping("/{taskId}")
    public ApiResponse<AsyncTaskResponseDTO> getTaskById(@PathVariable String taskId) {
        Optional<AsyncTaskResponseDTO> task = asyncTaskService.getTaskById(taskId);
        if (task.isPresent()) {
            return ApiResponse.success(task.get());
        } else {
            return ApiResponse.fail("任务不存在");
        }
    }
    
    /**
     * 获取任务执行进度
     */
    @GetMapping("/{taskId}/progress")
    public ApiResponse<AsyncTaskProgressDTO> getTaskProgress(@PathVariable String taskId) {
        Optional<AsyncTaskProgressDTO> progress = asyncTaskService.getTaskProgress(taskId);
        if (progress.isPresent()) {
            return ApiResponse.success(progress.get());
        } else {
            return ApiResponse.fail("任务不存在或进度信息不可用");
        }
    }
    
    /**
     * 取消任务
     */
    @PostMapping("/{taskId}/cancel")
    public ApiResponse<Void> cancelTask(@PathVariable String taskId, @RequestParam Long userId) {
        asyncTaskService.cancelTask(taskId, userId);
        return ApiResponse.success(null, "任务已取消");
    }
    
    /**
     * 查询任务列表
     */
    @PostMapping("/query")
    public ApiResponse<PageResponse<AsyncTaskResponseDTO>> queryTasks(@Valid @RequestBody AsyncTaskQueryDTO queryDTO) {
        PageResponse<AsyncTaskResponseDTO> result = asyncTaskService.queryTasks(queryDTO);
        return ApiResponse.success(result);
    }
    
    /**
     * 获取用户的任务列表（简化查询）
     */
    @GetMapping("/my-tasks")
    public ApiResponse<PageResponse<AsyncTaskResponseDTO>> getMyTasks(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(defaultValue = "false") Boolean activeOnly) {
        
        AsyncTaskQueryDTO queryDTO = new AsyncTaskQueryDTO();
        queryDTO.setCurrentUserId(userId);
        queryDTO.setPage(page);
        queryDTO.setSize(size);
        queryDTO.setActiveOnly(activeOnly);
        
        PageResponse<AsyncTaskResponseDTO> result = asyncTaskService.queryTasks(queryDTO);
        return ApiResponse.success(result);
    }
    
    /**
     * 获取用户活跃任务数量
     */
    @GetMapping("/active-count")
    public ApiResponse<Long> getUserActiveTaskCount(@RequestParam Long userId) {
        long count = asyncTaskService.getUserActiveTaskCount(userId);
        return ApiResponse.success(count);
    }
    
    /**
     * 获取所有任务的实时进度（管理员功能）
     */
    @GetMapping("/all-progress")
    public ApiResponse<Collection<AsyncTaskProgressDTO>> getAllTaskProgress(
            @RequestParam(required = false) Long adminUserId) {
        
        // 这里可以添加管理员权限检查
        // if (!isAdmin(adminUserId)) {
        //     return ApiResponse.fail("无权限访问");
        // }
        
        Collection<AsyncTaskProgressDTO> allProgress = progressManager.getAllProgress();
        return ApiResponse.success(allProgress);
    }
    
    /**
     * 获取系统任务统计信息
     */
    @GetMapping("/stats")
    public ApiResponse<TaskStatsDTO> getTaskStats() {
        TaskStatsDTO stats = new TaskStatsDTO();
        stats.setRunningTaskCount(progressManager.getRunningTaskCount());
        stats.setTotalCachedTaskCount(progressManager.getTotalTaskCount());
        
        return ApiResponse.success(stats);
    }
    
    /**
     * 清理已完成的任务（管理员功能）
     */
    @DeleteMapping("/cleanup")
    public ApiResponse<Integer> cleanupCompletedTasks(
            @RequestParam(defaultValue = "7") Integer daysToKeep,
            @RequestParam(required = false) Long adminUserId) {
        
        // 这里可以添加管理员权限检查
        // if (!isAdmin(adminUserId)) {
        //     return ApiResponse.fail("无权限执行清理操作");
        // }
        
        int deletedCount = asyncTaskService.cleanupCompletedTasks(daysToKeep);
        return ApiResponse.success(deletedCount, String.format("已清理%d个已完成的任务", deletedCount));
    }
    
    /**
     * 批量取消任务
     */
    @PostMapping("/batch-cancel")
    public ApiResponse<Integer> batchCancelTasks(
            @RequestBody BatchTaskCancelDTO cancelDTO) {
        
        int cancelledCount = 0;
        for (String taskId : cancelDTO.getTaskIds()) {
            try {
                asyncTaskService.cancelTask(taskId, cancelDTO.getUserId());
                cancelledCount++;
            } catch (Exception e) {
                // 记录错误但继续处理其他任务
                // log.warn("取消任务失败: taskId={}, error={}", taskId, e.getMessage());
            }
        }
        
        return ApiResponse.success(cancelledCount, String.format("已取消%d个任务", cancelledCount));
    }
    
    /**
     * 任务统计DTO
     */
    public static class TaskStatsDTO {
        private long runningTaskCount;
        private int totalCachedTaskCount;
        
        public long getRunningTaskCount() {
            return runningTaskCount;
        }
        
        public void setRunningTaskCount(long runningTaskCount) {
            this.runningTaskCount = runningTaskCount;
        }
        
        public int getTotalCachedTaskCount() {
            return totalCachedTaskCount;
        }
        
        public void setTotalCachedTaskCount(int totalCachedTaskCount) {
            this.totalCachedTaskCount = totalCachedTaskCount;
        }
    }
}

