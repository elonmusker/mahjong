package com.ddm.server.business.player.feature;

import com.ddm.common.server.common.db.BM;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.database.game.bo.AccountBO;

public class AccountFeature extends Feature {

    public AccountFeature(Player owner) {
        super(owner);
    }

    public AccountBO bo;

    @Override
    public void loadDB() {
        bo = BM.getBM(AccountBO.class).findOne("open_id", "");
        if (bo == null) {
            bo = new AccountBO();
            bo.setUsername(player.getName());
            bo.setCreateTime(player.getPlayerBO().getCreateTime());
            bo.insert();
        }
    }

    enum LoginState {
        NONE, CREATE, LOGIN, LOGOUT, CHANGE
    }

    /**
     * 玩家账号信息
     * 
     * @return
     */
    public AccountBO getAccount() {
        return this.bo;
    }
}
