import { MainLayout } from "@/components/layout/main-layout";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import { Heart, Users, BookOpen, Coffee } from "lucide-react";
import Link from "next/link";

const teamMembers = [
  {
    id: 1,
    name: "简·作家",
    role: "创始人 & 主编",
    bio: "生活美学作家，致力于探索现代生活中的美好与意义",
    avatar: "https://images.unsplash.com/photo-1494790108755-2616b612b786?w=100&h=100&fit=crop&crop=face",
    articles: 25
  },
  {
    id: 2,
    name: "工艺大师",
    role: "手工艺顾问",
    bio: "传统工艺传承者，专注于手工艺文化的推广",
    avatar: "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&h=100&fit=crop&crop=face",
    articles: 12
  },
  {
    id: 3,
    name: "设计师小李",
    role: "视觉设计师",
    bio: "专注于用户体验设计，让阅读成为一种享受",
    avatar: "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop&crop=face",
    articles: 8
  }
];

export default function AboutPage() {
  return (
    <MainLayout>
      <div className="container mx-auto px-4 py-8">
        <section className="max-w-4xl mx-auto">
          <header className="text-center mb-16">
            <h1 className="text-4xl md:text-5xl font-bold mb-6">关于 Kinfolk</h1>
            <p className="text-xl text-muted-foreground max-w-2xl mx-auto">
              我们相信生活中的每一个细节都值得被记录和分享，每一份美好都值得被传递和感受
            </p>
          </header>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-12 mb-16">
            <div className="space-y-6">
              <h2 className="text-2xl font-semibold">我们的故事</h2>
              <div className="prose prose-gray dark:prose-invert">
                <p>
                  Kinfolk 诞生于对美好生活的向往和对深度内容的渴望。在这个快节奏的时代，
                  我们希望为读者提供一个可以慢下来、静下心的精神角落。
                </p>
                <p>
                  从生活美学到手工艺术，从自然哲学到文化思考，我们致力于挖掘和分享
                  那些能够触动心灵、启发思考的内容。每一篇文章都经过精心策划和编辑，
                  只为给读者带来最有价值的阅读体验。
                </p>
                <p>
                  我们相信，在这个数字化的世界中，优质的内容和真诚的分享
                  仍然是连接人心最有力的桥梁。
                </p>
              </div>
            </div>

            <div className="space-y-6">
              <h2 className="text-2xl font-semibold">我们的价值观</h2>
              <div className="space-y-4">
                <div className="flex items-start space-x-3">
                  <Heart className="h-6 w-6 text-primary mt-1" />
                  <div>
                    <h3 className="font-medium mb-1">真诚分享</h3>
                    <p className="text-sm text-muted-foreground">
                      每一篇文章都来自真实的体验和深度的思考
                    </p>
                  </div>
                </div>
                <div className="flex items-start space-x-3">
                  <BookOpen className="h-6 w-6 text-primary mt-1" />
                  <div>
                    <h3 className="font-medium mb-1">质量第一</h3>
                    <p className="text-sm text-muted-foreground">
                      宁缺毋滥，只发布有价值、有深度的内容
                    </p>
                  </div>
                </div>
                <div className="flex items-start space-x-3">
                  <Users className="h-6 w-6 text-primary mt-1" />
                  <div>
                    <h3 className="font-medium mb-1">社区共建</h3>
                    <p className="text-sm text-muted-foreground">
                      与读者一起构建一个温暖、有爱的文化社区
                    </p>
                  </div>
                </div>
                <div className="flex items-start space-x-3">
                  <Coffee className="h-6 w-6 text-primary mt-1" />
                  <div>
                    <h3 className="font-medium mb-1">慢生活哲学</h3>
                    <p className="text-sm text-muted-foreground">
                      在快节奏中保持内心的宁静，享受生活的美好
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <section className="mb-16">
            <h2 className="text-2xl font-semibold mb-8 text-center">我们的团队</h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              {teamMembers.map((member) => (
                <Card key={member.id} className="text-center">
                  <CardContent className="pt-6">
                    <Avatar className="h-24 w-24 mx-auto mb-4">
                      <AvatarImage src={member.avatar} />
                      <AvatarFallback>{member.name[0]}</AvatarFallback>
                    </Avatar>
                    <h3 className="font-semibold mb-1">{member.name}</h3>
                    <p className="text-sm text-primary mb-2">{member.role}</p>
                    <p className="text-sm text-muted-foreground mb-4">
                      {member.bio}
                    </p>
                    <div className="text-xs text-muted-foreground">
                      已发布 {member.articles} 篇文章
                    </div>
                  </CardContent>
                </Card>
              ))}
            </div>
          </section>

          <section className="text-center bg-muted/20 rounded-lg p-12">
            <h2 className="text-2xl font-semibold mb-4">加入我们的社区</h2>
            <p className="text-muted-foreground mb-8 max-w-2xl mx-auto">
              如果您也热爱生活、关注美学、愿意分享自己的思考和见解，
              欢迎加入我们的创作者社区，一起传递美好与智慧。
            </p>
            <div className="flex flex-col sm:flex-row gap-4 justify-center">
              <Button size="lg" asChild>
                <Link href="/auth/register">成为作者</Link>
              </Button>
              <Button variant="outline" size="lg" asChild>
                <Link href="/contact">联系我们</Link>
              </Button>
            </div>
          </section>
        </section>
      </div>
    </MainLayout>
  );
}
