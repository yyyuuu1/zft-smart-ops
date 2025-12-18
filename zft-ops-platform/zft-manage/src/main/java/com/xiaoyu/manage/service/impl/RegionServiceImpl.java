package com.xiaoyu.manage.service.impl;

import com.xiaoyu.common.exception.user.DeleteNotNodeException;
import com.xiaoyu.common.utils.DateUtils;
import com.xiaoyu.manage.domain.Node;
import com.xiaoyu.manage.domain.Region;
import com.xiaoyu.manage.domain.vo.RegionVo;
import com.xiaoyu.manage.mapper.NodeMapper;
import com.xiaoyu.manage.mapper.RegionMapper;
import com.xiaoyu.manage.service.IRegionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 区域管理Service业务层处理
 *
 * @author xiaoyu
 * @date 2025-08-06
 */
@Service
public class RegionServiceImpl implements IRegionService {

    @Autowired
    private RegionMapper regionMapper;

    @Autowired
    private NodeMapper nodeMapper;

    /**
     * 查询区域管理
     *
     * @param id 区域管理主键
     * @return 区域管理
     */
    @Override
    public Region selectRegionById(Long id) {
        return regionMapper.selectRegionById(id);
    }

    /**
     * 查询区域管理列表
     *
     * @param region 区域管理
     * @return 区域管理
     */
    @Override
    public List<Region> selectRegionList(Region region) {
        return regionMapper.selectRegionList(region);
    }

    /**
     * 新增区域管理
     *
     * @param region 区域管理
     * @return 结果
     */
    @Override
    public int insertRegion(Region region) {
        region.setCreateTime(DateUtils.getNowDate());
        return regionMapper.insertRegion(region);
    }

    /**
     * 修改区域管理
     *
     * @param region 区域管理
     * @return 结果
     */
    @Override
    public int updateRegion(Region region) {
        region.setUpdateTime(DateUtils.getNowDate());
        return regionMapper.updateRegion(region);
    }

    /**
     * 批量删除区域管理
     *
     * @param ids 需要删除的区域管理主键
     * @return 结果
     */
    @Override
    public int deleteRegionByIds(Long[] ids) {
        List<Long> idList = Arrays.asList(ids);
        List<Node> nodeList = nodeMapper.selectByRegionIds(idList);
        if (!nodeList.isEmpty()) {
            throw new DeleteNotNodeException("该区域下有点位,请先删除点位");
        }
        return regionMapper.deleteRegionByIds(ids);
    }

    /**
     * 删除区域管理信息
     *
     * @param id 区域管理主键
     * @return 结果
     */
    @Override
    public int deleteRegionById(Long id) {
        // 删除前需要判断,该区域下是否有点位
        List<Node> nodeList = nodeMapper.selectByRegionIds(Collections.singletonList(id));
        if (!nodeList.isEmpty()) {
            throw new DeleteNotNodeException("该区域下有点位,请先删除点位");
        }
        return regionMapper.deleteRegionById(id);
    }

    /**
     * 查询区域列表
     *
     * @param region 区域管理
     * @return 结果
     */
    @Override
    public List<RegionVo> selectRegionVoList(Region region) {
        return regionMapper.selectReginVoList(region);
    }

    /**
     * 获取所有区域名称
     *
     * @return 区域名称集合
     */
    @Override
    public List<Region> getAllRegionName() {
        return regionMapper.getAllRegionName();
    }
}
