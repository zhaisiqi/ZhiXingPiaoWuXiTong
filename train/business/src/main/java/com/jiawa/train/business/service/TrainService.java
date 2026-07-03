package com.jiawa.train.business.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiawa.train.business.domain.Train;
import com.jiawa.train.business.domain.TrainExample;
import com.jiawa.train.business.mapper.TrainMapper;
import com.jiawa.train.business.req.TrainQueryReq;
import com.jiawa.train.business.req.TrainSaveReq;
import com.jiawa.train.common.exception.BusinessException;
import com.jiawa.train.common.exception.BusinessExceptionEnum;
import com.jiawa.train.common.resp.PageResult;
import com.jiawa.train.common.util.SnowUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrainService {
    //reource是使用名称注入的方式而autowired是使用类型注入的方式
    @Resource
    private TrainMapper trainMapper;

    //新增或者更新用户信息，通过判断是否有id决定进行新增操作还是更新操作
    public void save(TrainSaveReq req) {
        //将传递的参数赋给Train对象,在req中没有id,createTime,updateTime的数据，需要自己进行赋值
        //这里的id使用雪花算法，然后创建时间使用当前时间
        DateTime now = DateTime.now();
        Train train = BeanUtil.copyProperties(req, Train.class);
        //如果id为空，则进行新增操作
        if(ObjectUtil.isNull(train.getId())){
            TrainExample trainExample = new TrainExample();
            trainExample.createCriteria().andCodeEqualTo(train.getCode());
            if(trainMapper.countByExample(trainExample) > 0){
                throw new BusinessException(BusinessExceptionEnum.BUSINESS_TRAIN_CODE_UNIQUE_ERROR);
            }
            train.setId(SnowUtil.getSnowflakeNextId());
            train.setCreateTime(now);
            train.setUpdateTime(now);
            trainMapper.insert(train);
        }
        //否则进行更新操作
        else{
            train.setUpdateTime(now);
            trainMapper.updateByPrimaryKeySelective( train);
        }
    }

    //如果用户id存在则进行根据id进行查询乘客的信息，如果是用户id不存在则进行查询所有,全部都按分页进行处理
    public PageResult queryTrainList(TrainQueryReq  req) {
        //创建trainExample对象
        TrainExample trainExample = new TrainExample();
        trainExample.setOrderByClause("start_pinyin asc, start_time asc");
        //设置查询条件
        TrainExample.Criteria criteria = trainExample.createCriteria();

        // 先设置分页的参数
        PageHelper.startPage(req.getPage(),req.getPageSize());
        //进行查询数据库
        List<Train> trainList = trainMapper.selectByExample(trainExample);
        //返回查询结果,转为分页的形式,
        PageInfo<Train> pageInfo = new PageInfo<>(trainList);
        //获取数据进行封装
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList());
        //返回查询结果
        return pageResult;
    }

    public void delete(Long id) {
        trainMapper.deleteByPrimaryKey(id);
    }


    //查询所有的火车车次的信息
    public List queryAll() {
        //创建trainExample对象，按照升序进行查找
        TrainExample trainExample = new TrainExample();
        trainExample.setOrderByClause("code asc");
        List<Train> trainList = trainMapper.selectByExample(trainExample);
        return trainList;
    }
}