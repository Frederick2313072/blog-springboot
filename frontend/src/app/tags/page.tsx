import { MainLayout } from "@/components/layout/main-layout";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent } from "@/components/ui/card";
import { Hash, TrendingUp } from "lucide-react";
import Link from "next/link";

const mockTags = [
  { id: 1, name: "极简主义", color: "#f3e5f5", articleCount: 12, viewCount: 8540 },
  { id: 2, name: "生活美学", color: "#e8f5e8", articleCount: 18, viewCount: 12340 },
  { id: 3, name: "手工制作", color: "#fff3e0", articleCount: 8, viewCount: 5670 },
  { id: 4, name: "传统工艺", color: "#fce4ec", articleCount: 6, viewCount: 4210 },
  { id: 5, name: "城市自然", color: "#e1f5fe", articleCount: 9, viewCount: 6780 },
  { id: 6, name: "匠人精神", color: "#f1f8e9", articleCount: 5, viewCount: 3890 },
  { id: 7, name: "内心净化", color: "#e8eaf6", articleCount: 7, viewCount: 5120 },
  { id: 8, name: "环保", color: "#e0f2f1", articleCount: 4, viewCount: 2340 },
  { id: 9, name: "可持续", color: "#fafafa", articleCount: 6, viewCount: 3450 },
  { id: 10, name: "慢生活", color: "#fff8e1", articleCount: 10, viewCount: 7650 }
];

export default function TagsPage() {
  const sortedByPopularity = [...mockTags].sort((a, b) => b.viewCount - a.viewCount);
  const sortedByCount = [...mockTags].sort((a, b) => b.articleCount - a.articleCount);

  return (
    <MainLayout>
      <div className="container mx-auto px-4 py-8">
        <header className="mb-12 text-center">
          <h1 className="text-4xl font-bold mb-4">标签云</h1>
          <p className="text-xl text-muted-foreground mb-8 max-w-2xl mx-auto">
            通过标签发现相关内容，探索您感兴趣的主题
          </p>
        </header>

        <section className="mb-12">
          <h2 className="text-2xl font-semibold mb-6">所有标签</h2>
          <div className="flex flex-wrap gap-3">
            {mockTags.map((tag) => (
              <Link key={tag.id} href={`/tags/${tag.id}`}>
                <Badge 
                  variant="secondary" 
                  className="text-sm py-2 px-4 hover:bg-secondary/80 transition-colors cursor-pointer"
                  style={{ backgroundColor: tag.color }}
                >
                  <Hash className="h-3 w-3 mr-1" />
                  {tag.name}
                  <span className="ml-2 text-xs opacity-70">
                    {tag.articleCount}
                  </span>
                </Badge>
              </Link>
            ))}
          </div>
        </section>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          <section>
            <h2 className="text-xl font-semibold mb-4 flex items-center">
              <TrendingUp className="h-5 w-5 mr-2" />
              热门标签
            </h2>
            <div className="space-y-3">
              {sortedByPopularity.slice(0, 8).map((tag, index) => (
                <Link key={tag.id} href={`/tags/${tag.id}`} className="group">
                  <Card className="hover:shadow-md transition-shadow">
                    <CardContent className="p-4">
                      <div className="flex items-center justify-between">
                        <div className="flex items-center space-x-3">
                          <div className="flex items-center justify-center w-8 h-8 rounded-full bg-primary text-primary-foreground text-sm font-bold">
                            {index + 1}
                          </div>
                          <div>
                            <h3 className="font-medium group-hover:text-primary transition-colors">
                              #{tag.name}
                            </h3>
                            <p className="text-sm text-muted-foreground">
                              {tag.viewCount.toLocaleString()} 次阅读
                            </p>
                          </div>
                        </div>
                        <Badge variant="outline">
                          {tag.articleCount} 篇
                        </Badge>
                      </div>
                    </CardContent>
                  </Card>
                </Link>
              ))}
            </div>
          </section>

          <section>
            <h2 className="text-xl font-semibold mb-4 flex items-center">
              <Hash className="h-5 w-5 mr-2" />
              文章最多
            </h2>
            <div className="space-y-3">
              {sortedByCount.slice(0, 8).map((tag, index) => (
                <Link key={tag.id} href={`/tags/${tag.id}`} className="group">
                  <Card className="hover:shadow-md transition-shadow">
                    <CardContent className="p-4">
                      <div className="flex items-center justify-between">
                        <div className="flex items-center space-x-3">
                          <div 
                            className="w-4 h-4 rounded-full"
                            style={{ backgroundColor: tag.color }}
                          />
                          <div>
                            <h3 className="font-medium group-hover:text-primary transition-colors">
                              #{tag.name}
                            </h3>
                            <p className="text-sm text-muted-foreground">
                              {tag.articleCount} 篇文章
                            </p>
                          </div>
                        </div>
                        <div className="text-xs text-muted-foreground">
                          {tag.viewCount.toLocaleString()} 阅读
                        </div>
                      </div>
                    </CardContent>
                  </Card>
                </Link>
              ))}
            </div>
          </section>
        </div>
      </div>
    </MainLayout>
  );
}

