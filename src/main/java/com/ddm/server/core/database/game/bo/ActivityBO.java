package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ActivityBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "varchar(500)", fieldname = "activity", comment = "活动类型")
    private String activity;
    @DataBaseField(type = "tinyint(1)", fieldname = "isActive", comment = "是否启用")
    private boolean isActive;
    @DataBaseField(type = "varchar(500)", fieldname = "lastStatus", comment = "上次检测的时候的状态")
    private String lastStatus;
    @DataBaseField(type = "bigint(20)", fieldname = "phpId", comment = "PHP后台对应的id")
    private long phpId;
    @DataBaseField(type = "int(11)", fieldname = "beginTime", comment = "活动开启时间")
    private int beginTime;
    @DataBaseField(type = "int(11)", fieldname = "endTime", comment = "活动结束时间-可能客户端还需要显示")
    private int endTime;
    @DataBaseField(type = "int(11)", fieldname = "closeTime", comment = "活动关闭时间-活动彻底关闭，客户端不再显示")
    private int closeTime;
    @DataBaseField(type = "text(500)", fieldname = "json", comment = "活动具体配置")
    private String json;
    @DataBaseField(type = "int(11)", fieldname = "joinIn", comment = "活动参与人数")
    private int joinIn;
    @DataBaseField(type = "bigint(20)", fieldname = "winnerPid", comment = "活动赢家pid")
    private long winnerPid;
    @DataBaseField(type = "int(11)", size = 2, fieldname = "extInt", comment = "活动int型扩展字段信息")
    private List<Integer> extInt;
    @DataBaseField(type = "varchar(500)", size = 2, fieldname = "extStr", comment = "活动string型扩展字段信息")
    private List<String> extStr;

    public ActivityBO() {
        id = 0;
        activity = "";
        isActive = false;
        lastStatus = "";
        phpId = 0L;
        beginTime = 0;
        endTime = 0;
        closeTime = 0;
        json = "";
        joinIn = 0;
        winnerPid = 0L;
        extInt = new ArrayList<>(2);
        for (int i = 0; i < 2; ++i) {
            extInt.add(0);
        }
        extStr = new ArrayList<>(2);
        for (int i = 0; i < 2; ++i) {
            extStr.add("");
        }
    }

    public ActivityBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        activity = rs.getString(2);
        isActive = rs.getBoolean(3);
        lastStatus = rs.getString(4);
        phpId = rs.getLong(5);
        beginTime = rs.getInt(6);
        endTime = rs.getInt(7);
        closeTime = rs.getInt(8);
        json = rs.getString(9);
        joinIn = rs.getInt(10);
        winnerPid = rs.getLong(11);
        extInt = new ArrayList<>(2);
        for (int i = 0; i < 2; ++i) {
            extInt.add(rs.getInt(i + 12));
        }
        extStr = new ArrayList<>(2);
        for (int i = 0; i < 2; ++i) {
            extStr.add(rs.getString(i + 14));
        }
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ActivityBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `activity`, `isActive`, `lastStatus`, `phpId`, `beginTime`, `endTime`, `closeTime`, `json`, `joinIn`, `winnerPid`, `extInt_0`, `extInt_1`, `extStr_0`, `extStr_1`";
    }

    @Override
    public String getTableName() {
        return "`activity`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(activity == null ? null : activity.replace("'","''")).append("', ");
        strBuf.append("'").append(isActive ? 1 : 0).append("', ");
        strBuf.append("'").append(lastStatus == null ? null : lastStatus.replace("'","''")).append("', ");
        strBuf.append("'").append(phpId).append("', ");
        strBuf.append("'").append(beginTime).append("', ");
        strBuf.append("'").append(endTime).append("', ");
        strBuf.append("'").append(closeTime).append("', ");
        strBuf.append("'").append(json == null ? null : json.replace("'","''")).append("', ");
        strBuf.append("'").append(joinIn).append("', ");
        strBuf.append("'").append(winnerPid).append("', ");
        for (int i = 0; i < extInt.size(); ++i) {
            strBuf.append("'").append(extInt.get(i)).append("', ");
        }
        for (int i = 0; i < extStr.size(); ++i) {
            strBuf.append("'").append(extStr.get(i) == null ? null : extStr.get(i).replace("'","''")).append("', ");
        }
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

    // 活动类型
    public String getActivity() { return this.activity; }
    public void setActivity(String activity) {
        if(activity.equals(this.activity)) 
            return;
        this.activity = activity; 
    }
    public void saveActivity(String activity) {
        if(activity.equals(this.activity)) 
            return;
        this.activity = activity;
        saveField("activity", activity);
    }

    // 是否启用
    public boolean getIsActive() { return this.isActive; }
    public void setIsActive(boolean isActive) {
        if(isActive==this.isActive) 
            return;
        this.isActive = isActive; 
    }
    public void saveIsActive(boolean isActive) {
        if(isActive==this.isActive) 
            return;
        this.isActive = isActive;
        saveField("isActive", isActive ? 1 : 0);
    }

    // 上次检测的时候的状态
    public String getLastStatus() { return this.lastStatus; }
    public void setLastStatus(String lastStatus) {
        if(lastStatus.equals(this.lastStatus)) 
            return;
        this.lastStatus = lastStatus; 
    }
    public void saveLastStatus(String lastStatus) {
        if(lastStatus.equals(this.lastStatus)) 
            return;
        this.lastStatus = lastStatus;
        saveField("lastStatus", lastStatus);
    }

    // PHP后台对应的id
    public long getPhpId() { return this.phpId; }
    public void setPhpId(long phpId) {
        if(phpId==this.phpId) 
            return;
        this.phpId = phpId; 
    }
    public void savePhpId(long phpId) {
        if(phpId==this.phpId) 
            return;
        this.phpId = phpId;
        saveField("phpId", phpId);
    }

    // 活动开启时间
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

    // 活动结束时间-可能客户端还需要显示
    public int getEndTime() { return this.endTime; }
    public void setEndTime(int endTime) {
        if(endTime==this.endTime) 
            return;
        this.endTime = endTime; 
    }
    public void saveEndTime(int endTime) {
        if(endTime==this.endTime) 
            return;
        this.endTime = endTime;
        saveField("endTime", endTime);
    }

    // 活动关闭时间-活动彻底关闭，客户端不再显示
    public int getCloseTime() { return this.closeTime; }
    public void setCloseTime(int closeTime) {
        if(closeTime==this.closeTime) 
            return;
        this.closeTime = closeTime; 
    }
    public void saveCloseTime(int closeTime) {
        if(closeTime==this.closeTime) 
            return;
        this.closeTime = closeTime;
        saveField("closeTime", closeTime);
    }

    // 活动具体配置
    public String getJson() { return this.json; }
    public void setJson(String json) {
        if(json.equals(this.json)) 
            return;
        this.json = json; 
    }
    public void saveJson(String json) {
        if(json.equals(this.json)) 
            return;
        this.json = json;
        saveField("json", json);
    }

    // 活动参与人数
    public int getJoinIn() { return this.joinIn; }
    public void setJoinIn(int joinIn) {
        if(joinIn==this.joinIn) 
            return;
        this.joinIn = joinIn; 
    }
    public void saveJoinIn(int joinIn) {
        if(joinIn==this.joinIn) 
            return;
        this.joinIn = joinIn;
        saveField("joinIn", joinIn);
    }

    // 活动赢家pid
    public long getWinnerPid() { return this.winnerPid; }
    public void setWinnerPid(long winnerPid) {
        if(winnerPid==this.winnerPid) 
            return;
        this.winnerPid = winnerPid; 
    }
    public void saveWinnerPid(long winnerPid) {
        if(winnerPid==this.winnerPid) 
            return;
        this.winnerPid = winnerPid;
        saveField("winnerPid", winnerPid);
    }

    // 活动int型扩展字段信息
    public int getExtIntSize() { return this.extInt.size(); }
    public List<Integer> getExtIntAll() { return new ArrayList<>(extInt); }
    public void setExtIntAll(int value) { for (int i = 0; i < this.extInt.size(); ++i) this.extInt.set(i, value); }
    public void saveExtIntAll(int value) { setExtIntAll(value); saveAll(); }
    public int getExtInt(int index) { return this.extInt.get(index); }
    public void setExtInt(int index, int value) {
        if(value==this.extInt.get(index))
            return;
        this.extInt.set(index, value);
    }
    public void saveExtInt(int index, int value) {
        if(value==this.extInt.get(index))
            return;
        this.extInt.set(index, value);
        saveField("extInt_" + index, this.extInt.get(index));
    }

    // 活动string型扩展字段信息
    public int getExtStrSize() { return this.extStr.size(); }
    public List<String> getExtStrAll() { return new ArrayList<>(extStr); }
    public void setExtStrAll(String value) { for (int i = 0; i < this.extStr.size(); ++i) this.extStr.set(i, value); }
    public void saveExtStrAll(String value) { setExtStrAll(value); saveAll(); }
    public String getExtStr(int index) { return this.extStr.get(index); }
    public void setExtStr(int index, String value) {
        if(value.equals(this.extStr.get(index)))
            return;
        this.extStr.set(index, value);
    }
    public void saveExtStr(int index, String value) {
        if(value.equals(this.extStr.get(index)))
            return;
        this.extStr.set(index, value);
        saveField("extStr_" + index, this.extStr.get(index));
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `activity` = '").append(activity == null ? null : activity.replace("'","''")).append("',");
        sBuilder.append(" `isActive` = '").append(isActive ? 1 : 0).append("',");
        sBuilder.append(" `lastStatus` = '").append(lastStatus == null ? null : lastStatus.replace("'","''")).append("',");
        sBuilder.append(" `phpId` = '").append(phpId).append("',");
        sBuilder.append(" `beginTime` = '").append(beginTime).append("',");
        sBuilder.append(" `endTime` = '").append(endTime).append("',");
        sBuilder.append(" `closeTime` = '").append(closeTime).append("',");
        sBuilder.append(" `json` = '").append(json == null ? null : json.replace("'","''")).append("',");
        sBuilder.append(" `joinIn` = '").append(joinIn).append("',");
        sBuilder.append(" `winnerPid` = '").append(winnerPid).append("',");
        for (int i = 0; i < extInt.size(); ++i) {
            sBuilder.append(" `extInt_").append(i).append("` = '").append(extInt.get(i)).append("',");
        }
        for (int i = 0; i < extStr.size(); ++i) {
            sBuilder.append(" `extStr_").append(i).append("` = '").append(extStr == null ? null : extStr.get(i).replace("'","''")).append("',");
        }
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `activity` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`activity` varchar(500) NOT NULL DEFAULT '' COMMENT '活动类型',"
                + "`isActive` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否启用',"
                + "`lastStatus` varchar(500) NOT NULL DEFAULT '' COMMENT '上次检测的时候的状态',"
                + "`phpId` bigint(20) NOT NULL DEFAULT '0' COMMENT 'PHP后台对应的id',"
                + "`beginTime` int(11) NOT NULL DEFAULT '0' COMMENT '活动开启时间',"
                + "`endTime` int(11) NOT NULL DEFAULT '0' COMMENT '活动结束时间-可能客户端还需要显示',"
                + "`closeTime` int(11) NOT NULL DEFAULT '0' COMMENT '活动关闭时间-活动彻底关闭，客户端不再显示',"
                + "`json` text NULL COMMENT '活动具体配置',"
                + "`joinIn` int(11) NOT NULL DEFAULT '0' COMMENT '活动参与人数',"
                + "`winnerPid` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动赢家pid',"
                + "`extInt_0` int(11) NOT NULL DEFAULT '0' COMMENT '活动int型扩展字段信息',"
                + "`extInt_1` int(11) NOT NULL DEFAULT '0' COMMENT '活动int型扩展字段信息',"
                + "`extStr_0` varchar(500) NOT NULL DEFAULT '' COMMENT '活动string型扩展字段信息',"
                + "`extStr_1` varchar(500) NOT NULL DEFAULT '' COMMENT '活动string型扩展字段信息',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='活动信息表，记录每个活动基本信息'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
