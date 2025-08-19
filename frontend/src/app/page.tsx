"use client";

import { MainLayout } from "@/components/layout/main-layout";
import { ArticleCard } from "@/components/article-card";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import Link from "next/link";
import { TrendingUp, Calendar, Users } from "lucide-react";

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
  }
];

const mockCategories = [
  { id: 1, name: "生活方式", articleCount: 15 },
  { id: 2, name: "手工艺", articleCount: 8 },
  { id: 3, name: "艺术设计", articleCount: 12 },
  { id: 4, name: "自然生活", articleCount: 6 }
];

export default function Home() {
  return (
    <MainLayout>
      <div className="relative">
        <section className="hero bg-gradient-to-r from-muted/50 to-muted/20 py-20">
          <div className="container mx-auto px-4 text-center">
            <h1 className="text-4xl md:text-6xl font-bold mb-6">
              分享生活的
              <span className="text-primary">美好</span>
            </h1>
            <p className="text-xl text-muted-foreground mb-8 max-w-2xl mx-auto">
              在这里发现生活、艺术与文化的深度思考，与志同道合的人一起探索世界的美好
            </p>
            <div className="flex flex-col sm:flex-row gap-4 justify-center">
              <Button size="lg" asChild>
                <Link href="/articles">开始阅读</Link>
              </Button>
              <Button variant="outline" size="lg" asChild>
                <Link href="/about">了解更多</Link>
              </Button>
            </div>
          </div>
        </section>

        <section className="py-16">
          <div className="container mx-auto px-4">
            <div className="flex justify-between items-center mb-8">
              <h2 className="text-3xl font-bold">精选文章</h2>
              <Button variant="outline" asChild>
                <Link href="/articles">查看全部</Link>
              </Button>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
              {mockArticles.map((article, index) => (
                <ArticleCard
                  key={article.id}
                  article={article}
                  variant={index === 0 ? "featured" : "default"}
                />
              ))}
            </div>
          </div>
        </section>

        <section className="py-16 bg-muted/20">
          <div className="container mx-auto px-4">
            <h2 className="text-3xl font-bold mb-8 text-center">热门分类</h2>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
              {mockCategories.map((category) => (
                <Link
                  key={category.id}
                  href={`/categories/${category.id}`}
                  className="group"
                >
                  <div className="p-6 rounded-lg bg-background border hover:shadow-md transition-all group-hover:border-primary/20">
                    <h3 className="font-semibold mb-2 group-hover:text-primary transition-colors">
                      {category.name}
                    </h3>
                    <p className="text-sm text-muted-foreground">
                      {category.articleCount} 篇文章
                    </p>
                  </div>
                </Link>
              ))}
            </div>
          </div>
        </section>

        <section className="py-16">
          <div className="container mx-auto px-4">
            <h2 className="text-3xl font-bold mb-8 text-center">网站统计</h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
              <div className="text-center">
                <div className="flex justify-center mb-4">
                  <TrendingUp className="h-12 w-12 text-primary" />
                </div>
                <h3 className="text-2xl font-bold mb-2">1,234</h3>
                <p className="text-muted-foreground">总文章数</p>
              </div>
              <div className="text-center">
                <div className="flex justify-center mb-4">
                  <Users className="h-12 w-12 text-primary" />
                </div>
                <h3 className="text-2xl font-bold mb-2">5,678</h3>
                <p className="text-muted-foreground">注册用户</p>
              </div>
              <div className="text-center">
                <div className="flex justify-center mb-4">
                  <Calendar className="h-12 w-12 text-primary" />
                </div>
                <h3 className="text-2xl font-bold mb-2">365</h3>
                <p className="text-muted-foreground">运营天数</p>
              </div>
            </div>
          </div>
        </section>
      </div>
    </MainLayout>
  );
}
