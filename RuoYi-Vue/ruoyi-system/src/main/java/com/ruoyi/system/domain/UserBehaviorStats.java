package com.ruoyi.system.domain;

public class UserBehaviorStats {
    private String statsDate;
    private Integer loginCount; // 登录次数
    private Integer activeUserCount; // 活跃用户数（去重）
    private Integer newLoginCount; // 新增登录用户数（可选）

    public String getStatsDate() {
        return statsDate;
    }

    public void setStatsDate(String statsDate) {
        this.statsDate = statsDate;
    }

    public Integer getLoginCount() {
        return loginCount;
    }

    public void setLoginCount(Integer loginCount) {
        this.loginCount = loginCount;
    }

    public Integer getActiveUserCount() {
        return activeUserCount;
    }

    public void setActiveUserCount(Integer activeUserCount) {
        this.activeUserCount = activeUserCount;
    }

    public Integer getNewLoginCount() {
        return newLoginCount;
    }

    public void setNewLoginCount(Integer newLoginCount) {
        this.newLoginCount = newLoginCount;
    }
}
