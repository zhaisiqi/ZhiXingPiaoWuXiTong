package com.jiawa.train.business.req;

import com.jiawa.train.common.req.PageReq;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DailyTrainStationQueryReq extends PageReq {
    private String code;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date date;

}
