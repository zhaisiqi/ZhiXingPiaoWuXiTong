package com.jiawa.train.business.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
        import java.util.Date;
        import com.fasterxml.jackson.annotation.JsonFormat;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TrainSeatQueryResp {

    /**
    * id
    */
    @JsonSerialize(using= ToStringSerializer.class)
    private Long id;

    /**
    * 车次编号
    */
    private String trainCode;

    /**
    * 厢序
    */
    private Integer carriageIndex;

    /**
    * 排号|01, 02
    */
    private String row;

    /**
    * 列号|枚举[SeatColEnum]
    */
    private String col;

    /**
    * 座位类型|枚举[SeatTypeEnum]
    */
    private String seatType;

    /**
    * 同车厢座序
    */
    private Integer carriageSeatIndex;

    /**
    * 新增时间
    */
    private Date createTime;

    /**
    * 修改时间
    */
    private Date updateTime;

}
