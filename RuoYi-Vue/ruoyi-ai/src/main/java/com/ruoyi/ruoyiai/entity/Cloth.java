package com.ruoyi.ruoyiai.entity;

public class Cloth {
    private String top_garment_url;
    private String bottom_garment_url;
    private String person_image_url;

    // 无参构造函数，Spring JSON 反序列化需要
    public Cloth() {
    }

    public Cloth(String top_garment_url, String bottom_garment_url, String person_image_url) {
        this.top_garment_url = top_garment_url;
        this.bottom_garment_url = bottom_garment_url;
        this.person_image_url = person_image_url;
    }

    public String getTop_garment_url() {
        return top_garment_url;
    }

    public void setTop_garment_url(String top_garment_url) {
        this.top_garment_url = top_garment_url;
    }

    public String getPerson_image_url() {
        return person_image_url;
    }

    public void setPerson_image_url(String person_image_url) {
        this.person_image_url = person_image_url;
    }

    public String getBottom_garment_url() {
        return bottom_garment_url;
    }

    public void setBottom_garment_url(String bottom_garment_url) {
        this.bottom_garment_url = bottom_garment_url;
    }
}
