package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FixedTimeMailBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "mailId", comment = "php邮件ID")
    private long mailId;
    @DataBaseField(type = "varchar(500)", fieldname = "senderName", comment = "发送者")
    private String senderName;
    @DataBaseField(type = "varchar(500)", fieldname = "title", comment = "邮件标题")
    private String title;
    @DataBaseField(type = "varchar(500)", fieldname = "content", comment = "邮件描述")
    private String content;
    @DataBaseField(type = "varchar(500)", fieldname = "uniformIDList", comment = "物品Id列表")
    private String uniformIDList;
    @DataBaseField(type = "varchar(500)", fieldname = "uniformCountList", comment = "物品数量列表")
    private String uniformCountList;
    @DataBaseField(type = "int(11)", fieldname = "beginTime", comment = "开始时间")
    private int beginTime;
    @DataBaseField(type = "int(11)", fieldname = "hasSendNum", comment = "已发次数")
    private int hasSendNum;
    @DataBaseField(type = "int(11)", fieldname = "cyclesNum", comment = "循环次数")
    private int cyclesNum;

    public FixedTimeMailBO() {
        id = 0;
        mailId = 0L;
        senderName = "";
        title = "";
        content = "";
        uniformIDList = "";
        uniformCountList = "";
        beginTime = 0;
        hasSendNum = 0;
        cyclesNum = 0;
    }

    public FixedTimeMailBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        mailId = rs.getLong(2);
        senderName = rs.getString(3);
        title = rs.getString(4);
        content = rs.getString(5);
        uniformIDList = rs.getString(6);
        uniformCountList = rs.getString(7);
        beginTime = rs.getInt(8);
        hasSendNum = rs.getInt(9);
        cyclesNum = rs.getInt(10);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new FixedTimeMailBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `mailId`, `senderName`, `title`, `content`, `uniformIDList`, `uniformCountList`, `beginTime`, `hasSendNum`, `cyclesNum`";
    }

    @Override
    public String getTableName() {
        return "`fixedTimeMail`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(mailId).append("', ");
        strBuf.append("'").append(senderName == null ? null : senderName.replace("'","''")).append("', ");
        strBuf.append("'").append(title == null ? null : title.replace("'","''")).append("', ");
        strBuf.append("'").append(content == null ? null : content.replace("'","''")).append("', ");
        strBuf.append("'").append(uniformIDList == null ? null : uniformIDList.replace("'","''")).append("', ");
        strBuf.append("'").append(uniformCountList == null ? null : uniformCountList.replace("'","''")).append("', ");
        strBuf.append("'").append(beginTime).append("', ");
        strBuf.append("'").append(hasSendNum).append("', ");
        strBuf.append("'").append(cyclesNum).append("', ");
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

    // php邮件ID
    public long getMailId() { return this.mailId; }
    public void setMailId(long mailId) {
        if(mailId==this.mailId) 
            return;
        this.mailId = mailId; 
    }
    public void saveMailId(long mailId) {
        if(mailId==this.mailId) 
            return;
        this.mailId = mailId;
        saveField("mailId", mailId);
    }

    // 发送者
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

    // 开始时间
    public int getBeginTime() { return this.beginTime; }
    public void setBeginTime(int beginTime) {
        if(beginTime==this.beginTime) 
            return;
        this.beginTime = beginTime; 
    }
    public void saveBeginTime(int beginTime) {
        if(beginTime==this.beginTime) 
            return;
        this.beginTime = beginTime;
        saveField("beginTime", beginTime);
    }

    // 已发次数
    public int getHasSendNum() { return this.hasSendNum; }
    public void setHasSendNum(int hasSendNum) {
        if(hasSendNum==this.hasSendNum) 
            return;
        this.hasSendNum = hasSendNum; 
    }
    public void saveHasSendNum(int hasSendNum) {
        if(hasSendNum==this.hasSendNum) 
            return;
        this.hasSendNum = hasSendNum;
        saveField("hasSendNum", hasSendNum);
    }

    // 循环次数
    public int getCyclesNum() { return this.cyclesNum; }
    public void setCyclesNum(int cyclesNum) {
        if(cyclesNum==this.cyclesNum) 
            return;
        this.cyclesNum = cyclesNum; 
    }
    public void saveCyclesNum(int cyclesNum) {
        if(cyclesNum==this.cyclesNum) 
            return;
        this.cyclesNum = cyclesNum;
        saveField("cyclesNum", cyclesNum);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `mailId` = '").append(mailId).append("',");
        sBuilder.append(" `senderName` = '").append(senderName == null ? null : senderName.replace("'","''")).append("',");
        sBuilder.append(" `title` = '").append(title == null ? null : title.replace("'","''")).append("',");
        sBuilder.append(" `content` = '").append(content == null ? null : content.replace("'","''")).append("',");
        sBuilder.append(" `uniformIDList` = '").append(uniformIDList == null ? null : uniformIDList.replace("'","''")).append("',");
        sBuilder.append(" `uniformCountList` = '").append(uniformCountList == null ? null : uniformCountList.replace("'","''")).append("',");
        sBuilder.append(" `beginTime` = '").append(beginTime).append("',");
        sBuilder.append(" `hasSendNum` = '").append(hasSendNum).append("',");
        sBuilder.append(" `cyclesNum` = '").append(cyclesNum).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `fixedTimeMail` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`mailId` bigint(20) NOT NULL DEFAULT '0' COMMENT 'php邮件ID',"
                + "`senderName` varchar(500) NOT NULL DEFAULT '' COMMENT '发送者',"
                + "`title` varchar(500) NOT NULL DEFAULT '' COMMENT '邮件标题',"
                + "`content` varchar(500) NOT NULL DEFAULT '' COMMENT '邮件描述',"
                + "`uniformIDList` varchar(500) NOT NULL DEFAULT '' COMMENT '物品Id列表',"
                + "`uniformCountList` varchar(500) NOT NULL DEFAULT '' COMMENT '物品数量列表',"
                + "`beginTime` int(11) NOT NULL DEFAULT '0' COMMENT '开始时间',"
                + "`hasSendNum` int(11) NOT NULL DEFAULT '0' COMMENT '已发次数',"
                + "`cyclesNum` int(11) NOT NULL DEFAULT '0' COMMENT '循环次数',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='后台推送定时邮件'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
