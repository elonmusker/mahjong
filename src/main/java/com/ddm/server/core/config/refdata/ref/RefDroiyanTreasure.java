/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.server.core.config.refdata.RefDataMgr;

/**
 *
 * @author blade
 */
public class RefDroiyanTreasure extends RefBaseGame {

    @RefField(iskey = true)
    public int id; //
    public int LevelMax;// 需要等级
    public int Time;// 打开时间
    public int Rate;// 掉落概率 万分比
    public int Reward;// 关联奖励

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }

    public static RefDroiyanTreasure findTreature(int range) {
        RefContainer<RefDroiyanTreasure> all = RefDataMgr.getAll(RefDroiyanTreasure.class);
        RefDroiyanTreasure preOne = null;
        int total_range = 0;
        for (RefDroiyanTreasure ref : all.values()) {
            total_range += ref.Rate;
            // (preOne != null && lv > preOne.LevelMax) && -- 永远为真
            if (range <= total_range) {
                preOne = ref;
                break;
            }
        }
        return preOne;
    }

}
