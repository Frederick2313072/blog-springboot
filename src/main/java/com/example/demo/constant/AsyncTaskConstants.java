package com.example.demo.constant;

public class AsyncTaskConstants {
    
    // 任务类型
    public static class TaskType {
        public static final String BATCH_UPLOAD = "BATCH_UPLOAD";
        public static final String BATCH_DELETE = "BATCH_DELETE";
        public static final String BATCH_STATUS_UPDATE = "BATCH_STATUS_UPDATE";
        public static final String BATCH_EXPORT = "BATCH_EXPORT";
        public static final String BATCH_CONVERT = "BATCH_CONVERT";
    }
    
    // 任务状态
    public static class TaskStatus {
        public static final String PENDING = "PENDING";     // 等待执行
        public static final String RUNNING = "RUNNING";     // 执行中
        public static final String COMPLETED = "COMPLETED"; // 已完成
        public static final String FAILED = "FAILED";       // 执行失败
        public static final String CANCELLED = "CANCELLED"; // 已取消
    }
    
    // 进度相关
    public static class Progress {
        public static final int MIN_PROGRESS = 0;
        public static final int MAX_PROGRESS = 100;
    }
}

