package com.shop.dao;

import java.util.List;

public class Page<T> {
    private final List<T> items;
    private final long total;
    private final int page;
    private final int pages;

    public Page(List<T> items, long total, int page, int pageSize) {
        this.items = items;
        this.total = total;
        this.page = page;
        this.pages = (int) Math.max(1, (total + pageSize - 1) / pageSize);
    }

    public List<T> getItems() { return items; }
    public long getTotal() { return total; }
    public int getPage() { return page; }
    public int getPages() { return pages; }
}
