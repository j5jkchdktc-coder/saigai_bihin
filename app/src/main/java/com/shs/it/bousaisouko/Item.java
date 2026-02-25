package com.shs.it.bousaisouko;

public class Item {
    public String name;
    public int count;
    public String category;
    public boolean isChecked;

    // 空のコンストラクタ（Firestoreがデータを変換するのに必要）
    public Item() {}

    public Item(String name, int count) {
        this.name = name;
        this.count = count;
        this.category = "未分類";
        this.isChecked = false;
    }

    public Item(String name, int count, String category) {
        this.name = name;
        this.count = count;
        this.category = category;
        this.isChecked = false;
    }
}