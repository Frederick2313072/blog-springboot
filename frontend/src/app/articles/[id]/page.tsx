import { MainLayout } from "@/components/layout/main-layout";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import { Separator } from "@/components/ui/separator";
import { ArticleInteractions } from "@/components/article-interactions";
import { CommentSection } from "@/components/comment-section";
import { Heart, MessageCircle, Share2, Eye, Bookmark } from "lucide-react";
import Image from "next/image";
import Link from "next/link";
import { formatDate } from "@/lib/utils";

const mockArticle = {
  id: 1,
  title: "探索极简主义生活的艺术",
  content: `
    <p>在这个信息爆炸的时代，极简主义不仅是一种生活方式，更是一种内心的净化。当我们学会放下不必要的物质追求，专注于真正重要的事物时，生活会变得更加清晰和有意义。</p>
    
    <h2>什么是极简主义？</h2>
    <p>极简主义并不意味着拥有得越少越好，而是要拥有对的东西。它关注的是质量而非数量，体验而非物质，关系而非拥有。</p>
    
    <h2>实践极简主义的方法</h2>
    <p>1. <strong>断舍离</strong>：定期整理物品，只保留真正需要和喜爱的</p>
    <p>2. <strong>专注当下</strong>：减少多任务处理，专注于当前正在做的事情</p>
    <p>3. <strong>简化日程</strong>：减少不必要的承诺和活动</p>
    
    <h2>极简主义的好处</h2>
    <p>通过实践极简主义，我们可以获得更多的时间、空间和精神自由。它帮助我们识别真正重要的事物，减少压力，提高生活质量。</p>
  `,
  summary: "从物质的简化到精神的专注，探讨如何在现代社会中实践极简主义，找到内心的平静与生活的本质。",
  coverImage: "https://images.unsplash.com/photo-1560472354-b33ff0c44a43?w=1200&h=600&fit=crop",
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
    avatar: "https://images.unsplash.com/100/100",
    bio: "生活美学作家，专注于探索现代生活中的美好与意义",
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
};

const mockComments = [
  {
    id: 1,
    content: "这篇文章写得很好，极简主义确实能让生活更有质量。我最近也在尝试断舍离，感觉心情都轻松了很多。",
    author: {
      id: 2,
      username: "reader_one",
      email: "reader@example.com",
      nickname: "读者一号",
      avatar: "https://images.unsplash.com/photo-1527980965255-d3b416303d12?w=80&h=80&fit=crop&crop=face",
      bio: "热爱阅读的普通人",
      createdAt: "2024-01-01T00:00:00Z",
      updatedAt: "2024-01-01T00:00:00Z"
    },
    articleId: 1,
    likeCount: 5,
    createdAt: "2024-12-01T11:30:00Z",
    updatedAt: "2024-12-01T11:30:00Z",
    replies: []
  },
  {
    id: 2,
    content: "感谢分享！想问一下作者在实践极简主义的过程中遇到过什么困难吗？",
    author: {
      id: 3,
      username: "curious_mind",
      email: "curious@example.com",
      nickname: "好奇心",
      avatar: "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=80&h=80&fit=crop&crop=face",
      bio: "永远保持好奇心",
      createdAt: "2024-01-01T00:00:00Z",
      updatedAt: "2024-01-01T00:00:00Z"
    },
    articleId: 1,
    likeCount: 3,
    createdAt: "2024-12-01T12:45:00Z",
    updatedAt: "2024-12-01T12:45:00Z",
    replies: [
      {
        id: 3,
        content: "我觉得最大的困难是如何判断什么是真正需要的，这需要不断的自省和调整。",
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
        articleId: 1,
        parentId: 2,
        likeCount: 8,
        createdAt: "2024-12-01T13:15:00Z",
        updatedAt: "2024-12-01T13:15:00Z",
        replies: []
      }
    ]
  }
];

export default function ArticleDetailPage({ params }: { params: { id: string } }) {
  return (
    <MainLayout>
      <article className="container mx-auto px-4 py-8 max-w-4xl">
        <header className="mb-8">
          <div className="flex items-center gap-2 mb-4">
            <Badge variant="secondary">{mockArticle.category.name}</Badge>
            <time className="text-sm text-muted-foreground">
              {formatDate(mockArticle.createdAt)}
            </time>
          </div>
          
          <h1 className="text-4xl md:text-5xl font-bold mb-6 leading-tight">
            {mockArticle.title}
          </h1>
          
          <p className="text-xl text-muted-foreground mb-8">
            {mockArticle.summary}
          </p>

          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-4">
              <Avatar className="h-12 w-12">
                <AvatarImage src={mockArticle.author.avatar} />
                <AvatarFallback>
                  {mockArticle.author.nickname?.[0] || mockArticle.author.username[0]}
                </AvatarFallback>
              </Avatar>
              <div>
                <p className="font-semibold">{mockArticle.author.nickname || mockArticle.author.username}</p>
                <p className="text-sm text-muted-foreground">{mockArticle.author.bio}</p>
              </div>
            </div>

            <ArticleInteractions
              articleId={mockArticle.id}
              initialLikes={mockArticle.likeCount}
              commentsCount={mockComments.length}
            />
          </div>
        </header>

        {mockArticle.coverImage && (
          <div className="relative aspect-video mb-8 rounded-lg overflow-hidden">
            <Image
              src={mockArticle.coverImage}
              alt={mockArticle.title}
              fill
              className="object-cover"
            />
          </div>
        )}

        <div className="prose prose-gray dark:prose-invert max-w-none mb-8">
          <div dangerouslySetInnerHTML={{ __html: mockArticle.content }} />
        </div>

        <div className="flex flex-wrap gap-2 mb-8">
          {mockArticle.tags.map((tag) => (
            <Link key={tag.id} href={`/tags/${tag.id}`}>
              <Badge variant="outline" className="hover:bg-secondary">
                #{tag.name}
              </Badge>
            </Link>
          ))}
        </div>

        <Separator className="mb-8" />

        <div className="flex items-center justify-between text-sm text-muted-foreground mb-8">
          <div className="flex items-center space-x-6">
            <div className="flex items-center space-x-1">
              <Eye className="h-4 w-4" />
              <span>{mockArticle.viewCount} 次阅读</span>
            </div>
            <div className="flex items-center space-x-1">
              <Heart className="h-4 w-4" />
              <span>{mockArticle.likeCount} 次点赞</span>
            </div>
            <div className="flex items-center space-x-1">
              <MessageCircle className="h-4 w-4" />
              <span>0 条评论</span>
            </div>
          </div>
          <div>
            最后更新于 {formatDate(mockArticle.updatedAt)}
          </div>
        </div>

        <section className="border rounded-lg p-6 bg-muted/20">
          <h3 className="text-xl font-semibold mb-4">关于作者</h3>
          <div className="flex items-start space-x-4">
            <Avatar className="h-16 w-16">
              <AvatarImage src={mockArticle.author.avatar} />
              <AvatarFallback>
                {mockArticle.author.nickname?.[0] || mockArticle.author.username[0]}
              </AvatarFallback>
            </Avatar>
            <div className="flex-1">
              <h4 className="font-semibold mb-2">{mockArticle.author.nickname || mockArticle.author.username}</h4>
              <p className="text-muted-foreground mb-4">{mockArticle.author.bio}</p>
              <Button variant="outline" size="sm" asChild>
                <Link href={`/authors/${mockArticle.author.id}`}>
                  查看更多文章
                </Link>
              </Button>
            </div>
          </div>
        </section>

        <div className="mt-12">
          <CommentSection articleId={mockArticle.id} comments={mockComments} />
        </div>
      </article>
    </MainLayout>
  );
}
