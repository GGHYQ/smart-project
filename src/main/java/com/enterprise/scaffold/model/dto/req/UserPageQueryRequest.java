package com.enterprise.scaffold.model.dto.req;

import com.enterprise.scaffold.common.page.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * @author hu
 * @version 1.0
 * @description 分页查询用户
 * @date 2025/9/19 19:36:58
 */
@Getter
@Setter
public class UserPageQueryRequest extends PageRequest {

    @Schema(description = "账号")
    private String userNo;

    @Schema(description = "账号")
    private String userName;

    @Schema(description = "邮箱", example = "admin@example.com")
    private String email;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "性别（0：未知，1：男，2：女）", example = "1")
    private Integer gender;

    @Schema(description = "状态（0：禁用，1：启用）", example = "1")
    private Integer status;

}
