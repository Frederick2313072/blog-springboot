// 应用配置文件
export const config = {
  // API配置
  api: {
    baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080',
    timeout: 10000,
    enableMockData: process.env.NEXT_PUBLIC_ENABLE_MOCK_DATA === 'true' || false,
  },
  
  // 应用配置
  app: {
    name: process.env.NEXT_PUBLIC_APP_NAME || 'Kinfolk博客',
    description: '现代化的博客平台，分享生活、艺术与文化',
    version: '1.0.0',
  },
  
  // 功能开关
  features: {
    enableComments: true,
    enableSearch: true,
    enableUserRegistration: true,
    enableSocialLogin: false,
  },
  
  // 分页配置
  pagination: {
    defaultPageSize: 10,
    maxPageSize: 100,
  },
  
  // 文件上传配置
  upload: {
    maxFileSize: 5 * 1024 * 1024, // 5MB
    allowedImageTypes: ['image/jpeg', 'image/png', 'image/webp'],
    allowedDocumentTypes: ['application/pdf', 'text/plain'],
  },
};

export default config;
