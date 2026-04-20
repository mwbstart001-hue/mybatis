package com.example.common;

import java.util.List;

/**
 * 分页结果类
 * 封装分页查询的结果信息
 * 
 * @param <T> 数据类型
 */
public class PageResult<T> {
    
    private List<T> list;        // 数据列表
    private long total;           // 总记录数
    private int pageNum;          // 当前页码
    private int pageSize;         // 每页大小
    private int totalPages;       // 总页数
    
    public PageResult() {
    }
    
    public PageResult(List<T> list, long total, int pageNum, int pageSize) {
        this.list = list;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.totalPages = calculateTotalPages(total, pageSize);
    }
    
    /**
     * 计算总页数
     * 
     * @param total 总记录数
     * @param pageSize 每页大小
     * @return 总页数
     */
    private int calculateTotalPages(long total, int pageSize) {
        if (pageSize <= 0) {
            return 0;
        }
        return (int) Math.ceil((double) total / pageSize);
    }
    
    public List<T> getList() {
        return list;
    }
    
    public void setList(List<T> list) {
        this.list = list;
    }
    
    public long getTotal() {
        return total;
    }
    
    public void setTotal(long total) {
        this.total = total;
        this.totalPages = calculateTotalPages(total, pageSize);
    }
    
    public int getPageNum() {
        return pageNum;
    }
    
    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }
    
    public int getPageSize() {
        return pageSize;
    }
    
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
        this.totalPages = calculateTotalPages(total, pageSize);
    }
    
    public int getTotalPages() {
        return totalPages;
    }
}
