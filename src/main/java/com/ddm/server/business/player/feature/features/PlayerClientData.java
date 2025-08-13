package com.ddm.server.business.player.feature.features;

import com.ddm.common.server.common.db.BM;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.Feature;
import com.ddm.server.core.database.game.bo.ClientdataBO;
import com.ddm.server.core.database.game.bo.ClientguideBO;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class PlayerClientData extends Feature {

    private static final int FIELD_MAXLENGTH = 25000;

    public PlayerClientData(Player owner) {
        super(owner);
    }

    public ClientdataBO clientData;
    public ClientguideBO ClientGuide;

    @Override
    public void loadDB() {
        long cid = player.getPid();
        clientData = BM.getBM(ClientdataBO.class).findOne("cid", cid);
        if (clientData == null) {
            clientData = new ClientdataBO();
            clientData.setPid(player.getPid());
            clientData.insert();
        }

        ClientGuide = BM.getBM(ClientguideBO.class).findOne("cid", cid);
        if (ClientGuide == null) {
            ClientGuide = new ClientguideBO();
            ClientGuide.setPid(player.getPid());
            ClientGuide.insert();
        }

    }

    public boolean setClientDataField(int idx, String val) {
        if (val.toCharArray().length > FIELD_MAXLENGTH)
            return false;

        this.clientData.saveVstr(idx, val);
        return true;
    }

    public String getClientDataField(int idx) {
        return this.clientData.getVstr(idx);
    }


}
