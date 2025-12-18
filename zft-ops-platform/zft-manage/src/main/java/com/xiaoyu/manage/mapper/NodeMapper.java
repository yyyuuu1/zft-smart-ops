package com.xiaoyu.manage.mapper;

import com.xiaoyu.manage.domain.Node;
import com.xiaoyu.manage.domain.vo.NodeVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 点位管理Mapper接口
 *
 * @author xiaoyu
 * @date 2025-08-06
 */
@Mapper
public interface NodeMapper {

    /**
     * 查询点位管理
     *
     * @param id 点位管理主键
     * @return 点位管理
     */
    Node selectNodeById(Long id);

    /**
     * 查询点位管理列表
     *
     * @param node 点位管理
     * @return 点位管理集合
     */
    List<Node> selectNodeList(Node node);

    /**
     * 新增点位管理
     *
     * @param node 点位管理
     * @return 结果
     */
    int insertNode(Node node);

    /**
     * 修改点位管理
     *
     * @param node 点位管理
     * @return 结果
     */
    int updateNode(Node node);

    /**
     * 删除点位管理
     *
     * @param id 点位管理主键
     * @return 结果
     */
    int deleteNodeById(Long id);

    /**
     * 批量删除点位管理
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteNodeByIds(Long[] ids);

    /**
     * 查询点位列表
     *
     * @param node 点位管理
     * @return 结果
     */
    List<NodeVo> selectNodeVoList(Node node);

    /**
     * 根据区域id查询点位信息
     *
     * @param ids 区域id集合
     * @return 结果
     */
    List<Node> selectByRegionIds(@Param("ids") List<Long> ids);

    /**
     * 根据合作商id查询点位信息
     *
     * @param ids 合作商id集合
     * @return 结果
     */
    List<Node> selectByPartnerIds(@Param("ids") List<Long> ids);
}
