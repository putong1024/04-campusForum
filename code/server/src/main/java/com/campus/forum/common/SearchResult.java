package com.campus.forum.common;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 搜索结果DTO
 */
@Data
public class SearchResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 结果类型：post, lost_found, flea_market, errand, group_activity, study_service
     */
    private String type;

    /**
     * 类型中文名称
     */
    private String typeName;

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 标题/名称
     */
    private String title;

    /**
     * 内容摘要
     */
    private String summary;

    /**
     * 完整内容（用于高亮）
     */
    private String content;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 额外信息（JSON格式，用于存储不同类型特有的信息）
     */
    private String extraInfo;

    /**
     * 图片列表（JSON格式）
     */
    private String images;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 相关统计信息（浏览量、点赞数等）
     */
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
}
