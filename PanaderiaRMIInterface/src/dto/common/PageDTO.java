package dto.common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Resultado paginado compartido por RMI y API REST. */
public class PageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private List items = new ArrayList();
    private int page;
    private int size;
    private int total;
    private int totalPages;

    public PageDTO() {
    }

    public PageDTO(List items, int page, int size, int total) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.total = total;
        this.totalPages = size <= 0 ? 0 : (int) Math.ceil((double) total / (double) size);
    }

    public List getItems() {
        return items;
    }

    public void setItems(List items) {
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

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }
}
