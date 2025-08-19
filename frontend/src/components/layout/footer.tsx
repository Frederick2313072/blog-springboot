import Link from "next/link";

export function Footer() {
  return (
    <footer className="border-t bg-background">
      <div className="container mx-auto px-4 py-12">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
          <div className="space-y-4">
            <h3 className="text-lg font-semibold">Kinfolk</h3>
            <p className="text-muted-foreground text-sm">
              现代化的博客平台，致力于分享生活、艺术与文化的美好。
            </p>
          </div>

          <div className="space-y-4">
            <h4 className="font-medium">导航</h4>
            <ul className="space-y-2 text-sm">
              <li>
                <Link href="/" className="text-muted-foreground hover:text-foreground transition-colors">
                  首页
                </Link>
              </li>
              <li>
                <Link href="/articles" className="text-muted-foreground hover:text-foreground transition-colors">
                  文章
                </Link>
              </li>
              <li>
                <Link href="/categories" className="text-muted-foreground hover:text-foreground transition-colors">
                  分类
                </Link>
              </li>
              <li>
                <Link href="/about" className="text-muted-foreground hover:text-foreground transition-colors">
                  关于
                </Link>
              </li>
            </ul>
          </div>

          <div className="space-y-4">
            <h4 className="font-medium">社区</h4>
            <ul className="space-y-2 text-sm">
              <li>
                <Link href="/tags" className="text-muted-foreground hover:text-foreground transition-colors">
                  标签
                </Link>
              </li>
              <li>
                <Link href="/authors" className="text-muted-foreground hover:text-foreground transition-colors">
                  作者
                </Link>
              </li>
              <li>
                <Link href="/contact" className="text-muted-foreground hover:text-foreground transition-colors">
                  联系我们
                </Link>
              </li>
            </ul>
          </div>

          <div className="space-y-4">
            <h4 className="font-medium">订阅</h4>
            <p className="text-sm text-muted-foreground">
              订阅我们的邮件列表，获取最新文章更新
            </p>
            <div className="flex space-x-2">
              <input
                type="email"
                placeholder="邮箱地址"
                className="flex-1 px-3 py-2 text-sm border border-input bg-background rounded-md"
              />
              <button className="px-4 py-2 text-sm bg-primary text-primary-foreground rounded-md hover:bg-primary/90">
                订阅
              </button>
            </div>
          </div>
        </div>

        <div className="mt-8 pt-8 border-t">
          <div className="flex flex-col sm:flex-row justify-between items-center space-y-4 sm:space-y-0">
            <p className="text-sm text-muted-foreground">
              © 2024 Kinfolk. 保留所有权利。
            </p>
            <div className="flex space-x-6 text-sm">
              <Link href="/privacy" className="text-muted-foreground hover:text-foreground transition-colors">
                隐私政策
              </Link>
              <Link href="/terms" className="text-muted-foreground hover:text-foreground transition-colors">
                使用条款
              </Link>
            </div>
          </div>
        </div>
      </div>
    </footer>
  );
}

