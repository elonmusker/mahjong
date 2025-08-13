/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

public class RefVIP extends RefBaseGame {

    @RefField(iskey = true)
    public int id; // VIP等级
    public int CurNeedExp; // 本級需要經驗

    public int AddPackage; // 增加背包上限

    public int EquipInstanceTimes; // 每日可挑战剧情副本次数

    public int GemInstanceTimes; // 每日可挑战宝石副本次数

    public int MeridianInstanceTimes; // 每日经脉副本次数

    public int ArenalTimes; // 每日可购买竞技场次数

    public int DailyRefreshStoreTimes;// 商店每日最大刷新次数（通用）

    public int PrivateGiftID;// VIP礼包

    /**
     * 进行断言，发现问题配表存在问题时终止服务器启动
     * 
     * @return FALSE 终止启动，TRUE 校验通过
     */
    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
