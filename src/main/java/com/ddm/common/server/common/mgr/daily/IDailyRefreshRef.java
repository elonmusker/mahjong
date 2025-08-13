/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.common.server.common.mgr.daily;

import java.util.List;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public interface IDailyRefreshRef {

    public int getIndex(); // ID

    public String getComment(); // 备注

    public StartRefer getStartRefer(); // 起始参照

    public int getFirstSec(); // 起始第一次触发秒数

    public int getInterval(); // 循环间隔 0代表不循环

    public DailyRefreshEventType getEventTypes(); // 触发事件列表

    public List<Integer> getEventValue();// 触发的事件值

    public enum DailyRefreshEventType {
        None, // 0-
        Day_h0, // 1-每天0点执行
        Day_h4, // 2-每天4点执行
		Day_h7, // 每天7点执行
        Day_h8, // 3-每天8点执行
        Day_h9, // 4-每天9点执行
        Day_h12, // 5-每天12点执行
        Day_h13, // 6-每天12点执行
        Day_h16, // 7-每天12点执行
        Day_h18, // 8-每天18点执行
        Day_h19, // 9-每天18点执行
        Day_h20, // 10-每天20点执行
        Day_h21, // 11-每天21点执行
        Day_h22, // 12-每天22点执行
        Day_h14, // 13-每天14点执行
        Week_d1h4, // 14-每周一0点执行
        Week_d1h0, // 15-每周一3点执行
        Every_m5, // 20-每隔5分钟执行
        Every_m15, // 21-每隔15分钟执行
        Every_m30, // 22-每隔30分钟执行
        Every_h1, // 23-每隔1小时
        Every_h2, // 24-每隔2小时执行
        Every_h3, // 25-每隔3小时执行
        Every_h4, // 26-每隔4小时执行
        Every_h6, // 27-每隔6小时执行
        Every_h8, // 28-每隔8小时执行
        Every_h12, // 29-每隔12小时执行
        Every_ms5, //19-没5秒执行

    }

    public enum StartRefer {
        NowWeek, // 0-周第一天0点开始
        NowDay, // 1-当天0点开始
        NowHour, // 2-当前小时数开始
        NowSec, // 3-按秒
        StartServerDay, // 4-服务启动当天0点
    }
}
