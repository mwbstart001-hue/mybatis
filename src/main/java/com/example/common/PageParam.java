package com.example.common;

/**
 * 分页参数类
 * 支持页码（从1开始）、每页大小设置
 * 提供偏移量计算和参数校验
 */
public class PageParam {
    
    private static final int DEFAULT_PAGE_NUM = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 1000;
    
    private int pageNum;
    private int pageSize;
    
    public PageParam() {
        this.pageNum = DEFAULT_PAGE_NUM;
        this.pageSize = DEFAULT_PAGE_SIZE;
    }
    
    public PageParam(int pageNum, int pageSize) {
        this.pageNum = pageNum > 0 ? pageNum : DEFAULT_PAGE_NUM;
        this.pageSize = pageSize > 0 ? Math.min(pageSize, MAX_PAGE_SIZE) : DEFAULT_PAGE_SIZE;
    }
    
    /**
     * 计算数据库查询的偏移量
     * pageNum从1开始，所以偏移量 = (pageNum - 1) * pageSize
     * 
     * @return 偏移量
     */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
    
    /**
     * 计算数据库查询的限制数
     * 
     * @return 每页大小
     */
    public int getLimit() {
        return pageSize;
    }
    
    public int getPageNum() {
        return pageNum;
    }
    
    public void setPageNum(int pageNum) {
        this.pageNum = pageNum > 0 ? pageNum : DEFAULT_PAGE_NUM;
    }
    
    public int getPageSize() {
        return pageSize;
    }
    
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize > 0 ? Math.min(pageSize, MAX_PAGE_SIZE) : DEFAULT_PAGE_SIZE;
    }
}
