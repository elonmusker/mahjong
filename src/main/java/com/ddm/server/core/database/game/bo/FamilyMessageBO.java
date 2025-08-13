package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FamilyMessageBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "familyID", comment = "工会ID")
    private long familyID;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "留言玩家")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "likeID", comment = "点赞ID")
    private int likeID;
    @DataBaseField(type = "varchar(30)", fieldname = "content", comment = "留言")
    private String content;

    public FamilyMessageBO() {
        id = 0;
        familyID = 0L;
        pid = 0L;
        likeID = 0;
        content = "";
    }

    public FamilyMessageBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        familyID = rs.getLong(2);
        pid = rs.getLong(3);
        likeID = rs.getInt(4);
        content = rs.getString(5);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new FamilyMessageBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `familyID`, `pid`, `likeID`, `content`";
    }

    @Override
    public String getTableName() {
        return "`familyMessage`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(familyID).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(likeID).append("', ");
        strBuf.append("'").append(content == null ? null : content.replace("'","''")).append("', ");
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

    // 工会ID
    public long getFamilyID() { return this.familyID; }
    public void setFamilyID(long familyID) {
        if(familyID==this.familyID) 
            return;
        this.familyID = familyID; 
    }
    public void saveFamilyID(long familyID) {
        if(familyID==this.familyID) 
            return;
        this.familyID = familyID;
        saveField("familyID", familyID);
    }

    // 留言玩家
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

    // 点赞ID
    public int getLikeID() { return this.likeID; }
    public void setLikeID(int likeID) {
        if(likeID==this.likeID) 
            return;
        this.likeID = likeID; 
    }
    public void saveLikeID(int likeID) {
        if(likeID==this.likeID) 
            return;
        this.likeID = likeID;
        saveField("likeID", likeID);
    }

    // 留言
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



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `familyID` = '").append(familyID).append("',");
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `likeID` = '").append(likeID).append("',");
        sBuilder.append(" `content` = '").append(content == null ? null : content.replace("'","''")).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `familyMessage` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`familyID` bigint(20) NOT NULL DEFAULT '0' COMMENT '工会ID',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '留言玩家',"
                + "`likeID` int(11) NOT NULL DEFAULT '0' COMMENT '点赞ID',"
                + "`content` varchar(30) NOT NULL DEFAULT '' COMMENT '留言',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='工会'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
