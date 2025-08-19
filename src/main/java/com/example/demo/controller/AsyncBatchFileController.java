package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.*;
import com.example.demo.service.AsyncBatchOperationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;

@RestController
@RequestMapping("/api/async-batch-files")
@CrossOrigin(origins = "http://localhost:5173")
public class AsyncBatchFileController {
    
    private final AsyncBatchOperationService asyncBatchOperationService;
    
    public AsyncBatchFileController(AsyncBatchOperationService asyncBatchOperationService) {
        this.asyncBatchOperationService = asyncBatchOperationService;
    }
    
    /**
     * 异步批量上传文件
     */
    @PostMapping("/upload")
    public ApiResponse<AsyncTaskResponseDTO> asyncBatchUpload(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "businessType", defaultValue = "COMMON") String businessType,
            @RequestParam("uploadUserId") Long uploadUserId,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "executeImmediately", defaultValue = "true") Boolean executeImmediately) {
        
        // 构建批量上传参数
        BatchFileUploadDTO uploadParams = new BatchFileUploadDTO();
        uploadParams.setFiles(Arrays.asList(files));
        uploadParams.setBusinessType(businessType);
        uploadParams.setUploadUserId(uploadUserId);
        
        // 构建异步操作参数
        AsyncBatchOperationDTO operationDTO = new AsyncBatchOperationDTO();
        operationDTO.setOperationType("UPLOAD");
        operationDTO.setUserId(uploadUserId);
        operationDTO.setUploadParams(uploadParams);
        operationDTO.setDescription(description != null ? description : "批量上传" + files.length + "个文件");
        operationDTO.setExecuteImmediately(executeImmediately);
        
        // 创建并启动异步任务
        AsyncTaskResponseDTO task = asyncBatchOperationService.createAndExecuteBatchOperation(operationDTO);
        
        return ApiResponse.success(task, "异步批量上传任务已创建");
    }
    
    /**
     * 异步批量删除文件
     */
    @DeleteMapping
    public ApiResponse<AsyncTaskResponseDTO> asyncBatchDelete(@RequestBody AsyncBatchDeleteRequestDTO requestDTO) {
        
        // 构建批量删除参数
        BatchFileDeleteDTO deleteParams = new BatchFileDeleteDTO();
        deleteParams.setFileIds(requestDTO.getFileIds());
        deleteParams.setOperatorUserId(requestDTO.getUserId());
        deleteParams.setForceDelete(requestDTO.getForceDelete());
        deleteParams.setDeleteReason(requestDTO.getReason());
        
        // 构建异步操作参数
        AsyncBatchOperationDTO operationDTO = new AsyncBatchOperationDTO();
        operationDTO.setOperationType("DELETE");
        operationDTO.setUserId(requestDTO.getUserId());
        operationDTO.setDeleteParams(deleteParams);
        operationDTO.setDescription(requestDTO.getDescription() != null ? 
                                   requestDTO.getDescription() : 
                                   "批量删除" + requestDTO.getFileIds().size() + "个文件");
        operationDTO.setExecuteImmediately(requestDTO.getExecuteImmediately());
        
        // 创建并启动异步任务
        AsyncTaskResponseDTO task = asyncBatchOperationService.createAndExecuteBatchOperation(operationDTO);
        
        return ApiResponse.success(task, "异步批量删除任务已创建");
    }
    
    /**
     * 异步批量修改文件状态
     */
    @PatchMapping("/status")
    public ApiResponse<AsyncTaskResponseDTO> asyncBatchUpdateStatus(@RequestBody AsyncBatchStatusRequestDTO requestDTO) {
        
        // 构建批量状态更新参数
        BatchFileStatusDTO statusParams = new BatchFileStatusDTO();
        statusParams.setFileIds(requestDTO.getFileIds());
        statusParams.setTargetStatus(requestDTO.getTargetStatus());
        statusParams.setOperatorUserId(requestDTO.getUserId());
        statusParams.setIsAdminOperation(requestDTO.getIsAdminOperation());
        statusParams.setOperationReason(requestDTO.getReason());
        
        // 构建异步操作参数
        AsyncBatchOperationDTO operationDTO = new AsyncBatchOperationDTO();
        operationDTO.setOperationType("STATUS_UPDATE");
        operationDTO.setUserId(requestDTO.getUserId());
        operationDTO.setStatusUpdateParams(statusParams);
        operationDTO.setDescription(requestDTO.getDescription() != null ? 
                                   requestDTO.getDescription() : 
                                   "批量修改" + requestDTO.getFileIds().size() + "个文件状态为" + requestDTO.getTargetStatus());
        operationDTO.setExecuteImmediately(requestDTO.getExecuteImmediately());
        
        // 创建并启动异步任务
        AsyncTaskResponseDTO task = asyncBatchOperationService.createAndExecuteBatchOperation(operationDTO);
        
        return ApiResponse.success(task, "异步批量状态修改任务已创建");
    }
    
    /**
     * 异步批量启用文件
     */
    @PatchMapping("/enable")
    public ApiResponse<AsyncTaskResponseDTO> asyncBatchEnable(@RequestBody AsyncBatchStatusRequestDTO requestDTO) {
        requestDTO.setTargetStatus("ACTIVE");
        requestDTO.setReason(requestDTO.getReason() != null ? requestDTO.getReason() : "批量启用文件");
        return asyncBatchUpdateStatus(requestDTO);
    }
    
    /**
     * 异步批量禁用文件
     */
    @PatchMapping("/disable")
    public ApiResponse<AsyncTaskResponseDTO> asyncBatchDisable(@RequestBody AsyncBatchStatusRequestDTO requestDTO) {
        requestDTO.setTargetStatus("DISABLED");
        requestDTO.setReason(requestDTO.getReason() != null ? requestDTO.getReason() : "批量禁用文件");
        return asyncBatchUpdateStatus(requestDTO);
    }
    
    /**
     * 通用异步批量操作接口
     */
    @PostMapping("/execute")
    public ApiResponse<AsyncTaskResponseDTO> executeAsyncBatchOperation(@RequestBody AsyncBatchOperationDTO operationDTO) {
        
        AsyncTaskResponseDTO task = asyncBatchOperationService.createAndExecuteBatchOperation(operationDTO);
        
        return ApiResponse.success(task, "异步批量操作任务已创建");
    }
}

