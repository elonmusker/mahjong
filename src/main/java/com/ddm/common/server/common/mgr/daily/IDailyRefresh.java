/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.common.server.common.mgr.daily;

import com.ddm.common.server.common.mgr.daily.IDailyRefreshRef.DailyRefreshEventType;
import com.ddm.common.server.common.utils.CommTime;

import java.util.*;

/**
 * 初始化未上一次执行时间，但是不对初始化进行触发。各模块内部初始化时第一次触发
 * /**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public abstract class IDailyRefresh<Refresh extends BaseDailyRefreshEvent> {

    // 记录所有的事件信息
    protected List<Refresh> refreshList = new ArrayList<>();
    protected Map<DailyRefreshEventType, Refresh> refreshMap = new HashMap<>();

    public abstract void setLastRefreshTime(int index, int nextRefreshTime);

    public abstract int getLastRefreshTime(int index);

    public abstract void gm_reset();

    public abstract void reload();

    public synchronized void process(int curSec) {
        // 先检测一遍
        List<Refresh> toDeals = new ArrayList<>();
        for (Refresh event : refreshList) {
            boolean needDeal = curSec >= event.getNextRefreshTime();
            if (needDeal)
                toDeals.add(event);
        }

        if (toDeals.size() == 0)
            return;

        // 根据时间进行排序
        Collections.sort(toDeals, (Refresh o1, Refresh o2) -> {
            Refresh event1 = (Refresh) o1;
            Refresh event2 = (Refresh) o2;
            int diff = event1.getNextRefreshTime() - event2.getNextRefreshTime();
            if (diff != 0)
                return diff;
            return event1.ref.getIndex() - event2.ref.getIndex();
        });

        // 执行
        for (Refresh event : toDeals) {
            event.process(curSec);
        }
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName() + " Refresh:").append(System.lineSeparator());
        sb.append(String.format("%-10s%-30s%-10s%-10s%s", "Index", "lastTime", "interval", "nextTime", "Comment")).append(System.lineSeparator());
        for (BaseDailyRefreshEvent refresh : refreshList) {
            String lastTime = CommTime.getTimeStringS(refresh.getLastRefreshTime());
            String nextTime = CommTime.getTimeString(refresh.getLastRefreshTime() + refresh.ref.getInterval());

            sb.append(String.format("%-10s%-30s%-10s%-10s%s", refresh.ref.getIndex(), lastTime, refresh.ref.getInterval(), nextTime, refresh.ref.getComment()))
                    .append(System.lineSeparator());
        }
        return sb.toString();
    }

    public Refresh getEvent(DailyRefreshEventType event) {
        return refreshMap.get(event);
    }

    public int getNextFireTime(DailyRefreshEventType event) {
        BaseDailyRefreshEvent refresh = getEvent(event);
        if (refresh != null) {
            return refresh.getClosestRefreshTime();
        } else {
            return -1;
        }
    }
}
