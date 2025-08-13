package com.ddm.server.core.network.proto;

import com.ddm.common.cenum.ConstEnum.UniverseMessageType;

import java.util.List;

public class MarqueeNoticeInfo {
    UniverseMessageType type;
    List<String> content;

    public MarqueeNoticeInfo(UniverseMessageType type, List<String> content) {
        this.type = type;
        this.content = content;
    }
}
