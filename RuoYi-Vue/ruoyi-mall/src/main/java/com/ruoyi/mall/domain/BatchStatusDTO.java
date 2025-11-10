package com.ruoyi.mall.domain;

import java.util.List;

/**
 * 批量更新商品状态 DTO
 */
public class BatchStatusDTO {
    /**
     * 商品 ID 列表
     */
    private List<Long> ids;

    /**
     * 目标状态（例如：1-上架，0-下架）
     */
    private Integer status;

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
