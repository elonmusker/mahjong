package com.ddm.server.business.player.feature.features;

import com.ddm.common.cenum.Achievement.AchievementType;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.Feature;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefRecharge;
import com.ddm.server.core.database.game.bo.PlayerRechargeInfoBO;
import com.ddm.server.core.database.game.bo.PlayerRechargeRecordBO;
import com.ddm.server.core.database.game.bo.RechargeOrderBO;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * @author max
 * @date 2016年1月12日
 */
public class RechargeFeature extends Feature {

    public RechargeFeature(Player owner) {
        super(owner);
    }

    // 充值记录
    public Map<String, PlayerRechargeRecordBO> rechargeRecords;
    // 年月卡信息
    public PlayerRechargeInfoBO rechargeInfo;

    @Override
    public void loadDB() {
        // 充值记录
        List<PlayerRechargeRecordBO> recordBOs = BM.getBM(PlayerRechargeRecordBO.class).findAll("pid", player.getPid());
        rechargeRecords = new HashMap<>();
        for (PlayerRechargeRecordBO r : recordBOs) {
            rechargeRecords.put(r.getGoodsID(), r);
        }
        // 年月卡信息
        rechargeInfo = BM.getBM(PlayerRechargeInfoBO.class).findOne("pid", player.getPid());
    }
    
    //获取指定商品类似的充值信息
    public PlayerRechargeRecordBO getRecharged(String goodsid) {
        return this.rechargeRecords.get(goodsid);
    }
    
    
    public Collection<PlayerRechargeRecordBO> getRecharged() {
        return this.rechargeRecords.values();
    }
    
    //是否充值过非月卡类商品
    public boolean isRecharged() {
        int exceptNum = 0;

        for (RefRecharge ref : RefDataMgr.getAll(RefRecharge.class).values()) {
            if (ref.RebateAchievement == AchievementType.MonthCardCrystal || ref.RebateAchievement == AchievementType.YearCardCrystal) {
                if (this.rechargeRecords.get(ref.id) != null)
                    exceptNum++;
            }

        }

        return (this.rechargeRecords.values().size() - exceptNum) > 0;
    }
    
    //记录玩家某个商品的购买记录
    public void recordRecharge(RechargeOrderBO orderBO, String resetsign) {
        PlayerRechargeRecordBO bo = this.rechargeRecords.get(orderBO.getProductid());
        if (bo != null) {
            bo.setBuyCount(bo.getBuyCount() + orderBO.getQuantity());
            bo.setLastBuyTime(CommTime.nowSecond());
            bo.saveResetSign(resetsign);
            bo.saveAll();
        } else {
            bo = new PlayerRechargeRecordBO();
            bo.setPid(player.getPid());
            bo.setGoodsID(orderBO.getProductid());
            bo.setBuyCount(bo.getBuyCount() + orderBO.getQuantity());
            bo.setLastBuyTime(CommTime.nowSecond());
            bo.setResetSign(resetsign);
            bo.insert();
            this.rechargeRecords.put(orderBO.getProductid(), bo);
        }
    }
    
    //获取月卡剩余时间
    public int getRebateRemains(AchievementType rebateAchievement) {
        if (this.rechargeInfo == null) {
            return 0;
        } else if (rebateAchievement == AchievementType.MonthCardCrystal) {
            return this.rechargeInfo.getMonthCardRemains();
        } else if (rebateAchievement == AchievementType.YearCardCrystal) {
            return this.rechargeInfo.getPermantCardRemains();
        } else {
            throw new UnsupportedOperationException("暂不支持月卡或至尊卡以外的月卡类型");
        }
    }
    
    //减少月卡时限
    public void desRebateRemains(int day) {
        if (this.rechargeInfo == null) {
            return;
        }
        this.rechargeInfo.saveMonthCardRemains(Math.max(0, this.rechargeInfo.getMonthCardRemains() - day));
    }

    //增加月卡时限
    public void incRebateRemains(AchievementType rebateAchievement, int rebateDays) {
        if (this.rechargeInfo == null) {
            synchronized (this) {
                if (this.rechargeInfo == null) {
                    this.rechargeInfo = new PlayerRechargeInfoBO();
                    this.rechargeInfo.setPid(player.getPid());
                    this.rechargeInfo.insert();
                }
            }
        }
        if (rebateAchievement == AchievementType.MonthCardCrystal) {
            this.rechargeInfo.saveMonthCardRemains(this.rechargeInfo.getMonthCardRemains() + rebateDays);

        } else if (rebateAchievement == AchievementType.YearCardCrystal) {
            this.rechargeInfo.savePermantCardRemains(rebateDays);
        } else {
            throw new UnsupportedOperationException("暂不支持月卡或至尊卡以外的月卡类型");
        }
    }
}
