package com.ddm.server.core.network.client2game;

import java.util.HashSet;

public class ZoneForward {

    public static HashSet<Short> ForwardList = new HashSet<>();

    static {
        ForwardList.add((short) 0x1201);
        ForwardList.add((short) 0x1202);
        ForwardList.add((short) 0x1203);
        ForwardList.add((short) 0x1205);
        ForwardList.add((short) 0x1206);
        ForwardList.add((short) 0x1207);
        ForwardList.add((short) 0x1208);
        ForwardList.add((short) 0x1209);
        ForwardList.add((short) 0x120a);
        ForwardList.add((short) 0x1301);
        ForwardList.add((short) 0x1302);
        ForwardList.add((short) 0x1303);
        ForwardList.add((short) 0x1304);
        ForwardList.add((short) 0x1319);
        ForwardList.add((short) 0x1B21);
        ForwardList.add((short) 0x1B22);
        ForwardList.add((short) 0x1B23);
        ForwardList.add((short) 0x1B24);
    }
}
