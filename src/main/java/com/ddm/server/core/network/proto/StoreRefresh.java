package com.ddm.server.core.network.proto;

import com.ddm.common.cenum.StoreType;

public class StoreRefresh {
    StoreType storeType;
    int nextRefreshTime;
    int remainsec;
    int freeRefreshTimes;
    int paidRefreshTimes;

    public StoreType getStoreType() {
        return storeType;
    }

    public void setStoreType(StoreType storeType) {
        this.storeType = storeType;
    }

    public int getNextRefreshTime() {
        return nextRefreshTime;
    }

    public void setNextRefreshTime(int nextRefreshTime) {
        this.nextRefreshTime = nextRefreshTime;
    }

    public int getRemainsec() {
        return remainsec;
    }

    public void setRemainsec(int remainsec) {
        this.remainsec = remainsec;
    }

    public int getFreeRefreshTimes() {
        return freeRefreshTimes;
    }

    public void setFreeRefreshTimes(int freeRefreshTimes) {
        this.freeRefreshTimes = freeRefreshTimes;
    }

    public int getPaidRefreshTimes() {
        return paidRefreshTimes;
    }

    public void setPaidRefreshTimes(int paidRefreshTimes) {
        this.paidRefreshTimes = paidRefreshTimes;
    }

    public StoreRefresh() {
    }

}
