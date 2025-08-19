"use client";

import { MainLayout } from "@/components/layout/main-layout";
import { ArticleCard } from "@/components/article-card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Search, Filter } from "lucide-react";
import { useState } from "react";

const mockArticles = [
  {
    id: 1,
    title: "探索极简主义生活的艺术",
    content: "在这个信息爆炸的时代，极简主义不仅是一种生活方式，更是一种内心的净化...",
    summary: "从物质的简化到精神的专注，探讨如何在现代社会中实践极简主义，找到内心的平静与生活的本质。",
    coverImage: "https://images.unsplash.com/photo-1560472354-b33ff0c44a43?w=800&h=400&fit=crop",
    status: "published",
    viewCount: 1523,
    likeCount: 89,
    favoriteCount: 34,
    shareCount: 12,
    author: {
      id: 1,
      username: "jane_writer",
      email: "jane@example.com",
      nickname: "简·作家",
      avatar: "https://images.unsplash.com/photo-1494790108755-2616b612b786?w=100&h=100&fit=crop&crop=face",
      bio: "生活美学作家",
      createdAt: "2024-01-01T00:00:00Z",
      updatedAt: "2024-01-01T00:00:00Z"
    },
    category: {
      id: 1,
      name: "生活方式",
      description: "关于生活美学的思考",
      color: "#e3f2fd"
    },
    tags: [
      { id: 1, name: "极简主义", color: "#f3e5f5" },
      { id: 2, name: "生活美学", color: "#e8f5e8" },
      { id: 3, name: "内心净化", color: "#fff3e0" }
    ],
    createdAt: "2024-12-01T10:00:00Z",
    updatedAt: "2024-12-01T10:00:00Z"
  },
  {
    id: 2,
    title: "手工艺品背后的温度",
    content: "每一件手工艺品都承载着匠人的情感和时间的痕迹...",
    summary: "深入了解传统手工艺的制作过程，感受匠人精神在现代社会中的传承与创新。",
    coverImage: "https://images.unsplash.com/photo-1452690700222-8a2a1a109f4c?w=800&h=400&fit=crop",
    status: "published",
    viewCount: 987,
    likeCount: 67,
    favoriteCount: 23,
    shareCount: 8,
    author: {
      id: 2,
      username: "craft_master",
      email: "craft@example.com",
      nickname: "工艺大师",
      avatar: "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&h=100&fit=crop&crop=face",
      bio: "传统工艺传承者",
      createdAt: "2024-01-01T00:00:00Z",
      updatedAt: "2024-01-01T00:00:00Z"
    },
    category: {
      id: 2,
      name: "手工艺",
      description: "传统与现代的完美结合",
      color: "#f1f8e9"
    },
    tags: [
      { id: 4, name: "手工制作", color: "#f3e5f5" },
      { id: 5, name: "传统工艺", color: "#e8f5e8" },
      { id: 6, name: "匠人精神", color: "#fff3e0" }
    ],
    createdAt: "2024-11-28T14:30:00Z",
    updatedAt: "2024-11-28T14:30:00Z"
  },
  {
    id: 3,
    title: "城市中的自然角落",
    content: "在钢筋水泥的城市中，寻找那些被忽略的自然美景...",
    summary: "发现城市生活中的自然元素，探索如何在繁忙的都市中保持与自然的连接。",
    coverImage: "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?w=800&h=400&fit=crop",
    status: "published",
    viewCount: 756,
    likeCount: 45,
    favoriteCount: 18,
    shareCount: 5,
    author: {
      id: 3,
      username: "nature_lover",
      email: "nature@example.com",
      nickname: "自然爱好者",
      avatar: "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop&crop=face",
      bio: "城市自然观察者",
      createdAt: "2024-01-01T00:00:00Z",
      updatedAt: "2024-01-01T00:00:00Z"
    },
    category: {
      id: 4,
      name: "自然生活",
      description: "回归自然的生活态度",
      color: "#e8f5e8"
    },
    tags: [
      { id: 7, name: "城市自然", color: "#e8f5e8" },
      { id: 8, name: "环保", color: "#f3e5f5" },
      { id: 9, name: "可持续", color: "#fff3e0" }
    ],
    createdAt: "2024-11-25T09:15:00Z",
    updatedAt: "2024-11-25T09:15:00Z"
  }
];

export default function ArticlesPage() {
  const [searchTerm, setSearchTerm] = useState("");
  const [selectedCategory, setSelectedCategory] = useState("all");
  const [sortBy, setSortBy] = useState("latest");

  const filteredArticles = mockArticles.filter(article => 
    article.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
    article.summary?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <MainLayout>
      <div className="container mx-auto px-4 py-8">
        <div className="mb-8">
          <h1 className="text-4xl font-bold mb-4">所有文章</h1>
          <p className="text-muted-foreground">
            探索我们精心策划的文章集合，发现生活中的美好与智慧
          </p>
        </div>

        <div className="flex flex-col lg:flex-row gap-8">
          <aside className="lg:w-1/4 space-y-6">
            <div className="space-y-4">
              <h3 className="font-semibold">搜索与筛选</h3>
              
              <div className="relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-muted-foreground h-4 w-4" />
                <Input
                  placeholder="搜索文章..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="pl-10"
                />
              </div>

              <Select value={selectedCategory} onValueChange={setSelectedCategory}>
                <SelectTrigger>
                  <SelectValue placeholder="选择分类" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="all">所有分类</SelectItem>
                  <SelectItem value="lifestyle">生活方式</SelectItem>
                  <SelectItem value="craft">手工艺</SelectItem>
                  <SelectItem value="design">艺术设计</SelectItem>
                  <SelectItem value="nature">自然生活</SelectItem>
                </SelectContent>
              </Select>

              <Select value={sortBy} onValueChange={setSortBy}>
                <SelectTrigger>
                  <SelectValue placeholder="排序方式" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="latest">最新发布</SelectItem>
                  <SelectItem value="popular">最受欢迎</SelectItem>
                  <SelectItem value="mostViewed">浏览最多</SelectItem>
                  <SelectItem value="mostLiked">点赞最多</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div className="space-y-4">
              <h3 className="font-semibold">热门标签</h3>
              <div className="flex flex-wrap gap-2">
                <Badge variant="secondary" className="cursor-pointer hover:bg-secondary/80">
                  极简主义
                </Badge>
                <Badge variant="secondary" className="cursor-pointer hover:bg-secondary/80">
                  手工制作
                </Badge>
                <Badge variant="secondary" className="cursor-pointer hover:bg-secondary/80">
                  生活美学
                </Badge>
                <Badge variant="secondary" className="cursor-pointer hover:bg-secondary/80">
                  城市自然
                </Badge>
                <Badge variant="secondary" className="cursor-pointer hover:bg-secondary/80">
                  传统工艺
                </Badge>
              </div>
            </div>
          </aside>

          <main className="lg:w-3/4">
            <div className="mb-6 flex justify-between items-center">
              <p className="text-muted-foreground">
                找到 {filteredArticles.length} 篇文章
              </p>
              <Button variant="outline" size="sm">
                <Filter className="h-4 w-4 mr-2" />
                筛选
              </Button>
            </div>

            <div className="grid grid-cols-1 gap-8">
              {filteredArticles.map((article) => (
                <ArticleCard key={article.id} article={article} />
              ))}
            </div>

            <div className="mt-12 flex justify-center">
              <div className="flex space-x-2">
                <Button variant="outline" disabled>
                  上一页
                </Button>
                <Button variant="outline" className="bg-primary text-primary-foreground">
                  1
                </Button>
                <Button variant="outline">2</Button>
                <Button variant="outline">3</Button>
                <Button variant="outline">
                  下一页
                </Button>
              </div>
            </div>
          </main>
        </div>
      </div>
    </MainLayout>
  );
}
