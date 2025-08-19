"use client";

import { MainLayout } from "@/components/layout/main-layout";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { useState } from "react";
import { articleService } from "@/lib/services/article.service";
import { categoryService } from "@/lib/services/category.service";
import { authService } from "@/lib/services/auth.service";
import { CheckCircle, XCircle, Loader2 } from "lucide-react";

interface TestResult {
  name: string;
  status: 'pending' | 'success' | 'error';
  message: string;
  data?: any;
}

export default function ApiTestPage() {
  const [results, setResults] = useState<TestResult[]>([]);
  const [testing, setTesting] = useState(false);

  const updateResult = (name: string, status: TestResult['status'], message: string, data?: any) => {
    setResults(prev => {
      const existing = prev.find(r => r.name === name);
      if (existing) {
        existing.status = status;
        existing.message = message;
        existing.data = data;
        return [...prev];
      }
      return [...prev, { name, status, message, data }];
    });
  };

  const runAllTests = async () => {
    setTesting(true);
    setResults([]);

    const tests = [
      {
        name: '获取文章列表',
        test: () => articleService.getArticles({ page: 0, size: 5 })
      },
      {
        name: '获取最新文章',
        test: () => articleService.getLatestArticles(3)
      },
      {
        name: '获取热门文章',
        test: () => articleService.getPopularArticles(3)
      },
      {
        name: '获取分类列表',
        test: () => categoryService.getCategories()
      },
      {
        name: '获取单个文章',
        test: () => articleService.getArticleById(1)
      }
    ];

    for (const { name, test } of tests) {
      try {
        updateResult(name, 'pending', '测试中...');
        
        const response = await test();
        
        if (response.success) {
          updateResult(name, 'success', '✅ 测试成功', response.data);
        } else {
          updateResult(name, 'error', `❌ API返回错误: ${response.message}`);
        }
      } catch (error: any) {
        updateResult(name, 'error', `❌ 请求失败: ${error.message || '未知错误'}`);
      }
    }

    setTesting(false);
  };

  const testLogin = async () => {
    try {
      updateResult('用户登录测试', 'pending', '测试中...');
      
      // 使用测试账户
      const response = await authService.login({
        username: 'test@example.com',
        password: 'password123'
      });
      
      if (response.success) {
        updateResult('用户登录测试', 'success', '✅ 登录成功', response.data);
      } else {
        updateResult('用户登录测试', 'error', `❌ 登录失败: ${response.message}`);
      }
    } catch (error: any) {
      updateResult('用户登录测试', 'error', `❌ 请求失败: ${error.message || '未知错误'}`);
    }
  };

  const getStatusIcon = (status: TestResult['status']) => {
    switch (status) {
      case 'pending':
        return <Loader2 className="h-5 w-5 animate-spin text-blue-500" />;
      case 'success':
        return <CheckCircle className="h-5 w-5 text-green-500" />;
      case 'error':
        return <XCircle className="h-5 w-5 text-red-500" />;
    }
  };

  const getStatusBadge = (status: TestResult['status']) => {
    switch (status) {
      case 'pending':
        return <Badge variant="outline" className="text-blue-500">测试中</Badge>;
      case 'success':
        return <Badge className="bg-green-500">成功</Badge>;
      case 'error':
        return <Badge variant="destructive">失败</Badge>;
    }
  };

  return (
    <MainLayout>
      <div className="container mx-auto px-4 py-8">
        <div className="max-w-4xl mx-auto">
          <h1 className="text-3xl font-bold mb-8">API连接测试</h1>
          
          <Card className="mb-8">
            <CardHeader>
              <CardTitle>测试说明</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                <p>此页面用于测试前端与后端API的连接状态。</p>
                
                <div className="bg-muted p-4 rounded-lg">
                  <h4 className="font-semibold mb-2">测试前准备：</h4>
                  <ul className="list-disc list-inside space-y-1 text-sm">
                    <li>确保后端Spring Boot应用运行在 http://localhost:8080</li>
                    <li>检查CORS配置是否正确</li>
                    <li>验证数据库连接正常</li>
                  </ul>
                </div>

                <div className="flex gap-4">
                  <Button 
                    onClick={runAllTests} 
                    disabled={testing}
                    className="min-w-[120px]"
                  >
                    {testing ? (
                      <>
                        <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                        测试中...
                      </>
                    ) : (
                      '运行API测试'
                    )}
                  </Button>
                  
                  <Button 
                    variant="outline"
                    onClick={testLogin}
                    disabled={testing}
                  >
                    测试登录API
                  </Button>
                </div>
              </div>
            </CardContent>
          </Card>

          {/* 测试结果 */}
          {results.length > 0 && (
            <Card>
              <CardHeader>
                <CardTitle>测试结果</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  {results.map((result, index) => (
                    <div 
                      key={index} 
                      className="border rounded-lg p-4 bg-card"
                    >
                      <div className="flex items-center justify-between mb-2">
                        <div className="flex items-center gap-3">
                          {getStatusIcon(result.status)}
                          <h4 className="font-medium">{result.name}</h4>
                        </div>
                        {getStatusBadge(result.status)}
                      </div>
                      
                      <p className="text-sm text-muted-foreground mb-3">
                        {result.message}
                      </p>
                      
                      {result.data && result.status === 'success' && (
                        <div className="bg-muted p-3 rounded text-sm">
                          <details>
                            <summary className="cursor-pointer font-medium mb-2">
                              查看返回数据
                            </summary>
                            <pre className="whitespace-pre-wrap text-xs overflow-x-auto">
                              {JSON.stringify(result.data, null, 2)}
                            </pre>
                          </details>
                        </div>
                      )}
                    </div>
                  ))}
                  
                  {/* 测试摘要 */}
                  <div className="mt-6 p-4 bg-muted rounded-lg">
                    <h4 className="font-semibold mb-2">测试摘要</h4>
                    <div className="flex gap-4 text-sm">
                      <span className="text-green-600">
                        成功: {results.filter(r => r.status === 'success').length}
                      </span>
                      <span className="text-red-600">
                        失败: {results.filter(r => r.status === 'error').length}
                      </span>
                      <span className="text-blue-600">
                        总计: {results.length}
                      </span>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
          )}

          {/* 集成指南链接 */}
          <Card className="mt-8">
            <CardHeader>
              <CardTitle>下一步</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                <p>API测试完成后，您可以：</p>
                <ul className="list-disc list-inside space-y-2 text-sm">
                  <li>查看 <code>API_INTEGRATION_GUIDE.md</code> 获取详细集成指南</li>
                  <li>参考 <code>page-with-api.tsx.example</code> 了解如何修改页面组件</li>
                  <li>逐步将模拟数据替换为真实API调用</li>
                  <li>添加错误处理和加载状态</li>
                </ul>
                
                <div className="flex gap-4 mt-4">
                  <Button variant="outline" asChild>
                    <a href="/api-integration-guide.md" target="_blank">
                      查看集成指南
                    </a>
                  </Button>
                  <Button variant="outline" asChild>
                    <a href="/" >
                      返回首页
                    </a>
                  </Button>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>
      </div>
    </MainLayout>
  );
}
