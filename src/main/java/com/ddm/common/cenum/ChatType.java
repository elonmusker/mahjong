package com.ddm.common.cenum;

public enum ChatType {
    None(0), // 0-
    CHATTYPE_WORLD(1), // 1-世界频道
    CHATTYPE_GUILD(2), // 2-公会频道
    CHATTYPE_COMPANY(3), // 3-好友频道
    CHATTYPE_SYSTEM(4),// 4-系统频道
    CHATTYPE_ROOM(5),// 5-房间频道
    
    ;
    private int value;
    private ChatType(int value) {this.value = value;}
    public int value() {return value;}
    public static ChatType valueOf(int value) {
        for (ChatType flow : ChatType.values()) {
            if (flow.value == value) {
                return flow;
            }
        }
        return ChatType.None;
    }
}