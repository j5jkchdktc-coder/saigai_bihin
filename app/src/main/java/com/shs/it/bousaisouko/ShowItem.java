package com.shs.it.bousaisouko;

public class ShowItem {
    public String name;
    public int count;
    public String category;
    public boolean isChecked;

    public ShowItem() {}

    public ShowItem(String name, int count) {
        this.name = name;
        this.count = count;
        this.category = "未分類";
        this.isChecked = false;
    }

    public ShowItem(String name, int count, String category, boolean isChecked) {
        this.name = name;
        this.count = count;
        this.category = category;
        this.isChecked = isChecked;
    }
}
