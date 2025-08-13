package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 比赛场ID、开始时间、参赛人数、比赛获奖玩家id、名次、对应的奖品；
 * @author Administrator
 *
 */
public class ArenaAwardRecordBO extends BaseBO{

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "aid", comment = "比赛场ID")
    private long aid;
    @DataBaseField(type = "bigint(20)", fieldname = "round", comment = "比赛场轮数")
    private int round;
    @DataBaseField(type = "int(11)", fieldname = "startTime", comment = "开始时间")
    private int startTime;
    @DataBaseField(type = "int(11)", fieldname = "startTime", comment = "参与人数")
    private int number;
    @DataBaseField(type = "text", fieldname = "awardRecord", comment = "获奖记录")
    private String awardRecord;
    @DataBaseField(type = "int(11)", fieldname = "updateTime", comment = "更新时间")
    private int updateTime;


    public ArenaAwardRecordBO() {
        id = 0L;
        aid = 0L;
        round = 0;
        startTime = 0;
        number = 0;
        awardRecord = "";
        updateTime = 0;
    }

    public ArenaAwardRecordBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        aid = rs.getLong(2);
        round = rs.getInt(3);
        startTime = rs.getInt(4);
        number = rs.getInt(5);
        awardRecord = rs.getString(6);
        updateTime = rs.getInt(7);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ArenaPlayerBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `aid`, `round`, `startTime`, `number`, `awardRecord`, `updateTime`";
    }

    @Override
    public String getTableName() {
        return "`arena_award_record`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(aid).append("', ");
        strBuf.append("'").append(round).append("', ");
        strBuf.append("'").append(startTime).append("', ");
        strBuf.append("'").append(number).append("', ");
        strBuf.append("'").append(awardRecord == null ? null : awardRecord.replace("'","''")).append("', ");
        strBuf.append("'").append(updateTime).append("', ");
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


    
    

	public long getAid() {
		return aid;
	}

	public void setAid(long aid) {
		if (this.aid == aid)
			return;
		this.aid = aid;
	}

	public void saveAid(long aid) {
		if (this.aid == aid)
			return;
		this.aid = aid;
		saveField("aid", aid);
	}

	
	public int getStartTime() {
		return startTime;
	}

	public void setStartTime(int startTime) {
		if (this.startTime == startTime)
			return;
		this.startTime = startTime;
	}
	
	public void saveStartTime(int startTime) {
		if (this.startTime == startTime)
			return;
		this.startTime = startTime;
		saveField("startTime", startTime);
	}


	public int getNumber() {
		return number;
	}

	public void setNumber(int number) {
		if (this.number == number)
			return;
		this.number = number;
	}
	
	public void saveNumber(int number) {
		if (this.number == number)
			return;
		this.number = number;
		saveField("number", number);
	}

	

	public String getAwardRecord() {
		return awardRecord;
	}

	public void setAwardRecord(String awardRecord) {
		if (this.awardRecord.equals(awardRecord))
			return;
		this.awardRecord = awardRecord;
	}
	
	public void saveAwardRecord(String awardRecord) {
		if (this.awardRecord.equals(awardRecord))
			return;
		this.awardRecord = awardRecord;
		saveField("awardRecord", awardRecord);
	}


	public int getRound() {
		return round;
	}

	public void setRound(int round) {
		if (this.round == round)
			return;
		this.round = round;
	}
	
	public void saveRound(int round) {
		if (this.round == round)
			return;
		this.round = round;
		saveField("round", round);
	}

	/**
	 * 获取 更新时间
	 * @return
	 */
	public int getUpdateTime() {
		return updateTime;
	}
	/**
	 * 设置 更新时间
	 * @param updateTime
	 */
	public void setUpdateTime(int updateTime) {
		if (this.updateTime == updateTime)
			return;
		this.updateTime = updateTime;
	}
	
	/**
	 * 保存 更新时间
	 * @param updateTime
	 */
	public void saveUpdateTime(int updateTime) {
		if (this.updateTime == updateTime)
			return;
		this.updateTime = updateTime;
		saveField("updateTime", updateTime);
	}

	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `aid` = '").append(aid).append("',");
        sBuilder.append(" `round` = '").append(round).append("',");
        sBuilder.append(" `startTime` = '").append(startTime).append("',");
        sBuilder.append(" `number` = '").append(number).append("',");
        sBuilder.append(" `awardRecord` = '").append(awardRecord == null ? null : awardRecord.replace("'","''")).append("',");
        sBuilder.append(" `updateTime` = '").append(updateTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `arena_award_record` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`aid` bigint(20) NOT NULL DEFAULT '0' COMMENT '竞技场ID',"
                + "`round` int(11) NOT NULL DEFAULT '0' COMMENT '比赛场轮数',"
                + "`startTime` int(11) NOT NULL DEFAULT '0' COMMENT '开始时间',"
                + "`number` int(11) NOT NULL DEFAULT '0' COMMENT '参与人数',"
                + "`awardRecord`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '获奖记录' ,"
                + "`updateTime` int(11) NOT NULL DEFAULT '0' COMMENT '更新时间',"
                + "PRIMARY KEY (`id`)"            
                + ") COMMENT='参赛玩家'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
