package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *  用户签到表
 * @author Huaxing
 *
 */
public class PlayerSignBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "角色ID")
    private long pid;
    @DataBaseField(type = "int(5)", fieldname = "signCount", comment = "签到统计")
    private int signCount = 0;
    @DataBaseField(type = "int(11)", fieldname = "signTime", comment = "签到时间")
    private int signTime = 0;
    @DataBaseField(type = "int(11)", fieldname = "rewardTime", comment = "领取时间")
    private int rewardTime = 0;
    @DataBaseField(type = "int(2)", fieldname = "rewardState", comment = "领取状态")
    private int rewardState = 1;
    @DataBaseField(type = "int(11)", fieldname = "createTime", comment = "创建时间")
    private int createTime = 0;
    public PlayerSignBO() {
        id = 0;
        pid = 0L;
        signCount = 0;
        signTime = 0;
        rewardTime = 0;
        rewardState = 0;
        createTime = 0;
    }

    public PlayerSignBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        signCount = rs.getInt(3);
        signTime = rs.getInt(4);
        rewardTime = rs.getInt(5);
        rewardState = rs.getInt(6);
        createTime = rs.getInt(7);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new PlayerSignBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getPid();
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `signCount`, `signTime`, `rewardTime`, `rewardState`, `createTime`";
    }

    @Override
    public String getTableName() {
        return "`playerSign`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(signCount).append("', ");
        strBuf.append("'").append(signTime).append("', ");
        strBuf.append("'").append(rewardTime).append("', ");
        strBuf.append("'").append(rewardState).append("', ");
        strBuf.append("'").append(createTime).append("', ");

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

    // 角色ID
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






    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `signCount` = '").append(signCount).append("',");
        sBuilder.append(" `signTime` = '").append(signTime).append("',");
        sBuilder.append(" `rewardTime` = '").append(rewardTime).append("',");
        sBuilder.append(" `rewardState` = '").append(rewardState).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }
    
    
    

    public int getSignCount() {
		return signCount;
	}

	public void setSignCount(int signCount) {
		if (this.signCount == signCount)
			return;
		this.signCount = signCount;
	}

	public void saveSignCount(int signCount) {
		if (this.signCount == signCount)
			return;
		this.signCount = signCount;
		saveField("signCount", signCount);

	}

	
	public int getSignTime() {
		return signTime;
	}

	public void setSignTime(int signTime) {
		if (this.signTime == signTime)
			return;
		this.signTime = signTime;
	}

	public void saveSignTime(int signTime) {
		if (this.signTime == signTime)
			return;
		this.signTime = signTime;
		saveField("signTime", signTime);
	}

	
	public int getRewardTime() {
		return rewardTime;
	}

	public void setRewardTime(int rewardTime) {
		if (this.rewardTime == rewardTime)
			return;
		this.rewardTime = rewardTime;
	}

	public void saveRewardTime(int rewardTime) {
		if (this.rewardTime == rewardTime)
			return;
		this.rewardTime = rewardTime;
		saveField("rewardTime", rewardTime);
	}
	
	public int getRewardState() {
		return rewardState;
	}

	public void setRewardState(int rewardState) {
		if (this.rewardState == rewardState)
			return;
		this.rewardState = rewardState;
	}
	
	public void saveRewardState(int rewardState) {
		if (this.rewardState == rewardState)
			return;
		this.rewardState = rewardState;
		saveField("rewardState", rewardState);

	}
	

	public int getCreateTime() {
		return createTime;
	}

	public void setCreateTime(int createTime) {
		if (this.createTime == createTime)
			return;
		this.createTime = createTime;
	}
	
	public void saveCreateTime(int createTime) {
		if (this.createTime == createTime)
			return;
		this.createTime = createTime;
		saveField("createTime", createTime);
	}

	

	public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `playerSign` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '角色ID',"
                + "`signCount` int(5) NOT NULL DEFAULT '0' COMMENT '签到统计',"
                + "`signTime` int(11) NOT NULL DEFAULT '0' COMMENT '签到时间',"
                + "`rewardTime` int(11) NOT NULL DEFAULT '0' COMMENT '领取时间',"
                + "`rewardState` int(2) NOT NULL DEFAULT '0' COMMENT '领取状态',"
                + "`createTime` int(11) NOT NULL DEFAULT '0' COMMENT '创建时间',"
                + "UNIQUE INDEX `pid` (`pid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='用户签到表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
