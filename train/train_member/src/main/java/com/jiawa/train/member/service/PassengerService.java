package com.jiawa.train.member.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiawa.train.common.resp.PageResult;
import com.jiawa.train.common.util.MemberContext;
import com.jiawa.train.common.util.SnowUtil;
import com.jiawa.train.member.domain.Passenger;
import com.jiawa.train.member.domain.PassengerExample;
import com.jiawa.train.member.mapper.PassengerMapper;
import com.jiawa.train.member.req.PassengerQueryReq;
import com.jiawa.train.member.req.PassengerSaveReq;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class PassengerService {
    //reource是使用名称注入的方式而autowired是使用类型注入的方式
    @Resource
    private PassengerMapper passengerMapper;

    //新增或者更新用户信息，通过判断是否有id决定进行新增操作还是更新操作
    public void save(PassengerSaveReq req) {
        //将传递的参数赋给Passenger对象,在req中没有id,createTime,updateTime的数据，需要自己进行赋值
        //这里的id使用雪花算法，然后创建时间使用当前时间
        DateTime now = DateTime.now();
        Passenger passenger = BeanUtil.copyProperties(req, Passenger.class);
        //如果id为空，则进行新增操作
        if(ObjectUtil.isNull(passenger.getId())){
            passenger.setId(SnowUtil.getSnowflakeNextId());
            passenger.setMemberId(MemberContext.getMember());
            passenger.setCreateTime(now);
            passenger.setUpdateTime(now);
            passengerMapper.insert(passenger);
        }
        //否则进行更新操作
        else{
            passenger.setUpdateTime(now);
            passengerMapper.updateByPrimaryKeySelective( passenger);
        }
    }

    //如果用户id存在则进行根据id进行查询乘客的信息，如果是用户id不存在则进行查询所有,全部都按分页进行处理
    public PageResult queryPassengerList(PassengerQueryReq  req) {
        //创建passengerExample对象
        PassengerExample passengerExample = new PassengerExample();
        passengerExample.setOrderByClause("id desc");
        //设置查询条件
        PassengerExample.Criteria criteria = passengerExample.createCriteria();
        //如果用户id不为空，则设置查询条件为用户id
        if(ObjectUtil.isNotNull(req.getMemberId())){
            criteria.andMemberIdEqualTo(req.getMemberId());
        }
        // 先设置分页的参数
        PageHelper.startPage(req.getPage(),req.getPageSize());
        //进行查询数据库
        List<Passenger> passengerList = passengerMapper.selectByExample(passengerExample);
        //返回查询结果,转为分页的形式,
        PageInfo<Passenger> pageInfo = new PageInfo<>(passengerList);
        //获取数据进行封装
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList());
        //返回查询结果
        return pageResult;
    }

    public void delete(Long id) {
        passengerMapper.deleteByPrimaryKey(id);
    }

    //获取同一个用户下的所有乘客
    public PageResult queryPassengers() {
        PassengerExample passengerExample = new PassengerExample();
        passengerExample.setOrderByClause("name asc");
        PassengerExample.Criteria criteria = passengerExample.createCriteria();
        criteria.andMemberIdEqualTo(MemberContext.getMember());
        List<Passenger> passengerList = passengerMapper.selectByExample(passengerExample);
        PageResult pageResult = new PageResult(passengerList.size(), passengerList);
        return pageResult;
    }
}