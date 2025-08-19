package com.example.demo.service;

import com.example.demo.dto.AsyncTaskProgressDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Collection;

@Slf4j
@Service
public class AsyncTaskProgressManager {
    
    private final Map<String, AsyncTaskProgressDTO> progressCache = new ConcurrentHashMap<>();
    
    /**
     * 初始化任务进度
     */
    public void initProgress(String taskId, String taskType, String taskStatus) {
        AsyncTaskProgressDTO progress = new AsyncTaskProgressDTO(taskId, taskType, taskStatus);
        progressCache.put(taskId, progress);
        log.debug("初始化任务进度: taskId={}, taskType={}", taskId, taskType);
    }
    
    /**
     * 更新任务进度
     */
    public void updateProgress(String taskId, int processed, int total, int success, int failure) {
        AsyncTaskProgressDTO progress = progressCache.get(taskId);
        if (progress != null) {
            progress.updateProgress(processed, total, success, failure);
            log.debug("更新任务进度: taskId={}, processed={}/{}, success={}, failure={}", 
                     taskId, processed, total, success, failure);
        } else {
            log.warn("任务进度不存在: taskId={}", taskId);
        }
    }
    
    /**
     * 设置当前操作
     */
    public void setCurrentOperation(String taskId, String operation) {
        AsyncTaskProgressDTO progress = progressCache.get(taskId);
        if (progress != null) {
            progress.setCurrentOperation(operation);
            log.debug("设置当前操作: taskId={}, operation={}", taskId, operation);
        }
    }
    
    /**
     * 设置消息
     */
    public void setMessage(String taskId, String message) {
        AsyncTaskProgressDTO progress = progressCache.get(taskId);
        if (progress != null) {
            progress.setMessage(message);
            log.debug("设置任务消息: taskId={}, message={}", taskId, message);
        }
    }
    
    /**
     * 标记任务完成
     */
    public void markCompleted(String taskId) {
        AsyncTaskProgressDTO progress = progressCache.get(taskId);
        if (progress != null) {
            progress.markCompleted();
            log.info("任务标记为完成: taskId={}", taskId);
        }
    }
    
    /**
     * 标记任务失败
     */
    public void markFailed(String taskId, String errorMessage) {
        AsyncTaskProgressDTO progress = progressCache.get(taskId);
        if (progress != null) {
            progress.markFailed(errorMessage);
            log.warn("任务标记为失败: taskId={}, error={}", taskId, errorMessage);
        }
    }
    
    /**
     * 获取任务进度
     */
    public Optional<AsyncTaskProgressDTO> getProgress(String taskId) {
        return Optional.ofNullable(progressCache.get(taskId));
    }
    
    /**
     * 获取所有任务进度
     */
    public Collection<AsyncTaskProgressDTO> getAllProgress() {
        return progressCache.values();
    }
    
    /**
     * 删除任务进度（任务完成后清理）
     */
    public void removeProgress(String taskId) {
        AsyncTaskProgressDTO removed = progressCache.remove(taskId);
        if (removed != null) {
            log.debug("删除任务进度: taskId={}", taskId);
        }
    }
    
    /**
     * 清理所有任务进度
     */
    public void clearAllProgress() {
        int size = progressCache.size();
        progressCache.clear();
        log.info("清理所有任务进度: 清理了{}个任务", size);
    }
    
    /**
     * 获取正在运行的任务数量
     */
    public long getRunningTaskCount() {
        return progressCache.values().stream()
                .filter(AsyncTaskProgressDTO::isRunning)
                .count();
    }
    
    /**
     * 获取总任务数量
     */
    public int getTotalTaskCount() {
        return progressCache.size();
    }
    
    /**
     * 检查任务是否存在
     */
    public boolean hasTask(String taskId) {
        return progressCache.containsKey(taskId);
    }
    
    /**
     * 检查任务是否正在运行
     */
    public boolean isTaskRunning(String taskId) {
        AsyncTaskProgressDTO progress = progressCache.get(taskId);
        return progress != null && progress.isRunning();
    }
}

