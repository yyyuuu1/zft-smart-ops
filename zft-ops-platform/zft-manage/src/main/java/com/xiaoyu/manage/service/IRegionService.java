package com.xiaoyu.manage.service;

import com.xiaoyu.manage.domain.Region;
import com.xiaoyu.manage.domain.vo.RegionVo;

import java.util.List;

/**
 * 区域管理Service接口
 *
 * @author xiaoyu
 * @date 2025-08-06
 */
public interface IRegionService {

    /**
     * 查询区域管理
     *
     * @param id 区域管理主键
     * @return 区域管理
     */
    Region selectRegionById(Long id);

    /**
     * 查询区域管理列表
     *
     * @param region 区域管理
     * @return 区域管理集合
     */
    List<Region> selectRegionList(Region region);

    /**
     * 新增区域管理
     *
     * @param region 区域管理
     * @return 结果
     */
    int insertRegion(Region region);

    /**
     * 修改区域管理
     *
     * @param region 区域管理
     * @return 结果
     */
    int updateRegion(Region region);

    /**
     * 批量删除区域管理
     *
     * @param ids 需要删除的区域管理主键集合
     * @return 结果
     */
    int deleteRegionByIds(Long[] ids);

    /**
     * 删除区域管理信息
     *
     * @param id 区域管理主键
     * @return 结果
     */
    int deleteRegionById(Long id);

    /**
     * 查询区域列表
     *
     * @param region 区域管理
     * @return 结果
     */
    List<RegionVo> selectRegionVoList(Region region);

    /**
     * 获取所有区域名称
     *
     * @return 区域名称集合
     */
    List<Region> getAllRegionName();
}
