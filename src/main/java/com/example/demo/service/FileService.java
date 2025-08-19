package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.Mapper.FileInfoMapper;
import com.example.demo.config.FileUploadConfig;
import com.example.demo.dto.*;
import com.example.demo.entity.FileInfo;
import com.example.demo.util.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class FileService {
    
    private final FileInfoMapper fileInfoMapper;
    private final FileUploadConfig uploadConfig;
    
    @Value("${server.port:8090}")
    private String serverPort;
    
    public FileService(FileInfoMapper fileInfoMapper, FileUploadConfig uploadConfig) {
        this.fileInfoMapper = fileInfoMapper;
        this.uploadConfig = uploadConfig;
    }
    
    /**
     * 上传文件
     */
    @Transactional
    public FileResponseDTO uploadFile(MultipartFile file, String businessType, Long uploadUserId) throws IOException {
        // 验证文件
        validateFile(file);
        
        // 获取文件信息
        String originalFilename = file.getOriginalFilename();
        String extension = FileUtil.getExtension(originalFilename);
        String savedName = FileUtil.generateUniqueFileName(originalFilename);
        
        // 生成存储路径
        String storageDir = FileUtil.generateStoragePath(uploadConfig.getPath(), businessType);
        String fullStorageDir = System.getProperty("user.dir") + "/" + storageDir;
        String filePath = storageDir + savedName;
        String fullFilePath = fullStorageDir + savedName;
        
        // 创建目录
        FileUtil.createDirectories(fullStorageDir);
        
        // 保存文件
        FileUtil.saveFile(file, fullFilePath);
        
        // 保存文件信息到数据库
        FileInfo fileInfo = new FileInfo();
        fileInfo.setOriginalName(originalFilename);
        fileInfo.setSavedName(savedName);
        fileInfo.setFilePath(filePath);
        fileInfo.setFileSize(file.getSize());
        fileInfo.setFileType(file.getContentType());
        fileInfo.setFileExtension(extension);
        fileInfo.setUploadUserId(uploadUserId);
        fileInfo.setBusinessType(businessType.toUpperCase());
        fileInfo.setStatus("ACTIVE");
        fileInfo.setCreateTime(LocalDateTime.now());
        fileInfo.setUpdateTime(LocalDateTime.now());
        
        fileInfoMapper.insert(fileInfo);
        
        // 生成访问URL
        String accessUrl = generateAccessUrl(filePath);
        
        log.info("文件上传成功: 用户{}, 文件{}, 大小{}", uploadUserId, originalFilename, FileUtil.formatFileSize(file.getSize()));
        
        return FileResponseDTO.from(fileInfo, accessUrl);
    }
    
    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        
        // 检查文件大小
        if (file.getSize() > uploadConfig.getMaxSize()) {
            throw new RuntimeException("文件大小超出限制，最大允许 " + FileUtil.formatFileSize(uploadConfig.getMaxSize()));
        }
        
        // 检查文件类型
        String originalFilename = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFilename)) {
            throw new RuntimeException("文件名不能为空");
        }
        
        String extension = FileUtil.getExtension(originalFilename);
        if (!StringUtils.hasText(extension)) {
            throw new RuntimeException("文件必须有扩展名");
        }
        
        if (!uploadConfig.isAllowedExtension(extension)) {
            throw new RuntimeException("不支持的文件类型: " + extension + "，支持的类型: " + uploadConfig.getAllowedExtensions());
        }
    }
    
    /**
     * 生成访问URL
     */
    private String generateAccessUrl(String filePath) {
        return "http://localhost:" + serverPort + "/files/" + filePath;
    }
    
    /**
     * 根据ID查询文件信息
     */
    public Optional<FileResponseDTO> findFileById(Long id) {
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null || "DELETED".equals(fileInfo.getStatus())) {
            return Optional.empty();
        }
        
        String accessUrl = generateAccessUrl(fileInfo.getFilePath());
        return Optional.of(FileResponseDTO.from(fileInfo, accessUrl));
    }
    
    /**
     * 分页查询文件
     */
    public PageResponse<FileResponseDTO> findFilesWithPage(Long page, Long size, Long userId, String businessType) {
        Page<FileInfo> pageObj = new Page<>(page, size);
        
        LambdaQueryWrapper<FileInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FileInfo::getStatus, "ACTIVE");
        
        // 用户筛选
        if (userId != null) {
            queryWrapper.eq(FileInfo::getUploadUserId, userId);
        }
        
        // 业务类型筛选
        if (StringUtils.hasText(businessType)) {
            queryWrapper.eq(FileInfo::getBusinessType, businessType.toUpperCase());
        }
        
        // 按创建时间降序
        queryWrapper.orderByDesc(FileInfo::getCreateTime);
        
        IPage<FileInfo> result = fileInfoMapper.selectPage(pageObj, queryWrapper);
        
        List<FileResponseDTO> responseDTOs = result.getRecords().stream()
                .map(fileInfo -> {
                    String accessUrl = generateAccessUrl(fileInfo.getFilePath());
                    return FileResponseDTO.from(fileInfo, accessUrl);
                })
                .collect(Collectors.toList());
        
        log.info("分页查询文件: 页码={}, 大小={}, 总数={}", page, size, result.getTotal());
        
        return PageResponse.of(
                responseDTOs,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }
    
    /**
     * 删除文件
     */
    @Transactional
    public void deleteFile(Long id, Long userId) {
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            throw new RuntimeException("文件不存在");
        }
        
        if ("DELETED".equals(fileInfo.getStatus())) {
            throw new RuntimeException("文件已被删除");
        }
        
        // 权限检查：只能删除自己上传的文件
        if (!fileInfo.getUploadUserId().equals(userId)) {
            throw new RuntimeException("无权限删除该文件");
        }
        
        // 标记删除（软删除）
        fileInfo.setStatus("DELETED");
        fileInfo.setUpdateTime(LocalDateTime.now());
        fileInfoMapper.updateById(fileInfo);
        
        // 物理删除文件
        String fullFilePath = System.getProperty("user.dir") + "/" + fileInfo.getFilePath();
        boolean deleted = FileUtil.deleteFile(fullFilePath);
        
        log.info("删除文件: 用户{}, 文件{}, 物理删除{}", userId, fileInfo.getOriginalName(), deleted ? "成功" : "失败");
    }
    
    /**
     * 根据业务类型和用户查询文件
     */
    public List<FileResponseDTO> findFilesByBusinessTypeAndUser(String businessType, Long userId) {
        LambdaQueryWrapper<FileInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FileInfo::getStatus, "ACTIVE")
                   .eq(FileInfo::getBusinessType, businessType.toUpperCase())
                   .eq(FileInfo::getUploadUserId, userId)
                   .orderByDesc(FileInfo::getCreateTime);
        
        List<FileInfo> files = fileInfoMapper.selectList(queryWrapper);
        
        return files.stream()
                .map(fileInfo -> {
                    String accessUrl = generateAccessUrl(fileInfo.getFilePath());
                    return FileResponseDTO.from(fileInfo, accessUrl);
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 获取文件的完整路径
     */
    public String getFullFilePath(Long fileId) {
        FileInfo fileInfo = fileInfoMapper.selectById(fileId);
        if (fileInfo == null || "DELETED".equals(fileInfo.getStatus())) {
            return null;
        }
        return System.getProperty("user.dir") + "/" + fileInfo.getFilePath();
    }
    
    // ==================== 批量操作方法 ====================
    
    /**
     * 批量上传文件
     */
    @Transactional
    public BatchOperationResultDTO batchUploadFiles(BatchFileUploadDTO dto) {
        BatchOperationResultDTO result = new BatchOperationResultDTO("UPLOAD", dto.getUploadUserId());
        List<FileOperationResultDTO> operationResults = new ArrayList<>();
        List<FileResponseDTO> successFiles = new ArrayList<>();
        List<FileOperationResultDTO> failureFiles = new ArrayList<>();
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        
        for (MultipartFile file : dto.getFiles()) {
            String originalFilename = file.getOriginalFilename();
            try {
                // 单个文件上传
                FileResponseDTO uploadResult = uploadFile(file, dto.getBusinessType(), dto.getUploadUserId());
                
                // 记录成功结果
                FileOperationResultDTO opResult = FileOperationResultDTO.success(
                    uploadResult.getId(), originalFilename, uploadResult);
                operationResults.add(opResult);
                successFiles.add(uploadResult);
                successCount.incrementAndGet();
                
                log.info("批量上传成功: 用户{}, 文件{}", dto.getUploadUserId(), originalFilename);
                
            } catch (Exception e) {
                // 记录失败结果
                String errorMessage = "上传失败: " + e.getMessage();
                FileOperationResultDTO opResult = FileOperationResultDTO.failure(
                    null, originalFilename, errorMessage);
                operationResults.add(opResult);
                failureFiles.add(opResult);
                failureCount.incrementAndGet();
                
                log.error("批量上传失败: 用户{}, 文件{}, 错误: {}", 
                         dto.getUploadUserId(), originalFilename, e.getMessage());
            }
        }
        
        // 设置结果统计
        result.setTotalCount(dto.getFiles().size());
        result.setSuccessCount(successCount.get());
        result.setFailureCount(failureCount.get());
        result.setResults(operationResults);
        result.setSuccessFiles(successFiles);
        result.setFailureFiles(failureFiles);
        
        log.info("批量上传完成: {}", result.getOperationSummary());
        return result;
    }
    
    /**
     * 批量删除文件
     */
    @Transactional
    public BatchOperationResultDTO batchDeleteFiles(BatchFileDeleteDTO dto) {
        BatchOperationResultDTO result = new BatchOperationResultDTO("DELETE", dto.getOperatorUserId());
        List<FileOperationResultDTO> operationResults = new ArrayList<>();
        List<FileOperationResultDTO> failureFiles = new ArrayList<>();
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        
        for (Long fileId : dto.getFileIds()) {
            try {
                FileInfo fileInfo = fileInfoMapper.selectById(fileId);
                if (fileInfo == null) {
                    throw new RuntimeException("文件不存在");
                }
                
                // 权限检查（除非是强制删除）
                if (!dto.getForceDelete() && !fileInfo.getUploadUserId().equals(dto.getOperatorUserId())) {
                    throw new RuntimeException("无权限删除该文件");
                }
                
                // 执行删除
                deleteFile(fileId, dto.getForceDelete() ? fileInfo.getUploadUserId() : dto.getOperatorUserId());
                
                // 记录成功结果
                FileOperationResultDTO opResult = FileOperationResultDTO.success(
                    fileId, fileInfo.getOriginalName(), null);
                operationResults.add(opResult);
                successCount.incrementAndGet();
                
                log.info("批量删除成功: 操作用户{}, 文件ID{}, 文件{}", 
                        dto.getOperatorUserId(), fileId, fileInfo.getOriginalName());
                
            } catch (Exception e) {
                // 记录失败结果
                String errorMessage = "删除失败: " + e.getMessage();
                FileOperationResultDTO opResult = FileOperationResultDTO.failure(
                    fileId, null, errorMessage);
                operationResults.add(opResult);
                failureFiles.add(opResult);
                failureCount.incrementAndGet();
                
                log.error("批量删除失败: 操作用户{}, 文件ID{}, 错误: {}", 
                         dto.getOperatorUserId(), fileId, e.getMessage());
            }
        }
        
        // 设置结果统计
        result.setTotalCount(dto.getFileIds().size());
        result.setSuccessCount(successCount.get());
        result.setFailureCount(failureCount.get());
        result.setResults(operationResults);
        result.setFailureFiles(failureFiles);
        
        log.info("批量删除完成: {}", result.getOperationSummary());
        return result;
    }
    
    /**
     * 批量修改文件状态
     */
    @Transactional
    public BatchOperationResultDTO batchUpdateFileStatus(BatchFileStatusDTO dto) {
        BatchOperationResultDTO result = new BatchOperationResultDTO("STATUS_UPDATE", dto.getOperatorUserId());
        List<FileOperationResultDTO> operationResults = new ArrayList<>();
        List<FileResponseDTO> successFiles = new ArrayList<>();
        List<FileOperationResultDTO> failureFiles = new ArrayList<>();
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        
        for (Long fileId : dto.getFileIds()) {
            try {
                FileInfo fileInfo = fileInfoMapper.selectById(fileId);
                if (fileInfo == null) {
                    throw new RuntimeException("文件不存在");
                }
                
                // 权限检查（除非是管理员操作）
                if (!dto.getIsAdminOperation() && !fileInfo.getUploadUserId().equals(dto.getOperatorUserId())) {
                    throw new RuntimeException("无权限修改该文件状态");
                }
                
                // 更新状态
                fileInfo.setStatus(dto.getTargetStatus().toUpperCase());
                fileInfo.setUpdateTime(LocalDateTime.now());
                fileInfoMapper.updateById(fileInfo);
                
                // 生成响应DTO
                String accessUrl = generateAccessUrl(fileInfo.getFilePath());
                FileResponseDTO fileResponseDTO = FileResponseDTO.from(fileInfo, accessUrl);
                
                // 记录成功结果
                FileOperationResultDTO opResult = FileOperationResultDTO.success(
                    fileId, fileInfo.getOriginalName(), fileResponseDTO);
                operationResults.add(opResult);
                successFiles.add(fileResponseDTO);
                successCount.incrementAndGet();
                
                log.info("批量状态更新成功: 操作用户{}, 文件ID{}, 文件{}, 新状态{}", 
                        dto.getOperatorUserId(), fileId, fileInfo.getOriginalName(), dto.getTargetStatus());
                
            } catch (Exception e) {
                // 记录失败结果
                String errorMessage = "状态更新失败: " + e.getMessage();
                FileOperationResultDTO opResult = FileOperationResultDTO.failure(
                    fileId, null, errorMessage);
                operationResults.add(opResult);
                failureFiles.add(opResult);
                failureCount.incrementAndGet();
                
                log.error("批量状态更新失败: 操作用户{}, 文件ID{}, 错误: {}", 
                         dto.getOperatorUserId(), fileId, e.getMessage());
            }
        }
        
        // 设置结果统计
        result.setTotalCount(dto.getFileIds().size());
        result.setSuccessCount(successCount.get());
        result.setFailureCount(failureCount.get());
        result.setResults(operationResults);
        result.setSuccessFiles(successFiles);
        result.setFailureFiles(failureFiles);
        
        log.info("批量状态更新完成: {}", result.getOperationSummary());
        return result;
    }
    
    /**
     * 批量查询文件（高级搜索）
     */
    public PageResponse<FileResponseDTO> batchQueryFiles(BatchFileQueryDTO dto) {
        Page<FileInfo> pageObj = new Page<>(dto.getPage(), dto.getSize());
        
        LambdaQueryWrapper<FileInfo> queryWrapper = new LambdaQueryWrapper<>();
        
        // ID列表筛选
        if (dto.getFileIds() != null && !dto.getFileIds().isEmpty()) {
            queryWrapper.in(FileInfo::getId, dto.getFileIds());
        }
        
        // 用户ID列表筛选
        if (dto.getUserIds() != null && !dto.getUserIds().isEmpty()) {
            queryWrapper.in(FileInfo::getUploadUserId, dto.getUserIds());
        }
        
        // 业务类型列表筛选
        if (dto.getBusinessTypes() != null && !dto.getBusinessTypes().isEmpty()) {
            queryWrapper.in(FileInfo::getBusinessType, dto.getBusinessTypes());
        }
        
        // 状态列表筛选
        if (dto.getStatuses() != null && !dto.getStatuses().isEmpty()) {
            queryWrapper.in(FileInfo::getStatus, dto.getStatuses());
        } else if (!dto.getIncludeDeleted()) {
            // 默认不包括已删除的文件
            queryWrapper.ne(FileInfo::getStatus, "DELETED");
        }
        
        // 文件扩展名列表筛选
        if (dto.getExtensions() != null && !dto.getExtensions().isEmpty()) {
            queryWrapper.in(FileInfo::getFileExtension, dto.getExtensions());
        }
        
        // 文件大小范围筛选
        if (dto.getMinFileSize() != null) {
            queryWrapper.ge(FileInfo::getFileSize, dto.getMinFileSize());
        }
        if (dto.getMaxFileSize() != null) {
            queryWrapper.le(FileInfo::getFileSize, dto.getMaxFileSize());
        }
        
        // 时间范围筛选
        if (dto.getCreateTimeStart() != null) {
            queryWrapper.ge(FileInfo::getCreateTime, dto.getCreateTimeStart());
        }
        if (dto.getCreateTimeEnd() != null) {
            queryWrapper.le(FileInfo::getCreateTime, dto.getCreateTimeEnd());
        }
        
        // 关键词搜索
        if (StringUtils.hasText(dto.getKeyword())) {
            queryWrapper.like(FileInfo::getOriginalName, dto.getKeyword());
        }
        
        // 排序
        if ("asc".equalsIgnoreCase(dto.getOrderDirection())) {
            switch (dto.getOrderBy()) {
                case "createTime" -> queryWrapper.orderByAsc(FileInfo::getCreateTime);
                case "updateTime" -> queryWrapper.orderByAsc(FileInfo::getUpdateTime);
                case "fileSize" -> queryWrapper.orderByAsc(FileInfo::getFileSize);
                default -> queryWrapper.orderByAsc(FileInfo::getCreateTime);
            }
        } else {
            switch (dto.getOrderBy()) {
                case "createTime" -> queryWrapper.orderByDesc(FileInfo::getCreateTime);
                case "updateTime" -> queryWrapper.orderByDesc(FileInfo::getUpdateTime);
                case "fileSize" -> queryWrapper.orderByDesc(FileInfo::getFileSize);
                default -> queryWrapper.orderByDesc(FileInfo::getCreateTime);
            }
        }
        
        IPage<FileInfo> result = fileInfoMapper.selectPage(pageObj, queryWrapper);
        
        List<FileResponseDTO> responseDTOs = result.getRecords().stream()
                .map(fileInfo -> {
                    String accessUrl = generateAccessUrl(fileInfo.getFilePath());
                    return FileResponseDTO.from(fileInfo, accessUrl);
                })
                .collect(Collectors.toList());
        
        log.info("批量查询文件: 页码={}, 大小={}, 总数={}, 查询条件: 用户IDs={}, 业务类型={}", 
                dto.getPage(), dto.getSize(), result.getTotal(), dto.getUserIds(), dto.getBusinessTypes());
        
        return PageResponse.of(
                responseDTOs,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }
    
    /**
     * 根据文件ID列表获取文件信息
     */
    public List<FileResponseDTO> findFilesByIds(List<Long> fileIds, boolean includeDeleted) {
        if (fileIds == null || fileIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        LambdaQueryWrapper<FileInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(FileInfo::getId, fileIds);
        
        if (!includeDeleted) {
            queryWrapper.ne(FileInfo::getStatus, "DELETED");
        }
        
        List<FileInfo> files = fileInfoMapper.selectList(queryWrapper);
        
        return files.stream()
                .map(fileInfo -> {
                    String accessUrl = generateAccessUrl(fileInfo.getFilePath());
                    return FileResponseDTO.from(fileInfo, accessUrl);
                })
                .collect(Collectors.toList());
    }
}
