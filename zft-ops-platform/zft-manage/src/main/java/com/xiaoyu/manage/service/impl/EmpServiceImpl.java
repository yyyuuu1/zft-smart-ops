package com.xiaoyu.manage.service.impl;

import com.xiaoyu.common.constant.ZftContants;
import com.xiaoyu.common.exception.ServiceException;
import com.xiaoyu.common.utils.DateUtils;
import com.xiaoyu.manage.domain.Emp;
import com.xiaoyu.manage.domain.vo.EmpVo;
import com.xiaoyu.manage.domain.vo.VendingMachineVo;
import com.xiaoyu.manage.mapper.EmpMapper;
import com.xiaoyu.manage.mapper.VendingMachineMapper;
import com.xiaoyu.manage.service.IEmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 人员列表Service业务层处理
 *
 * @author xiaoyu
 * @date 2025-08-08
 */
@Service
public class EmpServiceImpl implements IEmpService {

    @Autowired
    private EmpMapper empMapper;

    @Autowired
    private VendingMachineMapper vendingMachineMapper;

    /**
     * 查询人员列表
     *
     * @param id 人员列表主键
     * @return 人员列表
     */
    @Override
    public Emp selectEmpById(Long id) {
        return empMapper.selectEmpById(id);
    }

    /**
     * 查询人员列表列表
     *
     * @param emp 人员列表
     * @return 人员列表
     */
    @Override
    public List<Emp> selectEmpList(Emp emp) {
        return empMapper.selectEmpList(emp);
    }

    /**
     * 新增人员列表
     *
     * @param emp 人员列表
     * @return 结果
     */
    @Override
    public int insertEmp(Emp emp) {
        emp.setCreateTime(DateUtils.getNowDate());
        return empMapper.insertEmp(emp);
    }

    /**
     * 修改人员列表
     *
     * @param emp 人员列表
     * @return 结果
     */
    @Override
    public int updateEmp(Emp emp) {
        emp.setUpdateTime(DateUtils.getNowDate());
        return empMapper.updateEmp(emp);
    }

    /**
     * 批量删除人员列表
     *
     * @param ids 需要删除的人员列表主键
     * @return 结果
     */
    @Override
    public int deleteEmpByIds(Long[] ids) {
        return empMapper.deleteEmpByIds(ids);
    }

    /**
     * 删除人员列表信息
     *
     * @param id 人员列表主键
     * @return 结果
     */
    @Override
    public int deleteEmpById(Long id) {
        return empMapper.deleteEmpById(id);
    }

    /**
     * 查询人员列表列表
     *
     * @param emp 人员列表
     * @return 人员列表集合
     */
    @Override
    public List<EmpVo> selectEmpVoList(Emp emp) {
        return empMapper.selectEmpVoList(emp);
    }

    /**
     * 根据售货机编号查询运营人员列表
     *
     * @param innerCode 售货机编号
     * @return 人员列表集合
     */
    @Override
    public List<EmpVo> businessList(String innerCode) {
        // 1.根据售货机编号查询设备信息
        VendingMachineVo vendingMachineVo = vendingMachineMapper.selectVendingMachineByInnerCode(innerCode);
        if (vendingMachineVo == null) {
            throw new ServiceException("售货机不存在");
        }
        // 2.根据区域id 角色编号 员工状态查询人员列表
        return empMapper.selectBusinessList(vendingMachineVo.getRegionId(), ZftContants.ROLE_CODE_BUSINESS, ZftContants.EMP_STATUS_NORMAL);
    }

    /**
     * 根据售货机编号查询维修人员列表
     *
     * @param innerCode 售货机编号
     * @return 人员列表集合
     */
    @Override
    public List<EmpVo> operationList(String innerCode) {
        // 1.根据售货机编号查询设备信息
        VendingMachineVo vendingMachineVo = vendingMachineMapper.selectVendingMachineByInnerCode(innerCode);
        if (vendingMachineVo == null) {
            throw new ServiceException("售货机不存在");
        }
        // 2.根据区域id 角色编号 员工状态查询人员列表
        // 这里复用上面的接口代码 传递的角色编号不同 一个是1001(运营人员) 一个是1002(维修人员)
        return empMapper.selectBusinessList(vendingMachineVo.getRegionId(), ZftContants.ROLE_CODE_OPERATOR, ZftContants.EMP_STATUS_NORMAL);
    }

    /**
     * 查询当前区域下的人员列表
     *
     * @param regionId 区域id
     * @return 区域下的人员列表集合
     */
    @Override
    public List<Emp> selectEmpByRegionId(Long regionId) {
        return empMapper.selectEmpByRegionId(regionId);
    }
}
