package com.ddm.server.business.player.feature.worldboss;

import com.ddm.common.cenum.BattleStatus;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.core.config.refdata.RefDataMgr;

public class WorldBossConfig {

    /**
     * 战斗CD
     * 
     * @param bo
     * @return
     */
    // public static int getFightCD(WorldBossChallengeBO bo) {
    // int fightCD = bo.getBeginFightTime() + RefDataMgr.getFactor("WorldBossAttackCD", 5) - CommTime.nowSecond();
    // return fightCD < 0 ? 0 : fightCD;
    // }

    /**
     * 世界Boss复活CD
     * 
     * @param bo
     * @return
     */
    // public static int getBossReliveCD(WorldBossBO bo) {
    // int relive = bo.getDeadTime() + RefDataMgr.getFactor("WorldBossReviveCD", 30) - CommTime.nowSecond();
    // return relive < 0 ? 0 : relive;
    // }

    /**
     * 世界Boss复活等待CD
     * 
     * @return
     */
    public static int getReliveTaskWaitCD() {
        return RefDataMgr.getFactor("WorldBossReviveCD", 30) * 1000;
    }

    /**
     * 世界Boss是否开启
     * 
     * @return
     */
    // public static boolean isInOpenDay() {
    // return RefDataMgr.getAll(RefWorldBoss.class).first().isInOpenDay();
    // }

    /**
     * 世界Boss开启状态
     * 
     * @return
     */
    public static BattleStatus getTodayFightStatus() {
        int todaySecond = CommTime.getTodaySecond();
        int beginTime = RefDataMgr.getFactor("WorldBossBeginFightTime");
        int endTime = RefDataMgr.getFactor("WorldBossEndFightTime");
        if (todaySecond < beginTime) {
            return BattleStatus.NotBeginning;
        } else if (todaySecond >= endTime) {
            return BattleStatus.BattleEnded;
        } else {
            return BattleStatus.Battling;
        }
    }

}
