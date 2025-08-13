package com.ddm.common.cenum;

//领取状态
public enum FetchStatus {
    None, // 0-
    Cannot, // 1-不可领取
    Can, // 2-可领取
    Fetched, // 3-已领取
    NeverFetched, // 4-未领取
}
