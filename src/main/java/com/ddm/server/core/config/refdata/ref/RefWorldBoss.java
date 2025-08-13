package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.utils.CommTime;

public class RefWorldBoss extends RefBaseGame {

    @RefField(iskey = true)
    public int id; // 唯一编号
    public String Name;// boss名字
    public float UpMultiple; // 增长倍数
    public float DownMultiple; // 增长倍数
    public int BeginTime;// 开始时间
    public int EndTime;// 结束时间
    public int MailId;// 击杀奖励邮件ID
    public int Level; // 等级
    public int MaxHP; // 初始血量

    /**
     * 判断是否开启
     *
     * @return
     */
    public boolean isInOpenHour() {
        return (BeginTime <= CommTime.getTodayHour()) && (EndTime > CommTime.getTodayHour());
    }
    //
    // /**
    // * 封装攻击Boss奖励
    // *
    // * @param teamLevel
    // * @return
    // */
    // public Reward damageReward(int teamLevel) {
    // Reward damageReward = new Reward();
    // // 勋章
    // int baseMedal = Medal.get(0);
    // int upMedal = 0;
    // if (Medal.size() > 1) {
    // upMedal = Medal.get(1);
    // }
    // // damageReward.add(PrizeType.Medal, baseMedal + teamLevel * upMedal);
    // // 金币奖励
    // int baseGold = Gold.get(0);
    // int upGold = 0;
    // if (Gold.size() > 1) {
    // upGold = Gold.get(1);
    // }
    // damageReward.add(PrizeType.Gold, baseGold + teamLevel * upGold);
    // // 返回奖励
    // return damageReward;
    // }
    //

    @Override
    public boolean Assert() {
        // if (this.OpenDayList == null || this.OpenDayList.size() == 0) {
        // CommLogD.error("开启时间列表不能为空");
        // return false;
        // }
        // if (!RefAssert.inRef(this.KillRewards, RefReward.class, "ID", 0)) {
        // return false;
        // }
        return true;
    }

    @Override
    public boolean AssertAll(com.ddm.common.server.common.data.RefContainer<?> all) {
        return true;
    }
}
