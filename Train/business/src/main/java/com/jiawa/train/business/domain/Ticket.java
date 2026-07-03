package com.jiawa.train.business.domain;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Ticket {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long passengerId;

    private String passengerName;

    private String seatTypeCode;

    private String passengerType;
}
