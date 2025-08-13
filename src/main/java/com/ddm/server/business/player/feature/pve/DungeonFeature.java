package com.ddm.server.business.player.feature.pve;

import com.ddm.common.cenum.UnlockType;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.Feature;
import com.ddm.server.business.player.item.Reward;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefUnlockFunction;
import com.ddm.server.core.database.game.bo.PlayerBO;

public class DungeonFeature extends Feature {

    public DungeonFeature(Player player) {
        super(player);
    }

    private int lastWinTime = 0;

    @Override
    public void loadDB() {
        // do nothing
    }

    public boolean isInWinCD() {
        int cd = RefDataMgr.getFactor("DungeonCD", 3);
        return this.lastWinTime + RefDataMgr.getFactor("DungeonCD", cd) > CommTime.nowSecond();
    }

    public int getLevel() {
        return 0;
    }

    public void nextDungeon() {
    }

    public void calcOfflineReward() {
        if (!RefUnlockFunction.checkUnlockSave(player, UnlockType.OfflineReward)) {
            return;
        }
        PlayerBO bo = player.getPlayerBO();
        if (bo.getLastLogout() == 0) {
            return;// 从未登陆过
        }
        int offline = CommTime.nowSecond() - bo.getLastLogout();
        int maxOffline = RefDataMgr.getFactor("Offline_MaxOffline", 86400);
        int waves = Math.min(maxOffline, offline) / RefDataMgr.getFactor("Offline_DungeonInterval", 8);
        if (waves <= 0) {
            return;
        }

    }

    private int begintime = 0;
    private Reward reward = null;

    public void beginFight(Reward reward) {
        this.begintime = CommTime.nowSecond();
        this.reward = reward;
    }

    public Reward win() throws WSException {
        if (begintime == 0 || CommTime.nowSecond() - begintime > 60) {
            throw new WSException(ErrorCode.Dungeon_NotBegin, "战斗未开始，没有对应奖励");
        }
        this.lastWinTime = CommTime.nowSecond();
        return this.reward;
    }
}
