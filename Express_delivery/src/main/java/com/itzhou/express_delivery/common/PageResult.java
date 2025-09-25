package com.itzhou.express_delivery.common;

import lombok.Data;
import java.util.List;

/**
 * 分页响应结果类
 * @param <T> 数据类型
 */
@Data
public class PageResult<T> {
    /**
     * 数据列表
     */
    private List<T> list;
    
    /**
     * 分页信息
     */
    private Pagination pagination;
    
    public PageResult() {}
    
    public PageResult(List<T> list, long total, int page, int size) {
        this.list = list;
        this.pagination = new Pagination(page, size, total);
    }
    
    /**
     * 分页信息类
     */
    @Data
    public static class Pagination {
        /**
         * 当前页码
         */
        private int page;
        
        /**
         * 每页大小
         */
        private int size;
        
        /**
         * 总记录数
         */
        private long total;
        
        /**
         * 总页数
         */
        private int pages;
        
        /**
         * 是否有上一页
         */
        private boolean hasPrevious;
        
        /**
         * 是否有下一页
         */
        private boolean hasNext;
        
        public Pagination() {}
        
        public Pagination(int page, int size, long total) {
            this.page = page;
            this.size = size;
            this.total = total;
            this.pages = (int) Math.ceil((double) total / size);
            this.hasPrevious = page > 1;
            this.hasNext = page < this.pages;
        }
    }
    
    /**
     * 创建分页结果
     */
    public static <T> PageResult<T> of(List<T> list, long total, int page, int size) {
        return new PageResult<>(list, total, page, size);
    }
    
    /**
     * 创建空分页结果
     */
    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(List.of(), 0, page, size);
    }
}