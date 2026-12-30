package com.lin.bountycircle.enums;

/**
 * 帖子分类枚举
 */
public enum PostCategory {
    
    /**
     * 失物招领 - 校园最高频需求
     */
    LOST_FOUND("失物招领", "丢失物品或捡到物品的信息发布"),
    
    /**
     * 避雷/红黑榜 - 情报共享
     */
    WARNING("避雷榜", "分享校园内的避雷信息，如外卖被偷高发区等"),
    
    /**
     * 经验分享 - 老猎人攻略
     */
    EXPERIENCE("经验分享", "分享接单技巧、攻略等经验");
    
    private final String displayName;
    private final String description;
    
    PostCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
}
