package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ChatMessageBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "int(11)", fieldname = "chatType", comment = "聊天频道[1、世界频道 2、公会频道 3、私聊频道 4、系统频道]")
    private int chatType;
    @DataBaseField(type = "bigint(20)", fieldname = "receiveCId", comment = "其余表示玩家pid[现在的玩家pid都是大数字]")
    private long receiveCId;
    @DataBaseField(type = "bigint(20)", fieldname = "senderCId", comment = "发送者CID")
    private long senderCId;
    @DataBaseField(type = "varchar(500)", fieldname = "content", comment = "聊天内容")
    private String content;
    @DataBaseField(type = "int(11)", fieldname = "sendTime", comment = "发送时间")
    private int sendTime;
    @DataBaseField(type = "int(11)", fieldname = "quickID", comment = "快捷ID")
    private int quickID;

    public ChatMessageBO() {
        id = 0;
        chatType = 0;
        receiveCId = 0L;
        senderCId = 0L;
        content = "";
        sendTime = 0;
        quickID = 0;
    }

    public ChatMessageBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        chatType = rs.getInt(2);
        receiveCId = rs.getLong(3);
        senderCId = rs.getLong(4);
        content = rs.getString(5);
        sendTime = rs.getInt(6);
        quickID = rs.getInt(7);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ChatMessageBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `chatType`, `receiveCId`, `senderCId`, `content`, `sendTime`, `quickID`";
    }

    @Override
    public String getTableName() {
        return "`chatMessage`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(chatType).append("', ");
        strBuf.append("'").append(receiveCId).append("', ");
        strBuf.append("'").append(senderCId).append("', ");
        strBuf.append("'").append(content == null ? null : content.replace("'","''")).append("', ");
        strBuf.append("'").append(sendTime).append("', ");
        strBuf.append("'").append(quickID).append("', ");
        strBuf.deleteCharAt(strBuf.length() - 2);
        return strBuf.toString();
    }

    @Override
    public ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
    }

    @Override
    public void setId(long iID) {
        id = iID;
    }

    @Override
    public long getId() {
        return id;
    }

    // 聊天频道[1、世界频道 2、公会频道 3、私聊频道 4、系统频道]
    public int getChatType() { return this.chatType; }
    public void setChatType(int chatType) {
        if(chatType==this.chatType) 
            return;
        this.chatType = chatType; 
    }
    public void saveChatType(int chatType) {
        if(chatType==this.chatType) 
            return;
        this.chatType = chatType;
        saveField("chatType", chatType);
    }

    // 其余表示玩家pid[现在的玩家pid都是大数字]
    public long getReceiveCId() { return this.receiveCId; }
    public void setReceiveCId(long receiveCId) {
        if(receiveCId==this.receiveCId) 
            return;
        this.receiveCId = receiveCId; 
    }
    public void saveReceiveCId(long receiveCId) {
        if(receiveCId==this.receiveCId) 
            return;
        this.receiveCId = receiveCId;
        saveField("receiveCId", receiveCId);
    }

    // 发送者CID
    public long getSenderCId() { return this.senderCId; }
    public void setSenderCId(long senderCId) {
        if(senderCId==this.senderCId) 
            return;
        this.senderCId = senderCId; 
    }
    public void saveSenderCId(long senderCId) {
        if(senderCId==this.senderCId) 
            return;
        this.senderCId = senderCId;
        saveField("senderCId", senderCId);
    }

    // 聊天内容
    public String getContent() { return this.content; }
    public void setContent(String content) {
        if(content.equals(this.content)) 
            return;
        this.content = content; 
    }
    public void saveContent(String content) {
        if(content.equals(this.content)) 
            return;
        this.content = content;
        saveField("content", content);
    }

    // 发送时间
    public int getSendTime() { return this.sendTime; }
    public void setSendTime(int sendTime) {
        if(sendTime==this.sendTime) 
            return;
        this.sendTime = sendTime; 
    }
    public void saveSendTime(int sendTime) {
        if(sendTime==this.sendTime) 
            return;
        this.sendTime = sendTime;
        saveField("sendTime", sendTime);
    }

    // 快捷ID
    public int getQuickID() { return this.quickID; }
    public void setQuickID(int quickID) {
        if(quickID==this.quickID) 
            return;
        this.quickID = quickID; 
    }
    public void saveQuickID(int quickID) {
        if(quickID==this.quickID) 
            return;
        this.quickID = quickID;
        saveField("quickID", quickID);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `chatType` = '").append(chatType).append("',");
        sBuilder.append(" `receiveCId` = '").append(receiveCId).append("',");
        sBuilder.append(" `senderCId` = '").append(senderCId).append("',");
        sBuilder.append(" `content` = '").append(content == null ? null : content.replace("'","''")).append("',");
        sBuilder.append(" `sendTime` = '").append(sendTime).append("',");
        sBuilder.append(" `quickID` = '").append(quickID).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `chatMessage` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`chatType` int(11) NOT NULL DEFAULT '0' COMMENT '聊天频道[1、世界频道 2、公会频道 3、私聊频道 4、系统频道]',"
                + "`receiveCId` bigint(20) NOT NULL DEFAULT '0' COMMENT '其余表示玩家pid[现在的玩家pid都是大数字]',"
                + "`senderCId` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者CID',"
                + "`content` varchar(500) NOT NULL DEFAULT '' COMMENT '聊天内容',"
                + "`sendTime` int(11) NOT NULL DEFAULT '0' COMMENT '发送时间',"
                + "`quickID` int(11) NOT NULL DEFAULT '0' COMMENT '快捷ID',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='聊天信息表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
