"use client";

import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import { Heart, Reply, MoreHorizontal } from "lucide-react";
import { useState } from "react";
import { useAuth } from "@/contexts/auth-context";
import { Comment } from "@/types";
import { formatRelativeTime } from "@/lib/utils";
import Link from "next/link";

interface CommentSectionProps {
  articleId: number;
  comments: Comment[];
}

interface CommentItemProps {
  comment: Comment;
  onReply?: (commentId: number) => void;
}

function CommentItem({ comment, onReply }: CommentItemProps) {
  const [isLiked, setIsLiked] = useState(false);
  const [showReplyForm, setShowReplyForm] = useState(false);

  return (
    <div className="space-y-3">
      <div className="flex space-x-3">
        <Avatar className="h-8 w-8">
          <AvatarImage src={comment.author.avatar} />
          <AvatarFallback>
            {comment.author.nickname?.[0] || comment.author.username[0]}
          </AvatarFallback>
        </Avatar>
        
        <div className="flex-1 space-y-2">
          <div className="flex items-center space-x-2">
            <span className="font-medium text-sm">
              {comment.author.nickname || comment.author.username}
            </span>
            <span className="text-xs text-muted-foreground">
              {formatRelativeTime(comment.createdAt)}
            </span>
          </div>
          
          <p className="text-sm">{comment.content}</p>
          
          <div className="flex items-center space-x-4">
            <Button
              variant="ghost"
              size="sm"
              onClick={() => setIsLiked(!isLiked)}
              className="h-auto p-0 text-xs text-muted-foreground hover:text-foreground"
            >
              <Heart className={`h-3 w-3 mr-1 ${isLiked ? "fill-current text-red-500" : ""}`} />
              {comment.likeCount + (isLiked ? 1 : 0)}
            </Button>
            
            <Button
              variant="ghost"
              size="sm"
              onClick={() => setShowReplyForm(!showReplyForm)}
              className="h-auto p-0 text-xs text-muted-foreground hover:text-foreground"
            >
              <Reply className="h-3 w-3 mr-1" />
              回复
            </Button>
            
            <Button
              variant="ghost"
              size="sm"
              className="h-auto p-0 text-xs text-muted-foreground hover:text-foreground"
            >
              <MoreHorizontal className="h-3 w-3" />
            </Button>
          </div>
          
          {showReplyForm && (
            <div className="mt-3 space-y-2">
              <Textarea
                placeholder="写下您的回复..."
                rows={3}
                className="text-sm"
              />
              <div className="flex space-x-2">
                <Button size="sm">发送</Button>
                <Button 
                  variant="outline" 
                  size="sm"
                  onClick={() => setShowReplyForm(false)}
                >
                  取消
                </Button>
              </div>
            </div>
          )}
        </div>
      </div>
      
      {comment.replies && comment.replies.length > 0 && (
        <div className="ml-11 space-y-3 border-l border-muted pl-4">
          {comment.replies.map((reply) => (
            <CommentItem key={reply.id} comment={reply} onReply={onReply} />
          ))}
        </div>
      )}
    </div>
  );
}

export function CommentSection({ articleId, comments }: CommentSectionProps) {
  const { isAuthenticated, user } = useAuth();
  const [newComment, setNewComment] = useState("");

  const handleSubmitComment = () => {
    if (!isAuthenticated) {
      window.location.href = "/auth/login";
      return;
    }

    if (!newComment.trim()) return;

    console.log("发表评论:", { articleId, content: newComment });
    setNewComment("");
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>评论 ({comments.length})</CardTitle>
      </CardHeader>
      <CardContent className="space-y-6">
        {isAuthenticated ? (
          <div className="space-y-4">
            <div className="flex space-x-3">
              <Avatar className="h-8 w-8">
                <AvatarImage src={user?.avatar} />
                <AvatarFallback>
                  {user?.nickname?.[0] || user?.username[0]}
                </AvatarFallback>
              </Avatar>
              <div className="flex-1 space-y-2">
                <Textarea
                  placeholder="写下您的想法..."
                  value={newComment}
                  onChange={(e) => setNewComment(e.target.value)}
                  rows={3}
                />
                <div className="flex justify-end">
                  <Button onClick={handleSubmitComment} disabled={!newComment.trim()}>
                    发表评论
                  </Button>
                </div>
              </div>
            </div>
          </div>
        ) : (
          <div className="text-center py-8 border border-dashed rounded-lg">
            <p className="text-muted-foreground mb-4">登录后参与讨论</p>
            <Button asChild>
              <Link href="/auth/login">登录</Link>
            </Button>
          </div>
        )}

        {comments.length > 0 ? (
          <div className="space-y-6">
            {comments.map((comment) => (
              <CommentItem key={comment.id} comment={comment} />
            ))}
          </div>
        ) : (
          <div className="text-center py-8">
            <p className="text-muted-foreground">还没有评论，快来发表第一条评论吧！</p>
          </div>
        )}
      </CardContent>
    </Card>
  );
}
