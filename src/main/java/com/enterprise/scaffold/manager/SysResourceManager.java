package com.enterprise.scaffold.manager;

import com.enterprise.scaffold.common.enums.ResourceStatus;
import com.enterprise.scaffold.common.enums.ResourceType;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.model.dto.res.MenuVo;
import com.enterprise.scaffold.model.entity.SysResource;
import com.enterprise.scaffold.mapper.SysResourceMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.enterprise.scaffold.utils.JacksonUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 权限表 服务类
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysResourceManager extends ServiceImpl<SysResourceMapper, SysResource> {

    /**
     * 查询指定编码的资源
     *
     * @param resourceCodes
     * @return
     */
    public List<SysResource> listByResourceCodes(List<String> resourceCodes) {
        return listAllResource().stream()
                .filter(sysResource -> ResourceStatus.VALID.match(sysResource.getStatus())
                        && resourceCodes.contains(sysResource.getResourceCode()))
                .toList();
    }

    /**
     * 查询全部资源
     *
     * @return
     */
    public List<SysResource> listAllResource() {
        return list();
    }

    /**
     * 新增菜单资源
     *
     * @param sysResource
     * @return
     */
    public boolean addResource(SysResource sysResource) {
        sysResource.setId(null);
        return save(sysResource);
    }


    /**
     * 根据 id 更新
     *
     * @param sysResource
     * @return
     */
    public boolean updateResource(SysResource sysResource) {
        if (sysResource.getId() == null) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        sysResource.setResourceCode(null);
        return updateById(sysResource);
    }

    /**
     * 根据 id 逻辑删除
     *
     * @param id
     * @return
     */
    public boolean logicDeleteResource(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        return removeById(id);
    }
}