package com.ruoyi.mall.domain;

import java.util.List;

public class ProductVO extends Product {
    private List<ProductSku> skus;
    private List<ProductImage> images;

    // Getters and Setters
    public List<ProductSku> getSkus() {
        return skus;
    }

    public void setSkus(List<ProductSku> skus) {
        this.skus = skus;
    }

    public List<ProductImage> getImages() {
        return images;
    }

    public void setImages(List<ProductImage> images) {
        this.images = images;
    }
}