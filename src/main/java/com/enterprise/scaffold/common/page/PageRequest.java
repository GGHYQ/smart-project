package com.enterprise.scaffold.common.page;

import com.baomidou.mybatisplus.core.toolkit.sql.SqlInjectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;


import java.util.List;

/**
 * 分页请求参数
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页请求参数")
public class PageRequest {

    @Schema(description = "页码，从1开始", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    private Integer current = 1;

    @Schema(description = "每页大小", example = "10")
    @Min(value = 1, message = "每页大小必须大于0")
    @Max(value = 200, message = "每页大小不能超过200")
    private Integer size = 10;

    @Schema(description = "排序字段列表", example = "[{}]")
    private List<OrderItem> sortItems;

    @Schema(description = "是否查询总条数", example = "true")
    private boolean searchCount = true;

    @Data
    public static class OrderItem{

        @Schema(description = "排序字段", example = "createTime")
        private String column;

        @Schema(description = "是否正序", example = "true")
        private boolean asc = true;


    }

    /**
     * 转为 Page
     */
    public <T> Page<T> covertToPage() {
        Page<T> page = new Page<>(this.current, this.size, 0, this.searchCount);
        if(CollectionUtils.isEmpty(this.sortItems)){
            return page;
        }
        for (OrderItem item : this.sortItems) {
            if(StringUtils.isBlank(item.getColumn())){
                continue;
            }
            // 检测是否有 SQL 注入风险
            if(SqlInjectionUtils.check(item.getColumn())){
                throw new BusinessException(ResultCode.SQL_INJECTION_RISK);
            }
            if(item.isAsc()){
                page.addOrder(com.baomidou.mybatisplus.core.metadata.OrderItem.asc(item.getColumn()));
            }else{
                page.addOrder(com.baomidou.mybatisplus.core.metadata.OrderItem.desc(item.getColumn()));
            }
        }
        return page;
    }
}