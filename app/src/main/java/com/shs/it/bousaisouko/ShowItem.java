package com.shs.it.bousaisouko;

public class ShowItem {
    public String itemname;
    public int itemcount;
    public String itemcategory;
    public ShowItem() {}

    public ShowItem(String name, int count) {
        this(name, count, "共通");
    }

    public ShowItem(String name, int count, String category) {
        this.itemname = name;
        this.itemcount = count;
        this.itemcategory = (category != null) ? category : "共通";
    }
}
