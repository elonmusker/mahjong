package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.UnlockType;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.config.refdata.RefDataMgr;

public class RefUnlockFunction extends RefBaseGame {
    @RefField(iskey = true)
    public UnlockType id; // 解锁类别
    public int UnlockLevel; // 解锁玩家等级
    public int UnlockVip; // 解锁Vip等级

    /**
     * 判断功能是不是已经解锁，若功能解锁条件不足则抛出 WSException - NotEnough_UnlockCond
     * 
     * @param player
     * @param type
     * @throws WSException
     */
    public static void checkUnlock(Player player, UnlockType type) throws WSException {
        RefUnlockFunction ref = RefDataMgr.get(RefUnlockFunction.class, type);
        if (ref == null) {
            return;
        }
        if (ref.UnlockLevel != 0 && player.getLv() >= ref.UnlockLevel) {
            return;
        }
        if (ref.UnlockVip != 0 && player.getVipLevel() >= ref.UnlockVip) {
            return;
        }
        // PlayerLevel.IPlayerLevel iLevel = (PlayerLevel.IPlayerLevel) player.getFeature(PlayerLevel.class);
        // if (ref.UnlockRisk != 0 && iLevel.isLevelPass(ref.UnlockRisk)) {
        // return;
        // }
        throw new WSException(ErrorCode.NotEnough_UnlockCond, "解锁功能%s 需要等级:%s[或]VIP:%s, 当前值%s,%s", //
                type, ref.UnlockLevel, ref.UnlockVip, player.getLv(), player.getVipLevel());
    }

    /**
     * 判断功能是不是已经解锁
     * 
     * @param player
     * @param type
     * @return
     */
    public static boolean checkUnlockSave(Player player, UnlockType type) {
        RefUnlockFunction ref = RefDataMgr.get(RefUnlockFunction.class, type);
        if (ref == null) {
            return true;
        }
        if (ref.UnlockLevel != 0 && player.getLv() >= ref.UnlockLevel) {
            return true;
        }
        if (ref.UnlockVip != 0 && player.getVipLevel() >= ref.UnlockVip) {
            return true;
        }
        // PlayerLevel.IPlayerLevel iLevel = (PlayerLevel.IPlayerLevel) player.getFeature(PlayerLevel.class);
        // if (ref.UnlockRisk != 0 && iLevel.isLevelPass(ref.UnlockRisk)) {
        // return true;
        // }
        return false;
    }

    /**
     * 判断功能是不是已经解锁
     * 
     * @param teamLevel
     * @param vipLevel
     * @param type
     * @return
     */
    public static boolean checkUnlockSave(int teamLevel, int vipLevel, UnlockType type) {
        RefUnlockFunction ref = RefDataMgr.get(RefUnlockFunction.class, type);
        if (ref == null) {
            return true;
        }
        if (ref.UnlockLevel != 0 && teamLevel >= ref.UnlockLevel) {
            return true;
        }
        if (ref.UnlockVip != 0 && vipLevel >= ref.UnlockVip) {
            return true;
        }
        return false;
    }

    @Override
    public boolean Assert() {
        // if (this.UnlockLevel == 0 && this.UnlockVip == 0) {
        // CommLogD.error("类别={}的UnlockLevel和UnlockVip不能同时为0", this.UnlockLevel);
        // return false;
        // }
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
