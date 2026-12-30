package com.lin.bountyanalytics.enums;

/**
 * 用户画像类型
 */
public enum UserProfileType {
    
    /**
     * 土豪 - 只发单不接单
     * 条件：发布任务数 > 10，接单数 = 0
     */
    TYCOON("土豪", "只发单不接单，出手阔绰"),
    
    /**
     * 肝帝 - 只接单不发单
     * 条件：接单数 > 20，发布数 = 0
     */
    LIVER_KING("肝帝", "只接单不发单，勤劳致富"),
    
    /**
     * 均衡型 - 发布和接单数量相近
     */
    BALANCED("均衡型", "发单接单两不误"),
    
    /**
     * 新手 - 总互动次数少
     * 条件：发布 + 接单 < 5
     */
    BEGINNER("新手", "刚刚入门"),
    
    /**
     * 活跃用户 - 发单接单都很多
     */
    ACTIVE("活跃用户", "平台核心用户");
    
    private final String displayName;
    private final String description;
    
    UserProfileType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据统计数据判断用户画像类型
     */
    public static UserProfileType fromStats(int publishCount, int grabCount) {
        int total = publishCount + grabCount;
        
        if (total < 5) {
            return BEGINNER;
        }
        
        if (grabCount == 0 && publishCount >= 10) {
            return TYCOON;
        }
        
        if (publishCount == 0 && grabCount >= 20) {
            return LIVER_KING;
        }
        
        if (publishCount >= 10 && grabCount >= 10) {
            return ACTIVE;
        }
        
        return BALANCED;
    }
}
