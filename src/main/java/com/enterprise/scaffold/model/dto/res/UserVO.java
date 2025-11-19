package com.enterprise.scaffold.model.dto.res;

import com.enterprise.scaffold.model.dto.UserRoleDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 用户响应信息
 * @date 2025/9/24 16:42:31
 */
@Data
public class UserVO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "账号")
    private String userNo;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "性别（0：未知，1：男，2：女）")
    private Integer gender;

    @Schema(description = "状态（0：禁用，1：启用）")
    private Integer status;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "最后登录IP")
    private String lastLoginIp;

    @Schema(description = "登录失败次数")
    private Integer loginFailCount;

    @Schema(description = "账户锁定时间")
    private LocalDateTime lockTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "已分配的角色")
    private List<RoleOptionVo>  roleList;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人id")
    private String createBy;

    @Schema(description = "更新人id")
    private String updateBy;

}
