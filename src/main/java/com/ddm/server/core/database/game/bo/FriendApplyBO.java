package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FriendApplyBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "所属玩家pid")
    private long pid;
    @DataBaseField(type = "bigint(20)", fieldname = "friendCId", comment = "好友玩家pid")
    private long friendCId;
    @DataBaseField(type = "varchar(500)", fieldname = "content", comment = "附加内容")
    private String content;
    @DataBaseField(type = "int(11)", fieldname = "applyTime", comment = "申请时间戳[秒]")
    private int applyTime;

    public FriendApplyBO() {
        id = 0;
        pid = 0L;
        friendCId = 0L;
        content = "";
        applyTime = 0;
    }

    public FriendApplyBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        friendCId = rs.getLong(3);
        content = rs.getString(4);
        applyTime = rs.getInt(5);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new FriendApplyBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getPid();
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `friendCId`, `content`, `applyTime`";
    }

    @Override
    public String getTableName() {
        return "`friendApply`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(friendCId).append("', ");
        strBuf.append("'").append(content == null ? null : content.replace("'","''")).append("', ");
        strBuf.append("'").append(applyTime).append("', ");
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

    // 所属玩家pid
    public long getPid() { return this.pid; }
    public void setPid(long pid) {
        if(pid==this.pid) 
            return;
        this.pid = pid; 
    }
    public void savePid(long pid) {
        if(pid==this.pid) 
            return;
        this.pid = pid;
        saveField("pid", pid);
    }

    // 好友玩家pid
    public long getFriendCId() { return this.friendCId; }
    public void setFriendCId(long friendCId) {
        if(friendCId==this.friendCId) 
            return;
        this.friendCId = friendCId; 
    }
    public void saveFriendCId(long friendCId) {
        if(friendCId==this.friendCId) 
            return;
        this.friendCId = friendCId;
        saveField("friendCId", friendCId);
    }

    // 附加内容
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

    // 申请时间戳[秒]
    public int getApplyTime() { return this.applyTime; }
    public void setApplyTime(int applyTime) {
        if(applyTime==this.applyTime) 
            return;
        this.applyTime = applyTime; 
    }
    public void saveApplyTime(int applyTime) {
        if(applyTime==this.applyTime) 
            return;
        this.applyTime = applyTime;
        saveField("applyTime", applyTime);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `friendCId` = '").append(friendCId).append("',");
        sBuilder.append(" `content` = '").append(content == null ? null : content.replace("'","''")).append("',");
        sBuilder.append(" `applyTime` = '").append(applyTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `friendApply` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '所属玩家pid',"
                + "`friendCId` bigint(20) NOT NULL DEFAULT '0' COMMENT '好友玩家pid',"
                + "`content` varchar(500) NOT NULL DEFAULT '' COMMENT '附加内容',"
                + "`applyTime` int(11) NOT NULL DEFAULT '0' COMMENT '申请时间戳[秒]',"
//                + "KEY `pid` (`pid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='好友申请列表[存储加好友申请]'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
