package com.example.demo.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SearchUtil {
    
    /**
     * 默认高亮标签
     */
    private static final String DEFAULT_HIGHLIGHT_START = "<mark class=\"search-highlight\">";
    private static final String DEFAULT_HIGHLIGHT_END = "</mark>";
    
    /**
     * 高亮搜索关键词
     * 
     * @param text 原始文本
     * @param keyword 搜索关键词
     * @return 高亮后的文本
     */
    public static String highlightKeyword(String text, String keyword) {
        return highlightKeyword(text, keyword, DEFAULT_HIGHLIGHT_START, DEFAULT_HIGHLIGHT_END);
    }
    
    /**
     * 高亮搜索关键词
     * 
     * @param text 原始文本
     * @param keyword 搜索关键词
     * @param highlightStart 高亮开始标签
     * @param highlightEnd 高亮结束标签
     * @return 高亮后的文本
     */
    public static String highlightKeyword(String text, String keyword, String highlightStart, String highlightEnd) {
        if (text == null || keyword == null || text.isEmpty() || keyword.isEmpty()) {
            return text;
        }
        
        // 转义特殊字符，防止正则表达式错误
        String escapedKeyword = Pattern.quote(keyword);
        
        // 不区分大小写的替换
        Pattern pattern = Pattern.compile(escapedKeyword, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);
        
        return matcher.replaceAll(highlightStart + "$0" + highlightEnd);
    }
    
    /**
     * 提取包含关键词的内容片段
     * 
     * @param content 原始内容
     * @param keyword 搜索关键词
     * @param fragmentLength 片段长度
     * @return 内容片段
     */
    public static String extractContentFragment(String content, String keyword, int fragmentLength) {
        if (content == null || keyword == null || content.isEmpty() || keyword.isEmpty()) {
            return content;
        }
        
        // 找到关键词第一次出现的位置
        int keywordIndex = content.toLowerCase().indexOf(keyword.toLowerCase());
        
        if (keywordIndex == -1) {
            // 如果没有找到关键词，返回开头片段
            return content.length() > fragmentLength ? 
                content.substring(0, fragmentLength) + "..." : 
                content;
        }
        
        // 计算片段开始和结束位置
        int halfFragment = fragmentLength / 2;
        int startIndex = Math.max(0, keywordIndex - halfFragment);
        int endIndex = Math.min(content.length(), keywordIndex + keyword.length() + halfFragment);
        
        String fragment = content.substring(startIndex, endIndex);
        
        // 添加省略号
        if (startIndex > 0) {
            fragment = "..." + fragment;
        }
        if (endIndex < content.length()) {
            fragment = fragment + "...";
        }
        
        return fragment;
    }
    
    /**
     * 清理搜索关键词
     * 
     * @param keyword 原始关键词
     * @return 清理后的关键词
     */
    public static String cleanKeyword(String keyword) {
        if (keyword == null) {
            return null;
        }
        
        // 去除前后空格，转换为小写
        String cleaned = keyword.trim().toLowerCase();
        
        // 移除特殊字符（保留中文、英文、数字、空格）
        cleaned = cleaned.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9\\s]", " ");
        
        // 合并多个空格为一个
        cleaned = cleaned.replaceAll("\\s+", " ");
        
        return cleaned.trim();
    }
    
    /**
     * 分词（简单实现，将关键词按空格分割）
     * 
     * @param keyword 搜索关键词
     * @return 分词结果
     */
    public static List<String> tokenize(String keyword) {
        List<String> tokens = new ArrayList<>();
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return tokens;
        }
        
        String cleaned = cleanKeyword(keyword);
        String[] words = cleaned.split("\\s+");
        
        for (String word : words) {
            if (!word.isEmpty()) {
                tokens.add(word);
            }
        }
        
        return tokens;
    }
    
    /**
     * 计算文本相关性得分
     * 
     * @param text 文本内容
     * @param keyword 搜索关键词
     * @return 相关性得分（0-1之间）
     */
    public static double calculateRelevanceScore(String text, String keyword) {
        if (text == null || keyword == null || text.isEmpty() || keyword.isEmpty()) {
            return 0.0;
        }
        
        String lowerText = text.toLowerCase();
        String lowerKeyword = keyword.toLowerCase();
        
        // 完全匹配得分
        double exactMatchScore = 0.0;
        if (lowerText.contains(lowerKeyword)) {
            exactMatchScore = 1.0;
        }
        
        // 词频得分
        List<String> tokens = tokenize(keyword);
        int matchCount = 0;
        int totalTokens = tokens.size();
        
        for (String token : tokens) {
            if (lowerText.contains(token.toLowerCase())) {
                matchCount++;
            }
        }
        
        double termFrequencyScore = totalTokens > 0 ? (double) matchCount / totalTokens : 0.0;
        
        // 位置得分（关键词出现在文本前面得分更高）
        double positionScore = 0.0;
        int firstIndex = lowerText.indexOf(lowerKeyword);
        if (firstIndex != -1) {
            positionScore = 1.0 - ((double) firstIndex / lowerText.length());
        }
        
        // 综合得分
        return (exactMatchScore * 0.5 + termFrequencyScore * 0.3 + positionScore * 0.2);
    }
    
    /**
     * 生成搜索建议
     * 
     * @param keyword 部分关键词
     * @param suggestions 候选建议列表
     * @return 匹配的建议
     */
    public static List<String> generateSuggestions(String keyword, List<String> suggestions) {
        List<String> matches = new ArrayList<>();
        
        if (keyword == null || keyword.trim().isEmpty() || suggestions == null) {
            return matches;
        }
        
        String lowerKeyword = keyword.toLowerCase();
        
        for (String suggestion : suggestions) {
            if (suggestion != null && suggestion.toLowerCase().contains(lowerKeyword)) {
                matches.add(suggestion);
            }
        }
        
        return matches;
    }
    
    /**
     * 验证搜索关键词
     * 
     * @param keyword 搜索关键词
     * @return 是否有效
     */
    public static boolean isValidKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return false;
        }
        
        String cleaned = cleanKeyword(keyword);
        
        // 关键词长度限制
        if (cleaned.length() < 1 || cleaned.length() > 100) {
            return false;
        }
        
        // 不能全是空格或特殊字符
        return cleaned.trim().length() > 0;
    }
}

