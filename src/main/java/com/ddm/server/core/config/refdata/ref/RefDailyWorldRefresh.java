package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.mgr.daily.IDailyRefreshRef;

import java.util.ArrayList;
import java.util.List;

/**
 * 
 * 
 *
 */
public class RefDailyWorldRefresh extends RefBaseGame implements IDailyRefreshRef {
    @RefField(iskey = true)
    public int Index; // ID
    public String Comment; // 备注
    public StartRefer StartRefer; // 起始参照
    public int FirstSec; // 起始第一次触发秒数
    public int Interval; // 循环间隔 0代表不循环
    public DailyRefreshEventType EventTypes; // 触发事件列表
    public ArrayList<Integer> EventValues; // 事件值

    /**
     * 检查当前记录是否合法
     * 
     * @return 不合法返回true, 默认false
     */
    public boolean checkFieldValue() {
        return false;
    }

    @Override
    public int getIndex() {
        return Index;
    }

    @Override
    public String getComment() {
        return Comment;
    }

    @Override
    public StartRefer getStartRefer() {
        return StartRefer;
    }

    @Override
    public int getFirstSec() {
        return FirstSec;
    }

    @Override
    public int getInterval() {
        return Interval;
    }

    @Override
    public DailyRefreshEventType getEventTypes() {
        return EventTypes;
    }

    @Override
    public List<Integer> getEventValue() {
        return EventValues;
    }

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
