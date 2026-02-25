package com.shs.it.bousaisouko;

public class Item {
    public String name;
    public int count;
    public String category;

    // 空のコンストラクタ（Firestoreがデータを変換するのに必要）
    public Item() {}

    public Item(String name, int count) {
        this(name, count, "共通");
    }

    public Item(String name, int count, String category) {
        this.name = name;
        this.count = count;
        this.category = (category != null) ? category : "共通";
    }
}