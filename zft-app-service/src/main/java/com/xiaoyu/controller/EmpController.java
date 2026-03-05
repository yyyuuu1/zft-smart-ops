package com.xiaoyu.controller;

import com.xiaoyu.domain.dto.EmpDto;
import com.xiaoyu.domain.vo.EmpVo;
import com.xiaoyu.service.EmpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * 员工控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/app/emp")
public class EmpController {

    @Autowired
    private EmpService empService;

    /**
     * 查询员工列表
     *
     * @param empDto 查询参数
     * @return 员工列表
     */
    @PostMapping("/list")
    public List<EmpVo> getEmpList(@RequestBody EmpDto empDto) {
        return empService.getEmpVoList(empDto);
    }


//    /**
//     * 根据用户名查询员工信息
//     *
//     * @param userName 用户名
//     * @return 员工信息
//     */
//    @GetMapping("/get-by-user-name/{userName}")
//    public EmpVo getEmpByUserName(@PathVariable("userName") String userName) {
//        log.info("根据用户名查询员工信息，用户名：{}", userName);
//        return empService.getEmpVoByUserName(userName);
//    }


}
