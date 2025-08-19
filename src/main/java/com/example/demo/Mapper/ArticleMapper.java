package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Article;
import org.apache.ibatis.annotations.Mapper;

@Mapper // 标记为 Mapper 接口
public interface ArticleMapper extends BaseMapper<Article> {
    // BaseMapper 已提供足够的方法，暂时无需自定义
}