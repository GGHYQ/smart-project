package com.enterprise.scaffold.model.convert;

import com.enterprise.scaffold.model.dto.form.MenuAddForm;
import com.enterprise.scaffold.model.dto.form.MenuEditForm;
import com.enterprise.scaffold.model.dto.req.MenuMeta;
import com.enterprise.scaffold.model.dto.res.MenuResourceVo;
import com.enterprise.scaffold.model.entity.SysResource;
import com.enterprise.scaffold.utils.JacksonUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 资源实体转换
 * @date 2025/9/28 17:16:22
 */
@Mapper
public interface SysResourceConvert {

    SysResourceConvert INSTANCE = Mappers.getMapper(SysResourceConvert.class);

    @Mapping(target = "metaInfo" , expression = "java(convertMeta2Json(menuForm.getMeta()))")
    SysResource addForm2Entity(MenuAddForm menuForm);

    @Mapping(target = "metaInfo" , expression = "java(convertMeta2Json(menuForm.getMeta()))")
    SysResource editForm2Entity(MenuEditForm menuForm);

    @Mapping(target = "meta" ,
            expression = "java(convertToMeta(sysResource))")
    @Mapping(target = "routerName" , source = "resourceCode")
    MenuResourceVo entity2MenuResourceVo(SysResource sysResource);

    List<MenuResourceVo> entity2MenuResourceVoList(List<SysResource> sysResourceList);


    default String convertMeta2Json(MenuMeta meta) {
        return JacksonUtils.toJson(meta);
    }

    default MenuResourceVo.Meta convertToMeta(SysResource sysResource) {
        if(StringUtils.isEmpty(sysResource.getMetaInfo())) {
            return null;
        }
        return JacksonUtils.fromJson(sysResource.getMetaInfo(), MenuResourceVo.Meta.class);
    }

}
