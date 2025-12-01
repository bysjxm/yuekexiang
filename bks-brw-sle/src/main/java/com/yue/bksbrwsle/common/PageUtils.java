package com.yue.bksbrwsle.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 分页工具类，提供分页对象创建、分页结果封装等功能
 */

public class PageUtils {
    
    /**
     * 创建分页对象
     */
    public static <T> Page<T> createPage(Integer pageNum, Integer pageSize) {
        // 处理页码和每页条数的默认值和合法性
        pageNum = pageNum == null || pageNum <= 0 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize <= 0 || pageSize > 100 ? 10 : pageSize;
        return new Page<>(pageNum, pageSize);
    }
    
    /**
     * 将分页结果包装成统一响应格式
     */
    public static <T> Result wrapPageResult(IPage<T> page) {
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setTotal(page.getTotal());
        pageResult.setPages(page.getPages());
        pageResult.setCurrent(page.getCurrent());
        pageResult.setSize(page.getSize());
        pageResult.setRecords(page.getRecords());
        return Result.success(pageResult);
    }
    
    // 内部类：分页结果封装
    public static class PageResult<T> {
        private long total; // 总记录数
        private long pages; // 总页数
        private long current; // 当前页码
        private long size; // 每页条数
        private java.util.List<T> records; // 数据列表

        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
        public long getPages() { return pages; }
        public void setPages(long pages) { this.pages = pages; }
        public long getCurrent() { return current; }
        public void setCurrent(long current) { this.current = current; }
        public long getSize() { return size; }
        public void setSize(long size) { this.size = size; }
        public java.util.List<T> getRecords() { return records; }
        public void setRecords(java.util.List<T> records) { this.records = records; }
    }
}
