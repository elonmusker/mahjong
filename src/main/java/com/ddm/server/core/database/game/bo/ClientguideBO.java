package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ClientguideBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "groupId", comment = "组id")
    private int groupId;
    @DataBaseField(type = "varchar(2000)", fieldname = "finishList", comment = "完成的引导组id，建议采用组id列表的序号按位存放，使用long值存储。该字段由客户端使用与解析")
    private String finishList;
    @DataBaseField(type = "varchar(2000)", fieldname = "triggerList", comment = "完成的引导组id，建议采用组id列表的序号按位存放，使用long值存储。该字段由客户端使用与解析")
    private String triggerList;

    public ClientguideBO() {
        id = 0;
        pid = 0L;
        groupId = 0;
        finishList = "";
        triggerList = "";
    }

    public ClientguideBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        groupId = rs.getInt(3);
        finishList = rs.getString(4);
        triggerList = rs.getString(5);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ClientguideBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getPid();
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `groupId`, `finishList`, `triggerList`";
    }

    @Override
    public String getTableName() {
        return "`clientguide`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(groupId).append("', ");
        strBuf.append("'").append(finishList == null ? null : finishList.replace("'","''")).append("', ");
        strBuf.append("'").append(triggerList == null ? null : triggerList.replace("'","''")).append("', ");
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

    // 玩家ID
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

    // 组id
    public int getGroupId() { return this.groupId; }
    public void setGroupId(int groupId) {
        if(groupId==this.groupId) 
            return;
        this.groupId = groupId; 
    }
    public void saveGroupId(int groupId) {
        if(groupId==this.groupId) 
            return;
        this.groupId = groupId;
        saveField("groupId", groupId);
    }

    // 完成的引导组id，建议采用组id列表的序号按位存放，使用long值存储。该字段由客户端使用与解析
    public String getFinishList() { return this.finishList; }
    public void setFinishList(String finishList) {
        if(finishList.equals(this.finishList)) 
            return;
        this.finishList = finishList; 
    }
    public void saveFinishList(String finishList) {
        if(finishList.equals(this.finishList)) 
            return;
        this.finishList = finishList;
        saveField("finishList", finishList);
    }

    // 完成的引导组id，建议采用组id列表的序号按位存放，使用long值存储。该字段由客户端使用与解析
    public String getTriggerList() { return this.triggerList; }
    public void setTriggerList(String triggerList) {
        if(triggerList.equals(this.triggerList)) 
            return;
        this.triggerList = triggerList; 
    }
    public void saveTriggerList(String triggerList) {
        if(triggerList.equals(this.triggerList)) 
            return;
        this.triggerList = triggerList;
        saveField("triggerList", triggerList);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `groupId` = '").append(groupId).append("',");
        sBuilder.append(" `finishList` = '").append(finishList == null ? null : finishList.replace("'","''")).append("',");
        sBuilder.append(" `triggerList` = '").append(triggerList == null ? null : triggerList.replace("'","''")).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `clientguide` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家ID',"
                + "`groupId` int(11) NOT NULL DEFAULT '0' COMMENT '组id',"
                + "`finishList` varchar(2000) NOT NULL DEFAULT '' COMMENT '完成的引导组id，建议采用组id列表的序号按位存放，使用long值存储。该字段由客户端使用与解析',"
                + "`triggerList` varchar(2000) NOT NULL DEFAULT '' COMMENT '完成的引导组id，建议采用组id列表的序号按位存放，使用long值存储。该字段由客户端使用与解析',"
                + "UNIQUE INDEX `pid` (`pid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='新手引导数据存储表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
