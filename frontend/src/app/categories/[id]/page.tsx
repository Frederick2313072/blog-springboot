import { MainLayout } from "@/components/layout/main-layout";
import { ArticleCard } from "@/components/article-card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { ArrowLeft } from "lucide-react";
import Link from "next/link";

const mockCategory = {
  id: 1,
  name: "生活方式",
  description: "探索现代生活中的美学与哲学，从日常细节中发现生活的艺术",
  color: "#e3f2fd",
  articleCount: 15
};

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
    category: mockCategory,
    tags: [
      { id: 1, name: "极简主义", color: "#f3e5f5" },
      { id: 2, name: "生活美学", color: "#e8f5e8" },
      { id: 3, name: "内心净化", color: "#fff3e0" }
    ],
    createdAt: "2024-12-01T10:00:00Z",
    updatedAt: "2024-12-01T10:00:00Z"
  },
  {
    id: 4,
    title: "慢生活的智慧",
    content: "在快节奏的现代社会中，学会慢下来是一种智慧...",
    summary: "探讨慢生活的哲学，如何在忙碌中保持内心的宁静，享受生活的每一个瞬间。",
    coverImage: "https://images.unsplash.com/photo-1452690700222-8a2a1a109f4c?w=800&h=400&fit=crop",
    status: "published",
    viewCount: 892,
    likeCount: 56,
    favoriteCount: 21,
    shareCount: 7,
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
    category: mockCategory,
    tags: [
      { id: 10, name: "慢生活", color: "#f3e5f5" },
      { id: 11, name: "内心宁静", color: "#e8f5e8" },
      { id: 2, name: "生活美学", color: "#fff3e0" }
    ],
    createdAt: "2024-11-22T15:45:00Z",
    updatedAt: "2024-11-22T15:45:00Z"
  },
  {
    id: 5,
    title: "家居美学的基本原则",
    content: "打造温馨舒适的居住空间，需要遵循一些基本的美学原则...",
    summary: "从色彩搭配到空间布局，分享创造美好家居环境的实用技巧和设计理念。",
    coverImage: "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?w=800&h=400&fit=crop",
    status: "published",
    viewCount: 1234,
    likeCount: 78,
    favoriteCount: 29,
    shareCount: 11,
    author: {
      id: 4,
      username: "home_designer",
      email: "design@example.com",
      nickname: "家居设计师",
      avatar: "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop&crop=face",
      bio: "专注家居美学设计",
      createdAt: "2024-01-01T00:00:00Z",
      updatedAt: "2024-01-01T00:00:00Z"
    },
    category: mockCategory,
    tags: [
      { id: 12, name: "家居设计", color: "#f3e5f5" },
      { id: 13, name: "空间美学", color: "#e8f5e8" },
      { id: 2, name: "生活美学", color: "#fff3e0" }
    ],
    createdAt: "2024-11-15T12:20:00Z",
    updatedAt: "2024-11-15T12:20:00Z"
  }
];

export default function CategoryPage({ params }: { params: { id: string } }) {
  return (
    <MainLayout>
      <div className="container mx-auto px-4 py-8">
        <div className="mb-8">
          <Button variant="ghost" size="sm" asChild className="mb-4">
            <Link href="/categories">
              <ArrowLeft className="h-4 w-4 mr-2" />
              返回分类
            </Link>
          </Button>
          
          <div className="flex items-center space-x-4 mb-4">
            <div 
              className="w-6 h-6 rounded-full"
              style={{ backgroundColor: mockCategory.color }}
            />
            <h1 className="text-4xl font-bold">{mockCategory.name}</h1>
          </div>
          
          <p className="text-xl text-muted-foreground mb-6">
            {mockCategory.description}
          </p>
          
          <div className="flex items-center space-x-6">
            <Badge variant="secondary">
              {mockCategory.articleCount} 篇文章
            </Badge>
            <div className="text-sm text-muted-foreground">
              总阅读量: {mockArticles.reduce((sum, article) => sum + article.viewCount, 0).toLocaleString()}
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 gap-8">
          {mockArticles.map((article) => (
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
            <Button variant="outline">
              下一页
            </Button>
          </div>
        </div>
      </div>
    </MainLayout>
  );
}
