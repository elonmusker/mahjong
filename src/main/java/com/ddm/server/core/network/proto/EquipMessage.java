package com.ddm.server.core.network.proto;

import com.ddm.common.cenum.EquipPos;
import com.ddm.server.core.database.game.bo.EquipBO;

import java.util.List;

public class EquipMessage {
    int equipId;
    long sid;
    List<Integer> attrs;
    int charId;
    EquipPos pos;

    public EquipMessage(EquipBO bo) {
        equipId = bo.getEquipId();
        sid = bo.getId();
        attrs = bo.getAttrAll();
        pos = EquipPos.values()[bo.getPos()];
        charId = bo.getCharId();
    }
}
