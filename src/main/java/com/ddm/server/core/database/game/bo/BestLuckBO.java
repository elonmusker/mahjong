package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 每局手气最佳
 * @author Huaxing
 *
 */
public class BestLuckBO extends BaseBO {
	@DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "roomID", comment = "房间ID")
    private long roomID;
    @DataBaseField(type = "bigint(20)", fieldname = "familyID", comment = "工会ID")
    private long familyID;
    @DataBaseField(type ="int(11)",fieldname = "gameID", comment = "游戏类型")
    private int gameID;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "point", comment = "玩家积分")
    private int point;
    @DataBaseField(type = "timestamp", fieldname = "endTime", comment = "结束时间")
    private String endTime;
    public BestLuckBO() {
        id = 0;
        roomID = 0L;
        familyID = 0L;
        gameID = 0;
        pid = 0L;
        point = 0;
        endTime = "0000-00-00 00:00:00";
    }



	public BestLuckBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        roomID = rs.getLong(2);
        familyID = rs.getLong(3);
        gameID = rs.getInt(4);
        pid = rs.getLong(5);
        point = rs.getInt(6);
        endTime = rs.getString(7);
    }

    
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
		// TODO Auto-generated method stub
		list.add(new BestLuckBO(rs));
		
	}

	@Override
	public String getItemsName() {
		// TODO Auto-generated method stub
        return "`id`,`roomID`, `familyID`, `gameID`, `pid`,`point`,`endTime`";
	}

	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`bestluck`";
	}

	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(roomID).append("', ");
        strBuf.append("'").append(familyID).append("', ");
        strBuf.append("'").append(gameID).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(point).append("', ");        
        strBuf.append("'").append(endTime).append("', ");      
        strBuf.deleteCharAt(strBuf.length() - 2);
        return strBuf.toString();
	}

	@Override
	public void setId(long iID) {
		// TODO Auto-generated method stub
		id = iID;
	}

	@Override
	public long getId() {
		// TODO Auto-generated method stub
		return id;
	}

	@Override
	public long getAsynTaskTag() {
		// TODO Auto-generated method stub
		 return getId();
	}

	@Override
	protected String getUpdateKeyValue() {
		// TODO Auto-generated method stub
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `familyID` = '").append(familyID).append("',");
        sBuilder.append(" `roomID` = '").append(roomID).append("',");
        sBuilder.append(" `gameID` = '").append(gameID).append("',");
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `point` = '").append(point).append("',");
        sBuilder.append(" `endTime` = '").append(endTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}

	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
		// TODO Auto-generated method stub
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}

	
    public long getRoomID() {
		return roomID;
	}

	public void setRoomID(long roomID) {
		if (roomID == this.roomID)
			return;
		this.roomID = roomID;
	}
	
    public void saveRoomID(long roomID) {
        if(roomID==this.roomID) 
            return;
        this.roomID = roomID;
        saveField("roomID", roomID);
    }

	
    public long getFamilyID() {
		return familyID;
	}

	public void setFamilyID(long familyID) {
		if (familyID == this.familyID)
			return;
		this.familyID = familyID;
	}

	public void saveFamilyID(long familyID) {
		if (familyID == this.familyID)
			return;
		this.familyID = familyID;
		saveField("familyID",familyID);
	}
	
	public int getGameID() {
		return gameID;
	}

	public void setGameID(int gameID) {
		if (gameID == this.gameID)
			return;
		this.gameID = gameID;
	}

	public void saveGameID(int gameID) {
		if (gameID == this.gameID)
			return;
		this.gameID = gameID;
		saveField("gameID",gameID);

	}
	
	public long getPid() {
		return pid;
	}

	public void setPid(long pid) {
        if(pid==this.pid) 
            return;
        this.pid = pid; 
    }
	
	public void savePid(long pid) {
        if(pid==this.pid) 
            return;
        this.pid = pid; 
		saveField("pid",pid);

    }
    public int getPoint() {
		return point;
	}

	public void setPoint(int point) {
        if(point==this.point) 
            return;
		this.point = point;
	}
	
	public void savePoint(int point) {
        if(point==this.point) 
            return;
        this.point = point; 
		saveField("point",point);

    }
	
	public String getEndTime() {return endTime;}
	
	public void setEndTime(String endTime) {
		if (endTime.equals(this.endTime))
			return;
		this.endTime = endTime;
	}
    public void saveEndTime(String endTime) {
        if(endTime.equals(this.endTime)) 
            return;
        this.endTime = endTime;
        saveField("endTime", endTime);
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `bestluck` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`roomID` bigint(20) NOT NULL DEFAULT '0' COMMENT '房间ID',"
                + "`familyID` bigint(20) NOT NULL DEFAULT '0' COMMENT '工会ID',"
                + "`gameID` int(11) NOT NULL DEFAULT '0' COMMENT '游戏ID',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家ID',"
                + "`point` int(11) NOT NULL DEFAULT '0' COMMENT '玩家积分',"
                + "`endTime`  timestamp NOT NULL DEFAULT '0000-00-00 00:00:00' ON UPDATE CURRENT_TIMESTAMP COMMENT '结束时间',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='手气最佳表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
	
}
