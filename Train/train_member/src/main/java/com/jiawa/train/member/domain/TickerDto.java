package com.jiawa.train.member.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TickerDto {
    private Long id;

    private Long memberId;

    private Long passengerId;

    private String passengerName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date trainDate;

    private String trainCode;

    private String startStation;

    @JsonFormat(pattern = "HH:mm:ss")
    private Date startTime;

    private String endStation;

    @JsonFormat(pattern = "HH:mm:ss")
    private Date endTime;

    private String seatType;

    private Date createTime;

    private String seatInfo;

    private String passengerType;

}
