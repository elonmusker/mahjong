package com.ddm.server.core.network.proto;

import com.ddm.common.cenum.ActivityStatus;
import com.ddm.common.cenum.ActivityType;

public class ActivityInfo {
    public ActivityType type;
    public ActivityStatus status;
    public int beginTime;
    public int endTime;
    public int closeTime;

    public ActivityInfo() {
    }

    public ActivityType getType() {
        return type;
    }

    public void setType(ActivityType type) {
        this.type = type;
    }

    public ActivityStatus getStatus() {
        return status;
    }

    public void setStatus(ActivityStatus status) {
        this.status = status;
    }

    public int getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(int beginTime) {
        this.beginTime = beginTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public int getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(int closeTime) {
        this.closeTime = closeTime;
    }

}
