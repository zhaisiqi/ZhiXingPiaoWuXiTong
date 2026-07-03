package com.jiawa.train.business.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SkToken {
    private LocalDate date;
    private String trainCode;
    private int ydzCount;
    private int edzCount;
}
