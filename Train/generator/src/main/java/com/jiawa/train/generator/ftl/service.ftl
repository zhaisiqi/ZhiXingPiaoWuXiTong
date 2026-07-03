package com.jiawa.train.${module}.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiawa.train.common.resp.PageResult;
import com.jiawa.train.common.util.MemberContext;
import com.jiawa.train.common.util.SnowUtil;
import com.jiawa.train.${module}.domain.${Domain};
import com.jiawa.train.${module}.domain.${Domain}Example;
import com.jiawa.train.${module}.mapper.${Domain}Mapper;
import com.jiawa.train.${module}.req.${Domain}QueryReq;
import com.jiawa.train.${module}.req.${Domain}SaveReq;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ${Domain}Service {
    //reource是使用名称注入的方式而autowired是使用类型注入的方式
    @Resource
    private ${Domain}Mapper ${domain}Mapper;

    //新增或者更新用户信息，通过判断是否有id决定进行新增操作还是更新操作
    public void save(${Domain}SaveReq req) {
        //将传递的参数赋给${Domain}对象,在req中没有id,createTime,updateTime的数据，需要自己进行赋值
        //这里的id使用雪花算法，然后创建时间使用当前时间
        DateTime now = DateTime.now();
        ${Domain} ${domain} = BeanUtil.copyProperties(req, ${Domain}.class);
        //如果id为空，则进行新增操作
        if(ObjectUtil.isNull(${domain}.getId())){
            ${domain}.setId(SnowUtil.getSnowflakeNextId());
            ${domain}.setCreateTime(now);
            ${domain}.setUpdateTime(now);
            ${domain}Mapper.insert(${domain});
        }
        //否则进行更新操作
        else{
            ${domain}.setUpdateTime(now);
            ${domain}Mapper.updateByPrimaryKeySelective( ${domain});
        }
    }

    //如果用户id存在则进行根据id进行查询乘客的信息，如果是用户id不存在则进行查询所有,全部都按分页进行处理
    public PageResult query${Domain}List(${Domain}QueryReq  req) {
        //创建${domain}Example对象
        ${Domain}Example ${domain}Example = new ${Domain}Example();
        ${domain}Example.setOrderByClause("id desc");
        //设置查询条件
        ${Domain}Example.Criteria criteria = ${domain}Example.createCriteria();

        // 先设置分页的参数
        PageHelper.startPage(req.getPage(),req.getPageSize());
        //进行查询数据库
        List<${Domain}> ${domain}List = ${domain}Mapper.selectByExample(${domain}Example);
        //返回查询结果,转为分页的形式,
        PageInfo<${Domain}> pageInfo = new PageInfo<>(${domain}List);
        //获取数据进行封装
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList());
        //返回查询结果
        return pageResult;
    }

    public void delete(Long id) {
        ${domain}Mapper.deleteByPrimaryKey(id);
    }
}