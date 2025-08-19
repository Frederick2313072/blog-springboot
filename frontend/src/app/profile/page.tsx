"use client";

import { MainLayout } from "@/components/layout/main-layout";
import { ArticleCard } from "@/components/article-card";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import { Badge } from "@/components/ui/badge";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Edit, Settings, Heart, Bookmark, MessageCircle, FileText } from "lucide-react";
import Link from "next/link";

const mockUser = {
  id: 1,
  username: "jane_writer",
  email: "jane@example.com",
  nickname: "简·作家",
  avatar: "https://images.unsplash.com/photo-1494790108755-2616b612b786?w=100&h=100&fit=crop&crop=face",
  bio: "生活美学作家，专注于探索现代生活中的美好与意义。喜欢在文字中寻找生活的诗意，在平凡中发现不平凡。",
  createdAt: "2024-01-01T00:00:00Z",
  stats: {
    articlesCount: 25,
    likesCount: 1234,
    favoritesCount: 567,
    commentsCount: 89,
    followersCount: 892,
    followingCount: 156
  }
};

const mockUserArticles = [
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
    author: mockUser,
    category: {
      id: 1,
      name: "生活方式",
      description: "关于生活美学的思考",
      color: "#e3f2fd"
    },
    tags: [
      { id: 1, name: "极简主义", color: "#f3e5f5" },
      { id: 2, name: "生活美学", color: "#e8f5e8" }
    ],
    createdAt: "2024-12-01T10:00:00Z",
    updatedAt: "2024-12-01T10:00:00Z"
  }
];

export default function ProfilePage() {
  return (
    <MainLayout>
      <div className="container mx-auto px-4 py-8">
        <div className="max-w-4xl mx-auto">
          <Card className="mb-8">
            <CardContent className="pt-6">
              <div className="flex flex-col md:flex-row items-start space-y-4 md:space-y-0 md:space-x-6">
                <Avatar className="h-24 w-24">
                  <AvatarImage src={mockUser.avatar} />
                  <AvatarFallback className="text-2xl">
                    {mockUser.nickname?.[0] || mockUser.username[0]}
                  </AvatarFallback>
                </Avatar>
                
                <div className="flex-1">
                  <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-4">
                    <div>
                      <h1 className="text-2xl font-bold">{mockUser.nickname || mockUser.username}</h1>
                      <p className="text-muted-foreground">@{mockUser.username}</p>
                    </div>
                    <div className="flex space-x-2 mt-4 sm:mt-0">
                      <Button variant="outline" size="sm">
                        <Edit className="h-4 w-4 mr-2" />
                        编辑资料
                      </Button>
                      <Button variant="outline" size="sm">
                        <Settings className="h-4 w-4 mr-2" />
                        设置
                      </Button>
                    </div>
                  </div>
                  
                  <p className="text-muted-foreground mb-4">
                    {mockUser.bio}
                  </p>
                  
                  <div className="grid grid-cols-3 md:grid-cols-6 gap-4 text-center">
                    <div>
                      <div className="text-2xl font-bold">{mockUser.stats.articlesCount}</div>
                      <div className="text-xs text-muted-foreground">文章</div>
                    </div>
                    <div>
                      <div className="text-2xl font-bold">{mockUser.stats.likesCount}</div>
                      <div className="text-xs text-muted-foreground">点赞</div>
                    </div>
                    <div>
                      <div className="text-2xl font-bold">{mockUser.stats.favoritesCount}</div>
                      <div className="text-xs text-muted-foreground">收藏</div>
                    </div>
                    <div>
                      <div className="text-2xl font-bold">{mockUser.stats.commentsCount}</div>
                      <div className="text-xs text-muted-foreground">评论</div>
                    </div>
                    <div>
                      <div className="text-2xl font-bold">{mockUser.stats.followersCount}</div>
                      <div className="text-xs text-muted-foreground">关注者</div>
                    </div>
                    <div>
                      <div className="text-2xl font-bold">{mockUser.stats.followingCount}</div>
                      <div className="text-xs text-muted-foreground">关注中</div>
                    </div>
                  </div>
                </div>
              </div>
            </CardContent>
          </Card>

          <Tabs defaultValue="articles" className="w-full">
            <TabsList className="grid w-full grid-cols-4">
              <TabsTrigger value="articles">我的文章</TabsTrigger>
              <TabsTrigger value="liked">点赞的</TabsTrigger>
              <TabsTrigger value="favorites">收藏的</TabsTrigger>
              <TabsTrigger value="drafts">草稿</TabsTrigger>
            </TabsList>
            
            <TabsContent value="articles" className="space-y-6">
              <div className="flex justify-between items-center">
                <h2 className="text-xl font-semibold">我的文章</h2>
                <Button asChild>
                  <Link href="/write">写新文章</Link>
                </Button>
              </div>
              <div className="grid grid-cols-1 gap-6">
                {mockUserArticles.map((article) => (
                  <ArticleCard key={article.id} article={article} />
                ))}
              </div>
            </TabsContent>
            
            <TabsContent value="liked" className="space-y-6">
              <h2 className="text-xl font-semibold">点赞的文章</h2>
              <div className="text-center py-12">
                <Heart className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
                <p className="text-muted-foreground">您还没有点赞任何文章</p>
              </div>
            </TabsContent>
            
            <TabsContent value="favorites" className="space-y-6">
              <h2 className="text-xl font-semibold">收藏的文章</h2>
              <div className="text-center py-12">
                <Bookmark className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
                <p className="text-muted-foreground">您还没有收藏任何文章</p>
              </div>
            </TabsContent>
            
            <TabsContent value="drafts" className="space-y-6">
              <div className="flex justify-between items-center">
                <h2 className="text-xl font-semibold">草稿箱</h2>
                <Button asChild>
                  <Link href="/write">写新文章</Link>
                </Button>
              </div>
              <div className="text-center py-12">
                <FileText className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
                <p className="text-muted-foreground">草稿箱是空的</p>
              </div>
            </TabsContent>
          </Tabs>
        </div>
      </div>
    </MainLayout>
  );
}
