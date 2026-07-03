package com.jiawa.train.business.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.*;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiawa.train.business.domain.*;
import com.jiawa.train.business.enums.SeatTypeEnum;
import com.jiawa.train.business.enums.TrainTypeEnum;
import com.jiawa.train.business.mapper.DailyTrainTicketMapper;
import com.jiawa.train.business.req.DailyTrainTicketQueryReq;
import com.jiawa.train.business.req.DailyTrainTicketSaveReq;
import com.jiawa.train.common.exception.BusinessException;
import com.jiawa.train.common.exception.BusinessExceptionEnum;
import com.jiawa.train.common.resp.PageResult;
import com.jiawa.train.common.util.SnowUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.jiawa.train.business.utils.RedisConstants.*;

@Service
@Slf4j
public class DailyTrainTicketService {
    //reource是使用名称注入的方式而autowired是使用类型注入的方式
    @Resource
    private DailyTrainTicketMapper dailyTrainTicketMapper;

    @Resource
    private TrainStationService trainStationService;

    @Resource
    private DailyTrainSeatService dailyTrainSeatService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RedissonClient redissonClient;

    private static final ExecutorService CACHE_REBUILD_EXECUTOR = Executors.newFixedThreadPool(3);

    //(1)新增或者更新用户信息，通过判断是否有id决定进行新增操作还是更新操作
    public void save(DailyTrainTicketSaveReq req) {
        //将传递的参数赋给DailyTrainTicket对象,在req中没有id,createTime,updateTime的数据，需要自己进行赋值
        //这里的id使用雪花算法，然后创建时间使用当前时间
        DateTime now = DateTime.now();
        DailyTrainTicket dailyTrainTicket = BeanUtil.copyProperties(req, DailyTrainTicket.class);
        //如果id为空，则进行新增操作
        if(ObjectUtil.isNull(dailyTrainTicket.getId())){
            dailyTrainTicket.setId(SnowUtil.getSnowflakeNextId());
            dailyTrainTicket.setCreateTime(now);
            dailyTrainTicket.setUpdateTime(now);
            dailyTrainTicketMapper.insert(dailyTrainTicket);
        }
        //否则进行更新操作
        else{
            dailyTrainTicket.setUpdateTime(now);
            dailyTrainTicketMapper.updateByPrimaryKeySelective( dailyTrainTicket);
        }
    }

    //(2)先查询缓存中的车票信息，如果缓存中没有数据则进行查询数据库
    public PageResult queryCacheDailyTrainTicketList(DailyTrainTicketQueryReq req) {
        //1、获取版本号
        String dateString = new SimpleDateFormat("yyyy-MM-dd").format(req.getDate());
        //1、根据传递的参数【日期，起始站，终点站】进行创建每日余票的key
        String dailyTrainTicketKey = CACHE_DAILY_TRAIN_TICKET_PREFIX  + dateString  + ":" + req.getStart() + "_" + req.getEnd()+ "_" + req.getPage() + "_" + req.getPageSize();
        String cacheDailyTrainTicketJson = stringRedisTemplate.opsForValue().get(dailyTrainTicketKey);
        //2、如果缓存没有命中，则访问数据库的数据进行返回
        if (StrUtil.isBlank(cacheDailyTrainTicketJson)) {
            return saveDailyTrainTicketToRedis(dailyTrainTicketKey, req);
        }
        //3、如果该key件缓存的数据是"_NULL_"，则证明是使用了空字符串缓存解决缓存穿透的问题，返回"您查询的车次信息不存在！“
        if (NULL_VALUE.equals(cacheDailyTrainTicketJson)) {
            throw new BusinessException(BusinessExceptionEnum.CACHE_DAILY_TRAIN_TICKET_NULL);
        }
        //4、如果该key值命中，则进行获取expireTime
        //4.1 先将获取到JsonString的类型转为RedisData的对象，
        RedisData redisData = JSONUtil.toBean(cacheDailyTrainTicketJson, RedisData.class);
        //4.2 获取对象中的expireTime和data的数据
        Object data = redisData.getData();
        LocalDateTime expireTime = redisData.getExpireTime();
        //4.3 当key的过期时间大于现在的时间，说明key键没有过期，可以进行类型转换，返回数据
        if (expireTime.isAfter(LocalDateTime.now())) {
            PageResult pageResult = JSON.parseObject(data.toString(), PageResult.class);
            return pageResult;
        }
        //4.4 当key的过期时间小于现在时间，则进行缓存重建
        String lockKey = LOCK_DAILY_TRAIN_TICKET_PREFIX + dateString + "_" + req.getStart() + "_" + req.getEnd();
        //4.5 当缓存重建时，需要进行分布式锁，这里使用redisson分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        boolean tryLock = false;
        try {
            //4.6 尝试获取锁
            tryLock = lock.tryLock(2, -1, TimeUnit.SECONDS);
            //4.7 如果获取到锁，则进行缓存重建
            if (tryLock) {
                //4.7.1 开启一个新的线程，进行查询数据库，进行数据的封装，然后将其存储在redis数据库中
                try {
                    CACHE_REBUILD_EXECUTOR.submit(() -> {
                        try {
                            saveDailyTrainTicketToRedis(dailyTrainTicketKey, req);
                        } catch (Exception e) {
                            log.error("缓存重建失败，key: {}", dailyTrainTicketKey, e);
                        }
                    });
                } catch (Exception e) {
                    log.warn("提交缓存重建任务失败", e);
                }
            }
            //4.8 无论是否获取到锁，都返回之前的旧数据
            PageResult pageResult = JSON.parseObject(data.toString(), PageResult.class);
            return pageResult;
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            log.warn("获取锁被中断", e);
            PageResult pageResult = JSON.parseObject(data.toString(), PageResult.class);
            return pageResult;
        } finally {
            //如果锁被当前的线程持有并且该键被锁住，最后进行释放锁
            if (lock.isHeldByCurrentThread() && tryLock) {
                lock.unlock();
            }
        }
    }
    //(3)查询数据库，将获取到的数据封装进行缓存到redis中
    public PageResult saveDailyTrainTicketToRedis(String dailyTrainTicketKey,DailyTrainTicketQueryReq req){
        //1、缓存未命中，则进行查询数据库
        PageResult pageResult = queryDataBase(req);
        //2、如果查询数据库返回的数据为空，则进行缓存穿透，将缓存穿透的数据进行缓存
        if(ObjectUtil.isNull(pageResult) || ObjectUtil.isNull(pageResult.getRecords()) || pageResult.getRecords().isEmpty()){
            stringRedisTemplate.opsForValue().set(dailyTrainTicketKey,NULL_VALUE,NULL_CACHE_EXPIRE_MINUTES,TimeUnit.MINUTES);
            throw new BusinessException(BusinessExceptionEnum.CACHE_DAILY_TRAIN_TICKET_NULL);
        }
        //3、如果查询数据库返回的数据不为空，则进行数据的封装，然后进行存储
        String redisDataStr = formatPageResultToJson(pageResult);
        //4、设置随机的过期时间避免发生雪崩
        long expireMinutes = REDIS_EXPIRE_MINUTES + new Random().nextInt(10);
        stringRedisTemplate.opsForValue().set(dailyTrainTicketKey,redisDataStr,expireMinutes, TimeUnit.MINUTES);
        return pageResult;
    }

    //(4)对获取到的数据进行封装，然后转为JSON字符串
    private String formatPageResultToJson(PageResult pageResult) {
        //1、创建一个JSONObject对象
        JSONObject resultJson = new JSONObject(true);
        //2、添加total
        resultJson.put("total",pageResult.getTotal());
        //3、处理records
        //3.1 创建一个JSONArray对象
        JSONArray resultArray = new JSONArray();
        //3.2 获取PageResult中的records
        List<DailyTrainTicket> records = pageResult.getRecords();
        //3.3 当数据存在的时候进行转化
        if(records != null){
            //3.4进行遍历其中的每一个对象，进行赋值
            for (DailyTrainTicket ticket : records){
                //创建一个JSONObject对象
                JSONObject ticketJson = new JSONObject(true);
                //进行赋值操作
                ticketJson.put("id", ticket.getId().toString());
                ticketJson.put("trainCode", ticket.getTrainCode());
                ticketJson.put("start", ticket.getStart());
                ticketJson.put("end", ticket.getEnd());
                //进行判断日期是否存在，如果存在则进行指定存储的字符串的格式并且进行存储
                if(ticket.getDate() != null){
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    ticketJson.put("date", dateFormat.format(ticket.getDate()));
                }
                //开始时间的处理
                if(ticket.getStartTime() != null){
                    SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
                    ticketJson.put("startTime", timeFormat.format(ticket.getStartTime()));
                }
                //结束时间的处理
                if(ticket.getEndTime() != null){
                    SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
                    ticketJson.put("endTime", timeFormat.format(ticket.getEndTime()));
                }
                //其他字段处理
                ticketJson.put("startIndex", ticket.getStartIndex());
                ticketJson.put("endIndex", ticket.getEndIndex());
                ticketJson.put("ydz", ticket.getYdz());
                ticketJson.put("ydzPrice", ticket.getYdzPrice());
                ticketJson.put("edz", ticket.getEdz());
                ticketJson.put("edzPrice", ticket.getEdzPrice());
                ticketJson.put("rw", ticket.getRw());
                ticketJson.put("rwPrice", ticket.getRwPrice());
                ticketJson.put("yw", ticket.getYw());
                ticketJson.put("ywPrice", ticket.getYwPrice());
                //创建时间处理
                if(ticket.getCreateTime() != null){
                    SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    ticketJson.put("createTime", timeFormat.format(ticket.getCreateTime()));
                }
                //更新时间处理
                if(ticket.getUpdateTime() != null){
                    SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    ticketJson.put("updateTime", timeFormat.format(ticket.getUpdateTime()));
                }
                resultArray.add(ticketJson);
            }
            resultJson.put("records",resultArray);
        }
        RedisData redisData = new RedisData();
        redisData.setData(resultJson);
        redisData.setExpireTime(LocalDateTime.now().plusMinutes(LOGIC_EXPIRE_MINUTES));
        return JSONUtil.toJsonStr(redisData);
    }

    //使用注解方法进行将车票信息存入redis数据库中
    //    @Cacheable(value = "DailyTrainTicket", key = "#req.start + '-' + #req.end + '-' + #req.date + '-' + #req.page + '-' + #req.pageSize")
    //    public PageResult queryDailyTrainTicketList(DailyTrainTicketQueryReq  req) {
    //        return queryDataBase(req);
    //    }
    //(5)进行查询数据库中的信息
    public PageResult queryDataBase(DailyTrainTicketQueryReq  req) {
        //创建dailyTrainTicketExample对象
        DailyTrainTicketExample dailyTrainTicketExample = new DailyTrainTicketExample();
        dailyTrainTicketExample.setOrderByClause("date desc,train_code asc,start_index asc");
        DailyTrainTicketExample.Criteria criteria = dailyTrainTicketExample.createCriteria();
        if(ObjectUtil.isNotNull(req.getDate())){
            criteria.andDateEqualTo(req.getDate());
        }
        if(ObjectUtil.isNotNull(req.getStart())){
            criteria.andStartEqualTo(req.getStart());
        }
        if(ObjectUtil.isNotNull(req.getEnd())){
            criteria.andEndEqualTo(req.getEnd());
        }
        // 先设置分页的参数
        PageHelper.startPage(req.getPage(),req.getPageSize());
        //进行查询数据库
        List<DailyTrainTicket> dailyTrainTicketList = dailyTrainTicketMapper.selectByExample(dailyTrainTicketExample);
        //返回查询结果,转为分页的形式,
        PageInfo<DailyTrainTicket> pageInfo = new PageInfo<>(dailyTrainTicketList);
        //获取数据进行封装
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList());
        //返回查询结果
        return pageResult;
    }

    public void delete(Long id) {
        dailyTrainTicketMapper.deleteByPrimaryKey(id);
    }

    //(6)根据每日车次，日期，车次信息生成每日余票信息
    @Transactional
    public void genDailyTicket(DailyTrain dailyTrain, Date date, String trainCode) {
        DateTime now = DateTime.now();
        //1.首先删除该日期下的该车次的座位信息
        DailyTrainTicketExample dailyTrainTicketExample = new DailyTrainTicketExample();
        DailyTrainTicketExample.Criteria criteria = dailyTrainTicketExample.createCriteria();
        criteria.andDateEqualTo(date);
        criteria.andTrainCodeEqualTo(trainCode);
        dailyTrainTicketMapper.deleteByExample(dailyTrainTicketExample);
        //2.查询该车次的车站的信息
        List<TrainStation> trainStationList = trainStationService.selectByTrainCode(trainCode);
        if(CollUtil.isEmpty(trainStationList)){
            return;
        }
        //3.遍历车站的信息，然后生成每日的余票信息
        //出发站
        for (int i = 0; i < trainStationList.size() - 1; i++) {
            TrainStation trainStationStart = trainStationList.get(i);
            BigDecimal sumKm = BigDecimal.ZERO;
            //终点站
            for(int j = i + 1; j < trainStationList.size(); j++){
                TrainStation trainStationEnd = trainStationList.get(j);
                //计算到不同站点的里程数
                sumKm = sumKm.add(trainStationEnd.getKm());
                DailyTrainTicket dailyTrainTicket = new DailyTrainTicket();
                dailyTrainTicket.setId(SnowUtil.getSnowflakeNextId());
                dailyTrainTicket.setDate(date);
                dailyTrainTicket.setTrainCode(trainCode);
                dailyTrainTicket.setStart(trainStationStart.getName());
                dailyTrainTicket.setStartPinyin(trainStationStart.getNamePinyin());
                dailyTrainTicket.setStartTime(trainStationStart.getOutTime());
                //使用byte类型存储索引
                dailyTrainTicket.setStartIndex(ByteUtil.intToByte(trainStationStart.getIndex()));
                dailyTrainTicket.setEnd(trainStationEnd.getName());
                dailyTrainTicket.setEndPinyin(trainStationEnd.getNamePinyin());
                dailyTrainTicket.setEndTime(trainStationEnd.getInTime());
                dailyTrainTicket.setEndIndex(ByteUtil.intToByte(trainStationEnd.getIndex()));
                int ydz = dailyTrainSeatService.countSeat(date, trainCode, SeatTypeEnum.YDZ.getCode());
                int edz = dailyTrainSeatService.countSeat(date, trainCode, SeatTypeEnum.EDZ.getCode());
                int rw = dailyTrainSeatService.countSeat(date, trainCode, SeatTypeEnum.RW.getCode());
                int yw = dailyTrainSeatService.countSeat(date, trainCode, SeatTypeEnum.YW.getCode());
                // 票价 = 里程之和 * 座位单价 * 车次类型系数
                String trainType = dailyTrain.getType();
                // 计算票价系数：TrainTypeEnum.priceRate
                BigDecimal priceRate = EnumUtil.getFieldBy(TrainTypeEnum::getPriceRate, TrainTypeEnum::getCode, trainType);
                BigDecimal ydzPrice = sumKm.multiply(SeatTypeEnum.YDZ.getPrice()).multiply(priceRate).setScale(2, RoundingMode.HALF_UP);
                BigDecimal edzPrice = sumKm.multiply(SeatTypeEnum.EDZ.getPrice()).multiply(priceRate).setScale(2, RoundingMode.HALF_UP);
                BigDecimal rwPrice = sumKm.multiply(SeatTypeEnum.RW.getPrice()).multiply(priceRate).setScale(2, RoundingMode.HALF_UP);
                BigDecimal ywPrice = sumKm.multiply(SeatTypeEnum.YW.getPrice()).multiply(priceRate).setScale(2, RoundingMode.HALF_UP);
                dailyTrainTicket.setYdz(ydz);
                dailyTrainTicket.setYdzPrice(ydzPrice);
                dailyTrainTicket.setEdz(edz);
                dailyTrainTicket.setEdzPrice(edzPrice);
                dailyTrainTicket.setRw(rw);
                dailyTrainTicket.setRwPrice(rwPrice);
                dailyTrainTicket.setYw(yw);
                dailyTrainTicket.setYwPrice(ywPrice);
                dailyTrainTicket.setCreateTime(now);
                dailyTrainTicket.setUpdateTime(now);
                dailyTrainTicketMapper.insert(dailyTrainTicket);

            }
        }
    }

    //(7)使用每日车票唯一键(id)的方式获取余票的相关信息
    public DailyTrainTicket getDailyTrainTicket(Date date, String trainCode, String start, String end) {
        DailyTrainTicketExample dailyTrainTicketExample = new DailyTrainTicketExample();
        DailyTrainTicketExample.Criteria criteria = dailyTrainTicketExample.createCriteria();
        criteria.andDateEqualTo(date);
        criteria.andTrainCodeEqualTo(trainCode);
        criteria.andStartEqualTo(start);
        criteria.andEndEqualTo(end);
        //使用该种方法获取的是一个列表
        List dailyTrainTicketList = dailyTrainTicketMapper.selectByExample(dailyTrainTicketExample);
        if(CollUtil.isEmpty(dailyTrainTicketList)){
            return null;
        }
        else{
            return (DailyTrainTicket) dailyTrainTicketList.get(0);
        }
    }

    //根据车次的id进行获取出发时间和到达时间
    public DailyTrainTicket queryById(Long id){
        return dailyTrainTicketMapper.selectByPrimaryKey(id);
    }
}