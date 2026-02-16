package com.bos.t24.model;

import lombok.Data;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
public class Schedule {

    private DayOfWeek day;
    private LocalTime startTime;
    private LocalTime endTime;

    public void setStartTime(String startTime) {
        this.startTime = parse(startTime);
    }

    public void setEndTime(String endTime) {
        this.endTime = parse(endTime);
    }

    private LocalTime parse(String value) {
        if ("24:00".equals(value)) {
            return LocalTime.MAX;
        }
        return LocalTime.parse(value);
    }
}
