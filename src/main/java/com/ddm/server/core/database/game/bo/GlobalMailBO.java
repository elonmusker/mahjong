package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GlobalMailBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "varchar(500)", fieldname = "senderName", comment = "发送者名称")
    private String senderName;
    @DataBaseField(type = "varchar(200)", fieldname = "title", comment = "邮件标题")
    private String title;
    @DataBaseField(type = "varchar(500)", fieldname = "content", comment = "邮件描述")
    private String content;
    @DataBaseField(type = "int(11)", fieldname = "createTime", comment = "邮件发送时间(单位s)")
    private int createTime;
    @DataBaseField(type = "int(11)", fieldname = "existTime", comment = "邮件生存时间(s)")
    private int existTime;
    @DataBaseField(type = "int(11)", fieldname = "pickUpExistTime", comment = "读取领取后生存时间(单位s)")
    private int pickUpExistTime;
    @DataBaseField(type = "varchar(500)", fieldname = "uniformIDList", comment = "物品Id列表")
    private String uniformIDList;
    @DataBaseField(type = "varchar(500)", fieldname = "uniformCountList", comment = "物品数量列表")
    private String uniformCountList;

    public GlobalMailBO() {
        id = 0;
        senderName = "";
        title = "";
        content = "";
        createTime = 0;
        existTime = 0;
        pickUpExistTime = 0;
        uniformIDList = "";
        uniformCountList = "";
    }

    public GlobalMailBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        senderName = rs.getString(2);
        title = rs.getString(3);
        content = rs.getString(4);
        createTime = rs.getInt(5);
        existTime = rs.getInt(6);
        pickUpExistTime = rs.getInt(7);
        uniformIDList = rs.getString(8);
        uniformCountList = rs.getString(9);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new GlobalMailBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `senderName`, `title`, `content`, `createTime`, `existTime`, `pickUpExistTime`, `uniformIDList`, `uniformCountList`";
    }

    @Override
    public String getTableName() {
        return "`globalMail`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(senderName == null ? null : senderName.replace("'","''")).append("', ");
        strBuf.append("'").append(title == null ? null : title.replace("'","''")).append("', ");
        strBuf.append("'").append(content == null ? null : content.replace("'","''")).append("', ");
        strBuf.append("'").append(createTime).append("', ");
        strBuf.append("'").append(existTime).append("', ");
        strBuf.append("'").append(pickUpExistTime).append("', ");
        strBuf.append("'").append(uniformIDList == null ? null : uniformIDList.replace("'","''")).append("', ");
        strBuf.append("'").append(uniformCountList == null ? null : uniformCountList.replace("'","''")).append("', ");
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

    // 发送者名称
    public String getSenderName() { return this.senderName; }
    public void setSenderName(String senderName) {
        if(senderName.equals(this.senderName)) 
            return;
        this.senderName = senderName; 
    }
    public void saveSenderName(String senderName) {
        if(senderName.equals(this.senderName)) 
            return;
        this.senderName = senderName;
        saveField("senderName", senderName);
    }

    // 邮件标题
    public String getTitle() { return this.title; }
    public void setTitle(String title) {
        if(title.equals(this.title)) 
            return;
        this.title = title; 
    }
    public void saveTitle(String title) {
        if(title.equals(this.title)) 
            return;
        this.title = title;
        saveField("title", title);
    }

    // 邮件描述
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

    // 邮件发送时间(单位s)
    public int getCreateTime() { return this.createTime; }
    public void setCreateTime(int createTime) {
        if(createTime==this.createTime) 
            return;
        this.createTime = createTime; 
    }
    public void saveCreateTime(int createTime) {
        if(createTime==this.createTime) 
            return;
        this.createTime = createTime;
        saveField("createTime", createTime);
    }

    // 邮件生存时间(s)
    public int getExistTime() { return this.existTime; }
    public void setExistTime(int existTime) {
        if(existTime==this.existTime) 
            return;
        this.existTime = existTime; 
    }
    public void saveExistTime(int existTime) {
        if(existTime==this.existTime) 
            return;
        this.existTime = existTime;
        saveField("existTime", existTime);
    }

    // 读取领取后生存时间(单位s)
    public int getPickUpExistTime() { return this.pickUpExistTime; }
    public void setPickUpExistTime(int pickUpExistTime) {
        if(pickUpExistTime==this.pickUpExistTime) 
            return;
        this.pickUpExistTime = pickUpExistTime; 
    }
    public void savePickUpExistTime(int pickUpExistTime) {
        if(pickUpExistTime==this.pickUpExistTime) 
            return;
        this.pickUpExistTime = pickUpExistTime;
        saveField("pickUpExistTime", pickUpExistTime);
    }

    // 物品Id列表
    public String getUniformIDList() { return this.uniformIDList; }
    public void setUniformIDList(String uniformIDList) {
        if(uniformIDList.equals(this.uniformIDList)) 
            return;
        this.uniformIDList = uniformIDList; 
    }
    public void saveUniformIDList(String uniformIDList) {
        if(uniformIDList.equals(this.uniformIDList)) 
            return;
        this.uniformIDList = uniformIDList;
        saveField("uniformIDList", uniformIDList);
    }

    // 物品数量列表
    public String getUniformCountList() { return this.uniformCountList; }
    public void setUniformCountList(String uniformCountList) {
        if(uniformCountList.equals(this.uniformCountList)) 
            return;
        this.uniformCountList = uniformCountList; 
    }
    public void saveUniformCountList(String uniformCountList) {
        if(uniformCountList.equals(this.uniformCountList)) 
            return;
        this.uniformCountList = uniformCountList;
        saveField("uniformCountList", uniformCountList);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `senderName` = '").append(senderName == null ? null : senderName.replace("'","''")).append("',");
        sBuilder.append(" `title` = '").append(title == null ? null : title.replace("'","''")).append("',");
        sBuilder.append(" `content` = '").append(content == null ? null : content.replace("'","''")).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.append(" `existTime` = '").append(existTime).append("',");
        sBuilder.append(" `pickUpExistTime` = '").append(pickUpExistTime).append("',");
        sBuilder.append(" `uniformIDList` = '").append(uniformIDList == null ? null : uniformIDList.replace("'","''")).append("',");
        sBuilder.append(" `uniformCountList` = '").append(uniformCountList == null ? null : uniformCountList.replace("'","''")).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `globalMail` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`senderName` varchar(500) NOT NULL DEFAULT '' COMMENT '发送者名称',"
                + "`title` varchar(200) NOT NULL DEFAULT '' COMMENT '邮件标题',"
                + "`content` varchar(500) NOT NULL DEFAULT '' COMMENT '邮件描述',"
                + "`createTime` int(11) NOT NULL DEFAULT '0' COMMENT '邮件发送时间(单位s)',"
                + "`existTime` int(11) NOT NULL DEFAULT '0' COMMENT '邮件生存时间(s)',"
                + "`pickUpExistTime` int(11) NOT NULL DEFAULT '0' COMMENT '读取领取后生存时间(单位s)',"
                + "`uniformIDList` varchar(500) NOT NULL DEFAULT '' COMMENT '物品Id列表',"
                + "`uniformCountList` varchar(500) NOT NULL DEFAULT '' COMMENT '物品数量列表',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='记录gm发送的全服邮件信息'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
