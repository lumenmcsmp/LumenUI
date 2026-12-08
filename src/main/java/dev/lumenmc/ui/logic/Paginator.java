package dev.lumenmc.ui.logic;

/** Page state for a list of {@code total} rows shown {@code perPage} at a time. Pure logic. */
public final class Paginator {
    private int total;
    private int perPage = 1;
    private int page;

    public static int pageCount(int total, int perPage) {
        if (perPage <= 0) return 1;
        return Math.max(1, (total + perPage - 1) / perPage);
    }

    public int total() {
        return total;
    }

    public int perPage() {
        return perPage;
    }

    public int page() {
        return page;
    }

    public int pages() {
        return pageCount(total, perPage);
    }

    public void setTotal(int total) {
        this.total = Math.max(0, total);
        clamp();
    }

    public void setPerPage(int perPage) {
        this.perPage = Math.max(1, perPage);
        clamp();
    }

    public void setPage(int page) {
        this.page = page;
        clamp();
    }

    public boolean next() {
        int before = page;
        setPage(page + 1);
        return page != before;
    }

    public boolean prev() {
        int before = page;
        setPage(page - 1);
        return page != before;
    }

    /** First row index on the current page. */
    public int from() {
        return page * perPage;
    }

    /** One past the last row index on the current page. */
    public int to() {
        return Math.min(total, from() + perPage);
    }

    public int pageOf(int index) {
        return Math.max(0, Math.min(pages() - 1, index / perPage));
    }

    /** Jumps to the page that contains the row. */
    public void reveal(int index) {
        setPage(pageOf(index));
    }

    private void clamp() {
        page = Math.max(0, Math.min(pages() - 1, page));
    }
}
