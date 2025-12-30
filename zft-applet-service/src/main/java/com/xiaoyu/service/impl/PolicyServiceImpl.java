package com.xiaoyu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.xiaoyu.domain.Policy;
import com.xiaoyu.mapper.PolicyMapper;
import com.xiaoyu.service.PolicyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PolicyServiceImpl extends ServiceImpl<PolicyMapper, Policy> implements PolicyService {

}
