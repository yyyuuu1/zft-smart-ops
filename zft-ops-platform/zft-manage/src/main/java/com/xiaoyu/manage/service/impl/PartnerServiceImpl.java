package com.xiaoyu.manage.service.impl;

import com.xiaoyu.common.exception.user.DeleteNotNodeException;
import com.xiaoyu.common.utils.DateUtils;
import com.xiaoyu.common.utils.SecurityUtils;
import com.xiaoyu.manage.domain.Node;
import com.xiaoyu.manage.domain.Partner;
import com.xiaoyu.manage.domain.vo.PartnerVo;
import com.xiaoyu.manage.mapper.NodeMapper;
import com.xiaoyu.manage.mapper.PartnerMapper;
import com.xiaoyu.manage.service.IPartnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 合作商管理Service业务层处理
 *
 * @author xiaoyu
 * @date 2025-08-06
 */
@Service
public class PartnerServiceImpl implements IPartnerService {

    @Autowired
    private PartnerMapper partnerMapper;

    @Autowired
    private NodeMapper nodeMapper;

    /**
     * 查询合作商管理
     *
     * @param id 合作商管理主键
     * @return 合作商管理
     */
    @Override
    public Partner selectPartnerById(Long id) {
        return partnerMapper.selectPartnerById(id);
    }

    /**
     * 查询合作商管理列表
     *
     * @param partner 合作商管理
     * @return 合作商管理
     */
    @Override
    public List<Partner> selectPartnerList(Partner partner) {
        return partnerMapper.selectPartnerList(partner);
    }

    /**
     * 新增合作商管理
     *
     * @param partner 合作商管理
     * @return 结果
     */
    @Override
    public int insertPartner(Partner partner) {
        // 对密码进行加密存储
        partner.setPassword(SecurityUtils.encryptPassword(partner.getPassword()));
        partner.setCreateTime(DateUtils.getNowDate());
        return partnerMapper.insertPartner(partner);
    }

    /**
     * 修改合作商管理
     *
     * @param partner 合作商管理
     * @return 结果
     */
    @Override
    public int updatePartner(Partner partner) {
        partner.setUpdateTime(DateUtils.getNowDate());
        return partnerMapper.updatePartner(partner);
    }

    /**
     * 批量删除合作商管理
     *
     * @param ids 需要删除的合作商管理主键
     * @return 结果
     */
    @Override
    public int deletePartnerByIds(Long[] ids) {
        // 1.判断该合作商下是否有点位 如果有不允许删除
        List<Node> nodeList = nodeMapper.selectByPartnerIds(Arrays.asList(ids));
        if (!nodeList.isEmpty()) {
            throw new DeleteNotNodeException("该区域下有点位,请先删除点位");
        }
        return partnerMapper.deletePartnerByIds(ids);
    }

    /**
     * 删除合作商管理信息
     *
     * @param id 合作商管理主键
     * @return 结果
     */
    @Override
    public int deletePartnerById(Long id) {
        // 1.判断该合作商下是否有点位 如果有不允许删除
        List<Node> nodeList = nodeMapper.selectByPartnerIds(Collections.singletonList(id));
        if (!nodeList.isEmpty()) {
            throw new DeleteNotNodeException("该区域下有点位,请先删除点位");
        }
        return partnerMapper.deletePartnerById(id);
    }

    /**
     * 查询合作商管理列表
     *
     * @param partner 合作商管理
     * @return 结果
     */
    @Override
    public List<PartnerVo> selectPartnerVoList(Partner partner) {
        return partnerMapper.selectPartnerVoList(partner);
    }

    /**
     * 查询合作商列表
     *
     * @return 结果
     */
    @Override
    public List<Partner> getPartnerList() {
        return partnerMapper.getPartnerList();
    }
}
