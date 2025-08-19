package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import com.example.demo.dto.FileResponseDTO;
import com.example.demo.dto.PageResponse;
import com.example.demo.dto.FileExistCheckDTO;
import com.example.demo.service.FileService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "http://localhost:5173")
public class FileController {
    
    private final FileService fileService;
    
    public FileController(FileService fileService) {
        this.fileService = fileService;
    }
    
    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public ApiResponse<FileResponseDTO> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "businessType", defaultValue = "COMMON") String businessType,
            @RequestParam("uploadUserId") Long uploadUserId) {
        
        try {
            FileResponseDTO result = fileService.uploadFile(file, businessType, uploadUserId);
            return ApiResponse.success(result);
        } catch (IOException e) {
            return ApiResponse.error("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 上传头像
     */
    @PostMapping("/upload/avatar")
    public ApiResponse<FileResponseDTO> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @RequestParam("uploadUserId") Long uploadUserId) {
        
        try {
            FileResponseDTO result = fileService.uploadFile(file, "AVATAR", uploadUserId);
            return ApiResponse.success(result);
        } catch (IOException e) {
            return ApiResponse.error("头像上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 上传文章封面
     */
    @PostMapping("/upload/article-cover")
    public ApiResponse<FileResponseDTO> uploadArticleCover(
            @RequestParam("file") MultipartFile file,
            @RequestParam("uploadUserId") Long uploadUserId) {
        
        try {
            FileResponseDTO result = fileService.uploadFile(file, "ARTICLE_COVER", uploadUserId);
            return ApiResponse.success(result);
        } catch (IOException e) {
            return ApiResponse.error("文章封面上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID查询文件信息
     */
    @GetMapping("/{id}")
    public ApiResponse<FileResponseDTO> getFileById(@PathVariable Long id) {
        Optional<FileResponseDTO> file = fileService.findFileById(id);
        if (file.isPresent()) {
            return ApiResponse.success(file.get());
        } else {
            return ApiResponse.fail("文件不存在");
        }
    }
    
    /**
     * 分页查询文件
     */
    @GetMapping
    public ApiResponse<PageResponse<FileResponseDTO>> getFilesWithPage(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String businessType) {
        
        PageResponse<FileResponseDTO> result = fileService.findFilesWithPage(page, size, userId, businessType);
        return ApiResponse.success(result);
    }
    
    /**
     * 根据业务类型和用户查询文件
     */
    @GetMapping("/by-business-type")
    public ApiResponse<List<FileResponseDTO>> getFilesByBusinessType(
            @RequestParam String businessType,
            @RequestParam Long userId) {
        
        List<FileResponseDTO> files = fileService.findFilesByBusinessTypeAndUser(businessType, userId);
        return ApiResponse.success(files);
    }
    
    /**
     * 删除文件
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteFile(@PathVariable Long id, @RequestParam Long userId) {
        fileService.deleteFile(id, userId);
        return ApiResponse.success();
    }
    
    // ==================== 批量操作快捷接口 ====================
    
    /**
     * 批量获取文件信息（快捷接口）
     */
    @GetMapping("/batch-info")
    public ApiResponse<List<FileResponseDTO>> getBatchFileInfo(
            @RequestParam List<Long> fileIds,
            @RequestParam(defaultValue = "false") Boolean includeDeleted) {
        
        List<FileResponseDTO> files = fileService.findFilesByIds(fileIds, includeDeleted);
        return ApiResponse.success(files);
    }
    
    /**
     * 检查文件是否存在（批量）
     */
    @PostMapping("/check-exists")
    public ApiResponse<List<FileExistCheckDTO>> checkFilesExist(@RequestBody List<Long> fileIds) {
        List<FileResponseDTO> existingFiles = fileService.findFilesByIds(fileIds, false);
        
        List<FileExistCheckDTO> results = fileIds.stream()
                .map(fileId -> {
                    boolean exists = existingFiles.stream()
                            .anyMatch(file -> file.getId().equals(fileId));
                    return new FileExistCheckDTO(fileId, exists);
                })
                .toList();
        
        return ApiResponse.success(results);
    }
}
