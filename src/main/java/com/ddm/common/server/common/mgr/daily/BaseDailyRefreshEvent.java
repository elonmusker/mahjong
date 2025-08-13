/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.common.server.common.mgr.daily;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.mgr.daily.IDailyRefreshRef.DailyRefreshEventType;
import com.ddm.common.server.common.utils.CommTime;


/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public abstract class BaseDailyRefreshEvent {

    final int ONEDAY = 60 * 60 * 24;
    final int ONEWEEK = 7 * ONEDAY;

    protected IDailyRefresh<?> dailyRefresh;
    public IDailyRefreshRef ref;

    public BaseDailyRefreshEvent(IDailyRefreshRef ref, IDailyRefresh<?> dailyRefresh) {
        this.ref = ref;
        this.dailyRefresh = dailyRefresh;
    }

    public int getStartReferSec(int curSec) {
        int firstTime = 0;
        int firstSec = ref.getFirstSec();
        switch (ref.getStartRefer()) {
        case NowWeek:
            firstTime = CommTime.getFirstDayOfWeekZeroClockS() + firstSec;
            break;
        case NowDay: // 如果当天没触发，就把上次触发记为前一天
            firstTime = CommTime.getTodayZeroClockS() + firstSec;
            break;
        case NowHour:
            firstTime = CommTime.getTodayZeroClockS() + CommTime.getTodayHour() * 3600 + firstSec;
            break;
        case NowSec:
            // 直接取当前时间, 不考虑firstSec
            firstTime = curSec + firstSec;
            break;
        case StartServerDay:
            firstTime = Config.getServerStartTime() + firstSec;
            break;

        default:
            break;
        }
        return firstTime;
    }

    /**
     * 根据起始类型，返回初始LastRefreshTime
     */
    public int getInitLastSec() {
        int ret = -1;

        int curSec = CommTime.nowSecond();
        int interval = ref.getInterval();
        int firstTime = getStartReferSec(curSec);

        if (firstTime > curSec) {
            // 第一次还没触发, 取前一次的触发时间
            ret = firstTime - interval;
        } else {
            // 已经过了第一次触发时间，也可能过了不只一次间隔，取经过若干间隔后，本应上一次触发的时间
            int passTimes = (curSec - firstTime) / interval;
            ret = firstTime + passTimes * interval;
        }

        return ret;
    }

    public void fixTime() {

        int lastRefresh = getLastRefreshTime(); // 上一轮触发的时间

        /// 初始化
        if (0 == lastRefresh) {
            setLastRefreshTime(getInitLastSec());
            return;
        }

        /// 修正触发时间，但是间隔不能变
        boolean needFix = false;
        int interval = ref.getInterval();
        int newLastRefreshTime = 0; // 根据上次触发时间，在同一个间隔内，获得修正后的上次触发时间。

        int thisRefreshTime = getStartReferSec(CommTime.nowSecond()); // 当前轮，应该触发的时间

        if (interval == ONEDAY) {
            newLastRefreshTime = CommTime.getZeroClockS(lastRefresh) + ref.getFirstSec();
            needFix = (thisRefreshTime - lastRefresh) % interval != 0;
        } else if (interval == ONEWEEK) {
            newLastRefreshTime = (int) (CommTime.getFirstDayOfWeekZeroClockMS((long) lastRefresh * 1000) / 1000) + ref.getFirstSec();
            needFix = (thisRefreshTime - lastRefresh) % interval != 0;
        }

        if (needFix == false)
            return;

        setLastRefreshTime(newLastRefreshTime);
        String oldTime = CommTime.getTimeStringS(lastRefresh);
        String newTime = CommTime.getTimeStringS(newLastRefreshTime);
        CommLogD.info("fixTime index:{}, oldLast:{}, newLast{}", ref.getIndex(), oldTime, newTime);
        return;
    }

    public void process(int curSec) {
        int lastRefreshTime = getLastRefreshTime();
        int trigTimes = (curSec - lastRefreshTime) / ref.getInterval();

        // 触发
        if (trigTimes > 0) {
            // 更新时间
            setLastRefreshTime(lastRefreshTime + trigTimes * ref.getInterval());
            onTriger(trigTimes);
        }
    }

    /**
     * 触发 trigTimes 次, 并记录下次刷新时间 改为public, 方便测试
     * 
     * @param trigTimes
     */
    public void onTriger(int trigTimes) {
        DailyRefreshEventType event = ref.getEventTypes();

        long u1 = CommTime.nowMS();
        try {
            doEvent(trigTimes);
        } catch (Exception e) {
            CommLogD.error("{}:onTriger id:{} event:{} time:{} times:{}", this.getClass().getSimpleName(), ref.getIndex(),
                    event == null ? "null" : event.toString(), CommTime.getNowTimeString(), trigTimes, e);
        }

        long u2 = CommTime.nowMS();
        if (u2 - u1 > 50) {
            CommLogD.warn("daily refresh {} event:{} use {} ms", this.getClass().getSimpleName(), event, u2 - u1);
        }
    }

    public int getClosestRefreshTime() {
        int closestRefreshTime = this.getNextRefreshTime() - CommTime.nowSecond();
        closestRefreshTime = closestRefreshTime < 0 ? closestRefreshTime % ref.getInterval() : closestRefreshTime;
        return closestRefreshTime;
    }

    /**
     * 记录上次刷新时间,单位秒
     * 
     * @param nextRefreshTime
     *            单位秒
     */
    public void setLastRefreshTime(int nextRefreshTime) {
        dailyRefresh.setLastRefreshTime(ref.getIndex(), nextRefreshTime);
    }

    public int getLastRefreshTime() {
        return dailyRefresh.getLastRefreshTime(ref.getIndex());
    }

    public int getNextRefreshTime() {
        return dailyRefresh.getLastRefreshTime(ref.getIndex()) + ref.getInterval();
    }

    /**
     * 执行被触发的事件
     *
     * @param event
     * @param value
     * @param times
     */
    public abstract void doEvent(int times);
}
