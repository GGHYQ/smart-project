package com.enterprise.scaffold.service;

import com.enterprise.scaffold.model.dto.form.MenuAddForm;
import com.enterprise.scaffold.model.dto.form.MenuEditForm;
import com.enterprise.scaffold.model.dto.res.MenuResourceVo;

import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 系统资源接口
 * @date 2025/10/19 21:09:23
 */
public interface ISysResourceService {

    List<MenuResourceVo> listMenuResourceAll();

    boolean addResource(MenuAddForm menuAddForm);

    boolean editResource(MenuEditForm menuEditForm);

    boolean delResource(Long id);
}
