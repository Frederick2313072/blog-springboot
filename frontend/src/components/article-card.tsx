"use client";

import Link from "next/link";
import Image from "next/image";
import { Card, CardContent, CardFooter } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import { Heart, MessageCircle, Share2, Eye } from "lucide-react";
import { Article } from "@/types";
import { formatDate } from "@/lib/utils";

interface ArticleCardProps {
  article: Article;
  variant?: "default" | "featured" | "compact";
}

export function ArticleCard({ article, variant = "default" }: ArticleCardProps) {
  const isFeature = variant === "featured";
  const isCompact = variant === "compact";

  return (
    <Card className={`overflow-hidden hover:shadow-lg transition-shadow ${
      isFeature ? "md:flex md:max-w-4xl" : ""
    }`}>
      {article.coverImage && (
        <div className={`relative ${
          isFeature 
            ? "md:w-1/2" 
            : isCompact 
              ? "h-32" 
              : "h-48"
        } bg-muted`}>
          <Image
            src={article.coverImage}
            alt={article.title}
            fill
            className="object-cover"
          />
        </div>
      )}
      
      <div className={isFeature ? "md:w-1/2" : ""}>
        <CardContent className="p-6">
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <Badge variant="secondary">{article.category.name}</Badge>
              <time className="text-sm text-muted-foreground">
                {formatDate(article.createdAt)}
              </time>
            </div>

            <div className="space-y-2">
              <Link href={`/articles/${article.id}`}>
                <h3 className={`font-semibold line-clamp-2 hover:text-primary transition-colors ${
                  isFeature ? "text-2xl" : isCompact ? "text-lg" : "text-xl"
                }`}>
                  {article.title}
                </h3>
              </Link>
              
              {article.summary && (
                <p className={`text-muted-foreground line-clamp-3 ${
                  isCompact ? "text-sm" : ""
                }`}>
                  {article.summary}
                </p>
              )}
            </div>

            <div className="flex flex-wrap gap-2">
              {article.tags.slice(0, 3).map((tag) => (
                <Badge key={tag.id} variant="outline" className="text-xs">
                  {tag.name}
                </Badge>
              ))}
            </div>
          </div>
        </CardContent>

        <CardFooter className="p-6 pt-0">
          <div className="flex items-center justify-between w-full">
            <div className="flex items-center space-x-2">
              <Avatar className="h-8 w-8">
                <AvatarImage src={article.author.avatar} />
                <AvatarFallback>
                  {article.author.nickname?.[0] || article.author.username[0]}
                </AvatarFallback>
              </Avatar>
              <div className="text-sm">
                <p className="font-medium">{article.author.nickname || article.author.username}</p>
              </div>
            </div>

            <div className="flex items-center space-x-4 text-sm text-muted-foreground">
              <div className="flex items-center space-x-1">
                <Eye className="h-4 w-4" />
                <span>{article.viewCount}</span>
              </div>
              <div className="flex items-center space-x-1">
                <Heart className="h-4 w-4" />
                <span>{article.likeCount}</span>
              </div>
              <div className="flex items-center space-x-1">
                <MessageCircle className="h-4 w-4" />
                <span>0</span>
              </div>
            </div>
          </div>
        </CardFooter>
      </div>
    </Card>
  );
}
