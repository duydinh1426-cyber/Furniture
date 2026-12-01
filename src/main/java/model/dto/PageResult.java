package model.dto;

import java.util.ArrayList;
import java.util.List;

public class PageResult<T> {
    private List<T> items = new ArrayList<>();
    private int page;
    private int size;
    private long totalItems;

    public List<T> getItems() {
        return items;
    }

    public void setItems(List<T> items) {
        this.items = items;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(long totalItems) {
        this.totalItems = totalItems;
    }

    public int getTotalPages() {
        if (size <= 0) {
            throw new IllegalStateException("Page size must be greater than zero.");
        }
        if (totalItems < 0) {
            throw new IllegalStateException("Total items cannot be negative.");
        }
        long totalPages = totalItems == 0 ? 0 : 1 + (totalItems - 1) / size;
        return Math.toIntExact(totalPages);
    }
}
