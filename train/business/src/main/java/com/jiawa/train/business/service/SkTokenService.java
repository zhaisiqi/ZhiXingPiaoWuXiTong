package com.jiawa.train.business.service;

import com.jiawa.train.business.enums.SeatTypeEnum;
import com.jiawa.train.business.enums.SkTokenEnum;
import com.jiawa.train.business.req.ConfirmOrderTicketReq;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

import static com.jiawa.train.business.utils.RedisConstants.CACHE_SK_TOKEN_PREFIX;

@Service
@Slf4j
public class SkTokenService {

    @Resource
    private DailyTrainSeatService dailyTrainSeatService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    //静态常量：Lua脚本对象
    private static final DefaultRedisScript<Long> SK_TOKEN_SCRIPT;

    //静态代码块：类加载时进行初始化
    static {
        SK_TOKEN_SCRIPT = new DefaultRedisScript<>();
        SK_TOKEN_SCRIPT.setLocation(new ClassPathResource("sk_token.lua"));
        SK_TOKEN_SCRIPT.setResultType(Long.class);
    }

    //(1)将获取到的日期，车次，一等座和二等座的车票数据存储在redis数据库中
    public void genDailySkToken(Date date, String trainCode) {
        //1、将存储的日期进行指定的格式化
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String dateStr = sdf.format(date);
        //2、根据日期和车次进行查询一等座座位个数和二等座座位个数，然后进行令牌信息进行保存
        int ydzCount = dailyTrainSeatService.countSeat(date, trainCode, SeatTypeEnum.YDZ.getCode());
        int edzCount = dailyTrainSeatService.countSeat(date, trainCode, SeatTypeEnum.EDZ.getCode());
        //3、将数据进行存储在redis数据库中
        String SkTokenKeyYDZ = CACHE_SK_TOKEN_PREFIX + dateStr + ":" + trainCode + "_" + "YDZ";
        stringRedisTemplate.opsForValue().set(SkTokenKeyYDZ, String.valueOf(ydzCount));
        String SkTokenKeyEDZ = CACHE_SK_TOKEN_PREFIX + dateStr + ":" + trainCode + "_" + "EDZ";
        stringRedisTemplate.opsForValue().set(SkTokenKeyEDZ, String.valueOf(edzCount));
    }


    //(2)进行令牌校验
    public SkTokenEnum validSkToken(Date date, String trainCode, List<ConfirmOrderTicketReq> tickets) {
        //1、按照座位类型进行统计然后进行批量扣减操作
        //1.1、按照座位的类型进行统计不同座位类型购买的车票数
        Map<String, Integer> seatCountMap = new HashMap<>();
        //1.2、进行遍历获取到的车票
        for (ConfirmOrderTicketReq ticket : tickets) {
            String seatTypeCode = ticket.getSeatTypeCode();
            //1.3、如果获取到的座位类型不存在，则进行初始化，如果存在则获取到数据，然后都进行+1,存入到map中
            seatCountMap.put(seatTypeCode, seatCountMap.getOrDefault(seatTypeCode, 0) + 1);
        }
        //1.4格式化日期
        String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(date);
        // 2. 固定组装keys & args
        List<SeatTypeEnum> usedSeatTypes = new ArrayList<>();
        List<String> keys = new ArrayList<>();
        List<String> args = new ArrayList<>();
        for(SeatTypeEnum seatType : SeatTypeEnum.values()){
            Integer count = seatCountMap.get(seatType.getCode());
            if(count != null && count > 0){
                usedSeatTypes.add(seatType);
                String key = CACHE_SK_TOKEN_PREFIX + dateStr + ":" + trainCode + "_" + seatType.name();
                keys.add(key);
                args.add(String.valueOf(count));
            }
        }
        //3、进行调用lua脚本进行令牌的扣减操作（先校验全部在进行统一扣减）
        Long result = stringRedisTemplate.execute(SK_TOKEN_SCRIPT, keys, args.toArray());
        //4、根据返回值精准失败
        if(result == 0){
            return SkTokenEnum.SUCCESS;
        }
        if(result == -1){
            return SkTokenEnum.ERROR_NOT_FOUND;
        }
        if(result <= -101){
            int index = (int) (Math.abs(result + 100) - 1);
            SeatTypeEnum seatType = usedSeatTypes.get(index);
            if(seatType == SeatTypeEnum.YDZ){
                return SkTokenEnum.ERROR_YDZ_NOT_ENOUGH;
            }
            if(seatType == SeatTypeEnum.EDZ){
                return SkTokenEnum.ERROR_EDZ_NOT_ENOUGH;
            }
        }
        return SkTokenEnum.ERROR_UNKNOWN;
    }
}