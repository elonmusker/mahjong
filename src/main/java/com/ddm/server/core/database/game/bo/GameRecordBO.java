package com.ddm.server.core.database.game.bo;

import com.ddm.common.proto.c2s.cclass.Room_RecordPosEnd;
import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 游戏记录
 * @author Huaxing
 *
 */
public class GameRecordBO extends BaseBO {

	@DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "roomID", comment = "房间ID")
    private long roomID;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "setID", comment = "局数")
    private int setID;
    @DataBaseField(type = "int(11)", fieldname = "gameType", comment = "游戏类型")
    private int gameType;
    @DataBaseField(type = "text", fieldname = "gameJson", comment = "游戏JSON")
    private String gameJson;
    @DataBaseField(type = "int(11)", fieldname = "point", comment = "积分")
    private int point;
    @DataBaseField(type = "timestamp", fieldname = "endTime", comment = "结束时间")
    private String endTime;

    public GameRecordBO() {
        id = 0;
        roomID = 0L;
        pid = 0L;
        setID = 0;
        gameType = -1;
        gameJson = "";
        point = 0;
        endTime = "0000-00-00 00:00:00";
    }

    public GameRecordBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        roomID = rs.getLong(2);
        pid = rs.getLong(3);
        setID = rs.getInt(4);
        gameType = rs.getInt(5);
        gameJson = rs.getString(6);
        point = rs.getInt(7);
        endTime = rs.getString(8);
        
    }
    
    @SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
		// TODO Auto-generated method stub
		list.add(new GameRecordBO(rs));
	}

	@Override
	public String getItemsName() {
		// TODO Auto-generated method stub
        return "`id`, `roomID`, `pid`, `setID`,`gameType`,`gameJson`,`point`,`endTime`";
	}

	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`gamerecord`";
	}

	@Override
	public String getItemsValue() {
		// TODO Auto-generated method stub
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(roomID).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(setID).append("', ");
        strBuf.append("'").append(gameType).append("', ");
        strBuf.append("'").append(gameJson).append("', ");
        strBuf.append("'").append(point).append("', ");
        strBuf.append("'").append(endTime).append("', ");
        strBuf.deleteCharAt(strBuf.length() - 2);
        return strBuf.toString();	}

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
        sBuilder.append(" `roomID` = '").append(roomID).append("',");
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `setID` = '").append(setID).append("',");  
        sBuilder.append(" `gameType` = '").append(gameType).append("',");
        sBuilder.append(" `gameJson` = '").append(gameJson).append("',");
        sBuilder.append(" `point` = '").append(point).append("',");
        sBuilder.append(" `endTime` = '").append(endTime).append("',");        
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();	}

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
	
	
	public long getPid() {
		return pid;
	}

	public void setPid(long pid) {
		if(pid == this.pid)
			return;
		this.pid = pid;
	}

    public void savePid(long pid) {
        if(pid==this.pid) 
            return;
        this.pid = pid;
        saveField("pid", pid);
    }
	
	public int getSetID() {
		return setID;
	}

	public void setSetID(int setID) {
		if (setID == this.setID)
			return;
		this.setID = setID;
	}
    public void saveSetID(int setID) {
        if(setID==this.setID) 
            return;
        this.setID = setID;
        saveField("setID", setID);
    }

    public void setRoomRecordPosEnd (Room_RecordPosEnd ret) {
    	setPid(ret.pid);
    	setSetID(ret.setID);
    	setRoomID(ret.roomID);
    	setGameType(ret.gameType);
    	setGameJson(ret.gameJson);
    	setPoint(ret.point);
    	setEndTime(ret.setEnd);
    }
	
	

	
    public int getGameType() {return this.gameType;}
    public void setGameType(int gameType) {
    	if (gameType == this.gameType)
    		return;
    	this.gameType = gameType;
    }
    public void saveGameType(int gameType) {
    	if (gameType == this.gameType) 
    		return;
    	this.gameType = gameType;
    	saveField("gameType", gameType);
    }
	
	public String getGameJson() {
		return gameJson;
	}

	public void setGameJson(String gameJson) {
		this.gameJson = gameJson;
	}
	
    public void saveGameJson(String gameJson) {
    	if (gameJson .equals(this.gameJson)) 
    		return;
    	this.gameJson = gameJson;
    	saveField("gameJson", gameJson);
    }

	public int getPoint() {return point;	}

	public void setPoint(int point) {
		if (point == this.point)
			return;
		this.point = point;
	}

    public void savePoint(int point) {
        if(point==this.point) 
            return;
        this.point = point;
        saveField("point", point);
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
        String sql = "CREATE TABLE IF NOT EXISTS `gamerecord` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`roomID` bigint(20) NOT NULL DEFAULT '0' COMMENT '房间ID',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '用户ID',"
                + "`setID` int(11) NOT NULL DEFAULT '0' COMMENT '局数id',"
                + "`gameType` int(11) NOT NULL DEFAULT '-1' COMMENT '游戏类型',"
                + "`gameJson` text COMMENT '游戏Json',"
                + "`point` int(11) NOT NULL DEFAULT '0' COMMENT '获得积分',"
                + "`endTime`  timestamp NOT NULL DEFAULT '0000-00-00 00:00:00' ON UPDATE CURRENT_TIMESTAMP COMMENT '结束时间',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='游戏记录'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }

}
