"use client";

import { Button } from "@/components/ui/button";
import { Heart, Bookmark, Share2, MessageCircle } from "lucide-react";
import { useState } from "react";
import { useAuth } from "@/contexts/auth-context";

interface ArticleInteractionsProps {
  articleId: number;
  initialLikes: number;
  initialIsLiked?: boolean;
  initialIsFavorited?: boolean;
  commentsCount?: number;
  onComment?: () => void;
}

export function ArticleInteractions({
  articleId,
  initialLikes,
  initialIsLiked = false,
  initialIsFavorited = false,
  commentsCount = 0,
  onComment
}: ArticleInteractionsProps) {
  const { isAuthenticated } = useAuth();
  const [isLiked, setIsLiked] = useState(initialIsLiked);
  const [isFavorited, setIsFavorited] = useState(initialIsFavorited);
  const [likeCount, setLikeCount] = useState(initialLikes);

  const handleLike = async () => {
    if (!isAuthenticated) {
      window.location.href = "/auth/login";
      return;
    }

    try {
      setIsLiked(!isLiked);
      setLikeCount(prev => isLiked ? prev - 1 : prev + 1);
      
      console.log("点赞文章:", articleId, !isLiked);
    } catch (error) {
      setIsLiked(isLiked);
      setLikeCount(initialLikes);
      console.error("点赞失败:", error);
    }
  };

  const handleFavorite = async () => {
    if (!isAuthenticated) {
      window.location.href = "/auth/login";
      return;
    }

    try {
      setIsFavorited(!isFavorited);
      console.log("收藏文章:", articleId, !isFavorited);
    } catch (error) {
      setIsFavorited(isFavorited);
      console.error("收藏失败:", error);
    }
  };

  const handleShare = async () => {
    if (navigator.share) {
      try {
        await navigator.share({
          title: "分享文章",
          url: window.location.href,
        });
      } catch (error) {
        console.log("分享取消或失败");
      }
    } else {
      navigator.clipboard.writeText(window.location.href);
      alert("链接已复制到剪贴板");
    }
  };

  return (
    <div className="flex items-center space-x-4">
      <Button
        variant={isLiked ? "default" : "outline"}
        size="sm"
        onClick={handleLike}
        className={isLiked ? "text-red-600 border-red-600" : ""}
      >
        <Heart className={`h-4 w-4 mr-2 ${isLiked ? "fill-current" : ""}`} />
        {likeCount}
      </Button>

      <Button
        variant={isFavorited ? "default" : "outline"}
        size="sm"
        onClick={handleFavorite}
        className={isFavorited ? "text-yellow-600 border-yellow-600" : ""}
      >
        <Bookmark className={`h-4 w-4 mr-2 ${isFavorited ? "fill-current" : ""}`} />
        收藏
      </Button>

      <Button variant="outline" size="sm" onClick={handleShare}>
        <Share2 className="h-4 w-4 mr-2" />
        分享
      </Button>

      {onComment && (
        <Button variant="outline" size="sm" onClick={onComment}>
          <MessageCircle className="h-4 w-4 mr-2" />
          {commentsCount}
        </Button>
      )}
    </div>
  );
}

