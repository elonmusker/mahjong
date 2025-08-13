package com.ddm.server.business.player.feature.record;

import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.Feature;
import com.ddm.server.core.database.game.bo.VipRecordBO;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.stream.Collectors;

public class VipRecord extends Feature {

    public VipRecordBO record;

    public VipRecord(Player owner) {
        super(owner);
    }

    @Override
    public void loadDB() {
        record = BM.getBM(VipRecordBO.class).findOne("pid", player.getPid());

    }

    public VipRecordBO getOrCreate() {
        VipRecordBO bo = this.record;
        if (bo != null) {
            return bo;
        }
        synchronized (this) {
            bo = this.record;
            if (bo != null) {
                return bo;
            }
            bo = new VipRecordBO();
            bo.setPid(player.getPid());
            bo.insert();
            this.record = bo;
        }
        return bo;
    }

    /**
     * vip礼包领取状态
     * 
     * @return
     */
    public List<Boolean> getFetchGiftStatusList() {
        List<Integer> fetchList = Lists.newArrayList(getOrCreate().getLastFetchPrivateTimeAll());
        return fetchList.stream().map(x -> {
            return x > 0;
        }).collect(Collectors.toList());
    }

    /**
     * 设置领取vip礼包时间(只能领取一次)
     * 
     * 
     */
    public void setLastFetchPrivateTime(int level) {
        VipRecordBO bo = this.getOrCreate();
        bo.saveLastFetchPrivateTime(level, CommTime.nowSecond());
    }

    /**
     * 取得领取vip礼包的时间 0则没有领取过.
     * 
     * @param level
     * @return
     */
    public int getLastFetchPrivateTime(int level) {
        return getOrCreate().getLastFetchPrivateTime(level);
    }
}
