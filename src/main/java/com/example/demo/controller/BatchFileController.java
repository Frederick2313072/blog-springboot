package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.*;
import com.example.demo.service.FileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/files/batch")
@CrossOrigin(origins = "http://localhost:5173")
public class BatchFileController {
    
    private final FileService fileService;
    
    public BatchFileController(FileService fileService) {
        this.fileService = fileService;
    }
    
    /**
     * 批量上传文件
     */
    @PostMapping("/upload")
    public ApiResponse<BatchOperationResultDTO> batchUploadFiles(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "businessType", defaultValue = "COMMON") String businessType,
            @RequestParam("uploadUserId") Long uploadUserId) {
        
        BatchFileUploadDTO dto = new BatchFileUploadDTO();
        dto.setFiles(Arrays.asList(files));
        dto.setBusinessType(businessType);
        dto.setUploadUserId(uploadUserId);
        
        BatchOperationResultDTO result = fileService.batchUploadFiles(dto);
        
        if (result.getFailureCount() > 0) {
            return ApiResponse.success(result, "批量上传完成，部分文件上传失败");
        } else {
            return ApiResponse.success(result, "批量上传成功");
        }
    }
    
    /**
     * 批量上传文件（使用JSON参数）
     */
    @PostMapping("/upload-advanced")
    public ApiResponse<BatchOperationResultDTO> batchUploadFilesAdvanced(
            @Valid @RequestBody BatchFileUploadDTO dto) {
        
        BatchOperationResultDTO result = fileService.batchUploadFiles(dto);
        
        if (result.getFailureCount() > 0) {
            return ApiResponse.success(result, "批量上传完成，部分文件上传失败");
        } else {
            return ApiResponse.success(result, "批量上传成功");
        }
    }
    
    /**
     * 批量删除文件
     */
    @DeleteMapping
    public ApiResponse<BatchOperationResultDTO> batchDeleteFiles(
            @Valid @RequestBody BatchFileDeleteDTO dto) {
        
        BatchOperationResultDTO result = fileService.batchDeleteFiles(dto);
        
        if (result.getFailureCount() > 0) {
            return ApiResponse.success(result, "批量删除完成，部分文件删除失败");
        } else {
            return ApiResponse.success(result, "批量删除成功");
        }
    }
    
    /**
     * 批量修改文件状态
     */
    @PatchMapping("/status")
    public ApiResponse<BatchOperationResultDTO> batchUpdateFileStatus(
            @Valid @RequestBody BatchFileStatusDTO dto) {
        
        BatchOperationResultDTO result = fileService.batchUpdateFileStatus(dto);
        
        if (result.getFailureCount() > 0) {
            return ApiResponse.success(result, "批量状态更新完成，部分文件更新失败");
        } else {
            return ApiResponse.success(result, "批量状态更新成功");
        }
    }
    
    /**
     * 批量查询文件（高级搜索）
     */
    @PostMapping("/query")
    public ApiResponse<PageResponse<FileResponseDTO>> batchQueryFiles(
            @Valid @RequestBody BatchFileQueryDTO dto) {
        
        PageResponse<FileResponseDTO> result = fileService.batchQueryFiles(dto);
        return ApiResponse.success(result);
    }
    
    /**
     * 根据文件ID列表获取文件信息
     */
    @PostMapping("/get-by-ids")
    public ApiResponse<List<FileResponseDTO>> getFilesByIds(
            @RequestBody List<Long> fileIds,
            @RequestParam(defaultValue = "false") Boolean includeDeleted) {
        
        List<FileResponseDTO> files = fileService.findFilesByIds(fileIds, includeDeleted);
        return ApiResponse.success(files);
    }
    
    /**
     * 批量启用文件
     */
    @PatchMapping("/enable")
    public ApiResponse<BatchOperationResultDTO> batchEnableFiles(
            @RequestParam List<Long> fileIds,
            @RequestParam Long operatorUserId,
            @RequestParam(defaultValue = "false") Boolean isAdminOperation) {
        
        BatchFileStatusDTO dto = new BatchFileStatusDTO();
        dto.setFileIds(fileIds);
        dto.setTargetStatus("ACTIVE");
        dto.setOperatorUserId(operatorUserId);
        dto.setIsAdminOperation(isAdminOperation);
        dto.setOperationReason("批量启用文件");
        
        BatchOperationResultDTO result = fileService.batchUpdateFileStatus(dto);
        return ApiResponse.success(result);
    }
    
    /**
     * 批量禁用文件
     */
    @PatchMapping("/disable")
    public ApiResponse<BatchOperationResultDTO> batchDisableFiles(
            @RequestParam List<Long> fileIds,
            @RequestParam Long operatorUserId,
            @RequestParam(defaultValue = "false") Boolean isAdminOperation,
            @RequestParam(required = false) String reason) {
        
        BatchFileStatusDTO dto = new BatchFileStatusDTO();
        dto.setFileIds(fileIds);
        dto.setTargetStatus("DISABLED");
        dto.setOperatorUserId(operatorUserId);
        dto.setIsAdminOperation(isAdminOperation);
        dto.setOperationReason(reason != null ? reason : "批量禁用文件");
        
        BatchOperationResultDTO result = fileService.batchUpdateFileStatus(dto);
        return ApiResponse.success(result);
    }
    
    /**
     * 获取批量操作统计信息
     */
    @GetMapping("/stats")
    public ApiResponse<BatchOperationStatsDTO> getBatchOperationStats(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String businessType) {
        
        // 构建查询条件
        BatchFileQueryDTO queryDTO = new BatchFileQueryDTO();
        queryDTO.setPage(1L);
        queryDTO.setSize(1L); // 只需要统计信息，不需要数据
        
        if (userId != null) {
            queryDTO.setUserIds(List.of(userId));
        }
        
        if (businessType != null) {
            queryDTO.setBusinessTypes(List.of(businessType));
        }
        
        // 查询各状态文件数量
        queryDTO.setStatuses(List.of("ACTIVE"));
        PageResponse<FileResponseDTO> activeFiles = fileService.batchQueryFiles(queryDTO);
        
        queryDTO.setStatuses(List.of("DELETED"));
        PageResponse<FileResponseDTO> deletedFiles = fileService.batchQueryFiles(queryDTO);
        
        queryDTO.setStatuses(List.of("DISABLED"));
        PageResponse<FileResponseDTO> disabledFiles = fileService.batchQueryFiles(queryDTO);
        
        // 构建统计结果
        BatchOperationStatsDTO stats = new BatchOperationStatsDTO();
        stats.setActiveFileCount(activeFiles.getTotal());
        stats.setDeletedFileCount(deletedFiles.getTotal());
        stats.setDisabledFileCount(disabledFiles.getTotal());
        stats.setTotalFileCount(activeFiles.getTotal() + deletedFiles.getTotal() + disabledFiles.getTotal());
        
        return ApiResponse.success(stats);
    }
}

