package com.enterprise.scaffold.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 资源表
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-28
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@TableName("sys_resource")
public class SysResource implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 资源编码
     */
    private String resourceCode;

    /**
     * 资源名称
     */
    private String resourceName;

    /**
     * 资源类型（1：菜单，2：按钮，3：API(接口)）
     */
    private Integer resourceType;

    /**
     * 图标
     */
    private String icon;

    /**
     * 组件地址
     */
    private String componentPath;

    /**
     * 路由名
     */
    private String routerName;

    /**
     * 路由地址
     */
    private String routerPath;

    /**
     * 按钮标识
     */
    private String buttonMark;

    /**
     * 接口地址
     */
    private String apiUri;

    /**
     * 父code
     */
    private String parentCode;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 状态（0：禁用，1：启用）
     */
    private Integer status;

    /**
     * 元信息(扩展配置)
     */
    private String metaInfo;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 逻辑删除标志（0：未删除，其他：已删除）
     */
    @TableLogic
    private Long deleted;
}
