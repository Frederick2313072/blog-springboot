import { MainLayout } from "@/components/layout/main-layout";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import Link from "next/link";
import { FileText, TrendingUp, Eye } from "lucide-react";

const mockCategories = [
  {
    id: 1,
    name: "生活方式",
    description: "探索现代生活中的美学与哲学，从日常细节中发现生活的艺术",
    color: "#e3f2fd",
    articleCount: 15,
    viewCount: 12450,
    latestArticle: {
      title: "探索极简主义生活的艺术",
      createdAt: "2024-12-01T10:00:00Z"
    }
  },
  {
    id: 2,
    name: "手工艺",
    description: "传承千年的手工技艺，在现代社会中焕发新的生命力",
    color: "#f1f8e9",
    articleCount: 8,
    viewCount: 6780,
    latestArticle: {
      title: "手工艺品背后的温度",
      createdAt: "2024-11-28T14:30:00Z"
    }
  },
  {
    id: 3,
    name: "艺术设计",
    description: "当代艺术与设计的前沿思考，视觉文化的深度解读",
    color: "#fce4ec",
    articleCount: 12,
    viewCount: 9320,
    latestArticle: {
      title: "当代艺术中的情感表达",
      createdAt: "2024-11-30T16:00:00Z"
    }
  },
  {
    id: 4,
    name: "自然生活",
    description: "回归自然的生活态度，探索人与自然的和谐共生",
    color: "#e8f5e8",
    articleCount: 6,
    viewCount: 4560,
    latestArticle: {
      title: "城市中的自然角落",
      createdAt: "2024-11-25T09:15:00Z"
    }
  },
  {
    id: 5,
    name: "文化思考",
    description: "深度解读文化现象，思考传统与现代的碰撞与融合",
    color: "#fff3e0",
    articleCount: 10,
    viewCount: 7890,
    latestArticle: {
      title: "传统节日在现代社会的意义",
      createdAt: "2024-11-20T11:00:00Z"
    }
  },
  {
    id: 6,
    name: "旅行见闻",
    description: "用心记录旅途中的见闻与感悟，分享世界各地的美好",
    color: "#e1f5fe",
    articleCount: 9,
    viewCount: 8210,
    latestArticle: {
      title: "京都古寺中的禅意时光",
      createdAt: "2024-11-18T08:30:00Z"
    }
  }
];

export default function CategoriesPage() {
  const totalArticles = mockCategories.reduce((sum, cat) => sum + cat.articleCount, 0);
  const totalViews = mockCategories.reduce((sum, cat) => sum + cat.viewCount, 0);

  return (
    <MainLayout>
      <div className="container mx-auto px-4 py-8">
        <header className="mb-12 text-center">
          <h1 className="text-4xl font-bold mb-4">分类浏览</h1>
          <p className="text-xl text-muted-foreground mb-8 max-w-2xl mx-auto">
            按主题探索我们的内容，发现您感兴趣的领域
          </p>
          
          <div className="flex justify-center space-x-8">
            <div className="text-center">
              <div className="text-2xl font-bold">{mockCategories.length}</div>
              <div className="text-sm text-muted-foreground">个分类</div>
            </div>
            <div className="text-center">
              <div className="text-2xl font-bold">{totalArticles}</div>
              <div className="text-sm text-muted-foreground">篇文章</div>
            </div>
            <div className="text-center">
              <div className="text-2xl font-bold">{totalViews.toLocaleString()}</div>
              <div className="text-sm text-muted-foreground">总阅读量</div>
            </div>
          </div>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {mockCategories.map((category) => (
            <Link key={category.id} href={`/categories/${category.id}`} className="group">
              <Card className="h-full hover:shadow-lg transition-all duration-300 group-hover:border-primary/20">
                <CardHeader>
                  <div className="flex items-center justify-between mb-2">
                    <div 
                      className="w-4 h-4 rounded-full"
                      style={{ backgroundColor: category.color }}
                    />
                    <Badge variant="secondary" className="text-xs">
                      {category.articleCount} 篇
                    </Badge>
                  </div>
                  <CardTitle className="group-hover:text-primary transition-colors">
                    {category.name}
                  </CardTitle>
                </CardHeader>
                <CardContent className="space-y-4">
                  <p className="text-muted-foreground text-sm leading-relaxed">
                    {category.description}
                  </p>
                  
                  <div className="flex items-center justify-between text-sm">
                    <div className="flex items-center space-x-1 text-muted-foreground">
                      <FileText className="h-4 w-4" />
                      <span>{category.articleCount} 篇文章</span>
                    </div>
                    <div className="flex items-center space-x-1 text-muted-foreground">
                      <Eye className="h-4 w-4" />
                      <span>{category.viewCount.toLocaleString()}</span>
                    </div>
                  </div>
                  
                  <div className="pt-2 border-t">
                    <p className="text-xs text-muted-foreground mb-1">最新文章</p>
                    <p className="text-sm font-medium truncate">
                      {category.latestArticle.title}
                    </p>
                  </div>
                </CardContent>
              </Card>
            </Link>
          ))}
        </div>

        <section className="mt-16">
          <h2 className="text-2xl font-bold mb-6">热门分类</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {mockCategories
              .sort((a, b) => b.viewCount - a.viewCount)
              .slice(0, 3)
              .map((category, index) => (
                <Link key={category.id} href={`/categories/${category.id}`} className="group">
                  <div className="flex items-center space-x-4 p-4 rounded-lg bg-muted/20 hover:bg-muted/40 transition-colors">
                    <div className="flex items-center justify-center w-8 h-8 rounded-full bg-primary text-primary-foreground text-sm font-bold">
                      {index + 1}
                    </div>
                    <div className="flex-1">
                      <h3 className="font-semibold group-hover:text-primary transition-colors">
                        {category.name}
                      </h3>
                      <p className="text-sm text-muted-foreground">
                        {category.viewCount.toLocaleString()} 次阅读
                      </p>
                    </div>
                    <div className="flex items-center space-x-1 text-muted-foreground">
                      <TrendingUp className="h-4 w-4" />
                    </div>
                  </div>
                </Link>
              ))}
          </div>
        </section>
      </div>
    </MainLayout>
  );
}
