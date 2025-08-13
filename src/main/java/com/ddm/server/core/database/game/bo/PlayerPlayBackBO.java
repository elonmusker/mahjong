package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 玩家游戏记录回放
 * @author Huaxing
 *
 */
public class PlayerPlayBackBO extends BaseBO{
	
    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "roomID", comment = "房间ID")
    private long roomID;
    @DataBaseField(type = "int(11)", fieldname = "setID", comment = "局数ID")
    private int setID;
    @DataBaseField(type = "int(11)", fieldname = "endTime", comment = "结束时间")
    private int endTime;
    @DataBaseField(type = "mediumtext", fieldname = "playBackRes", comment = "回放数据JSON")
    private Object playBackRes;
    @DataBaseField(type = "int(4)", fieldname = "dPos", comment = "庄家位置")
    private int dPos;
    @DataBaseField(type = "text", fieldname = "playerList", comment = "用户列表JSON")
    private String playerList;
    @DataBaseField(type = "int(11)", fieldname = "playBackCode", comment = "回放编码")
    private int playBackCode = 0;
   
    @DataBaseField(type = "int(11)", fieldname = "setCount", comment = "房间总局数")
    private int setCount = 0;
    @DataBaseField(type = "varchar(25)", fieldname = "roomKey", comment = "房间号")
    private String roomKey ="";
    
    @DataBaseField(type = "int(4)", fieldname = "gameType", comment = "游戏类型")
    private int gameType = -1;
    
    public PlayerPlayBackBO() {
        id = 0L;
        roomID = 0L;
        setID = 0;
        endTime = 0;
        playBackRes = "";
        dPos = -1;
        playerList = "";
        playBackCode = 0;
        setCount = 0;
        roomKey ="";
        gameType = -1;
    }

    public PlayerPlayBackBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        roomID = rs.getLong(2);
        setID = rs.getInt(3);
        endTime = rs.getInt(4);
        playBackRes = rs.getObject(5);
        dPos = rs.getInt(6);
        playerList = rs.getString(7);
        playBackCode = rs.getInt(8);
        setCount = rs.getInt(9);
        roomKey = rs.getString(10);
        gameType = rs.getInt(11);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new PlayerPlayBackBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `roomID`, `setID`, `endTime`, `playBackRes`,`dPos`,`playerList`,`playBackCode`,`setCount`,`roomKey`,`gameType`";
    }

    @Override
    public String getTableName() {
        return "`PlayerPlayBack`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(roomID).append("', ");
        strBuf.append("'").append(setID).append("', ");
        strBuf.append("'").append(endTime).append("', ");
        strBuf.append("'").append(playBackRes).append("', ");
        strBuf.append("'").append(dPos).append("', ");
        strBuf.append("'").append(playerList).append("', ");
        strBuf.append("'").append(playBackCode).append("', ");

        strBuf.append("'").append(setCount).append("', ");
        strBuf.append("'").append(roomKey).append("', ");
    
        strBuf.append("'").append(gameType).append("', ");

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

    // 房间ID
    public long getRoomID() { return this.roomID; }
    public void setRoomID(long roomID) {
        if(roomID==this.roomID) 
            return;
        this.roomID = roomID; 
    }
    public void saveRoomID(long roomID) {
        if(roomID==this.roomID) 
            return;
        this.roomID = roomID;
        saveField("roomID", roomID);
    }

    // 局数ID
    public int getSetID() { return this.setID; }
    public void setSetID(int setID) {
        if(setID==this.setID) 
            return;
        this.setID = setID; 
    }
    public void saveSetID(int setID) {
        if(setID==this.setID) 
            return;
        this.setID = setID;
        saveField("setID", setID);
    }



    // 结束时间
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


	public Object getPlayBackRes() {
		return playBackRes;
	}

	public void setPlayBackRes(StringBuilder playBackRes) {
		if (this.playBackRes == playBackRes)
			return;
		this.playBackRes = playBackRes;
	}
	
	public void savePlayBackRes(StringBuilder playBackRes) {
		if (this.playBackRes == playBackRes)
			return;
		this.playBackRes = playBackRes;
		saveField("playBackRes", playBackRes);
	}
	
	
	
	
	public int getdPos() {
		return dPos;
	}

	public void setdPos(int dPos) {
		if (this.dPos == dPos)
			return;
		this.dPos = dPos;
	}
	
	public void savedPos(int dPos) {
		if (this.dPos == dPos)
			return;
		this.dPos = dPos;
		saveField("dPos", dPos);
	}

	public String getPlayerList() {
		return playerList;
	}

	public void setPlayerList(String playerList) {
		if (this.playerList.equals( playerList))
			return;
		this.playerList = playerList;
	}
	
	public void savePlayerList(String playerList) {
		if (this.playerList.equals( playerList))
			return;
		this.playerList = playerList;
		saveField("playerList", playerList);
	}

	public int getPlayBackCode() {
		return playBackCode;
	}

	public void setPlayBackCode(int playBackCode) {
		if (this.playBackCode == playBackCode)
			return;
		this.playBackCode = playBackCode;
	}

	public void savePlayBackCode(int playBackCode) {
		if (this.playBackCode == playBackCode)
			return;
		this.playBackCode = playBackCode;
		saveField("playBackCode", playBackCode);
	}
	
	
	
	
	
	public int getSetCount() {
		return setCount;
	}

	public void setSetCount(int setCount) {
		if (this.setCount == setCount) 
			return;
		this.setCount = setCount;
	}

	public void saveSetCount(int setCount) {
		if (this.setCount == setCount) 
			return;
		this.setCount = setCount;
		saveField("setCount", setCount);
	}
	
	public String getRoomKey() {
		return roomKey;
	}

	public void setRoomKey(String roomKey) {
		if (this.roomKey.equals( roomKey))
			return;
		this.roomKey = roomKey;
	}

	public void saveRoomKey(String roomKey) {
		if (this.roomKey.equals( roomKey))
			return;
		this.roomKey = roomKey;
		saveField("roomKey", roomKey);
	}
	
	
	
	
	public int getGameType() {
		return gameType;
	}

	public void setGameType(int gameType) {
		if (this.gameType == gameType)
			return;
		this.gameType = gameType;
	}
	
	public void saveGameType(int gameType) {
		if (this.gameType == gameType)
			return;
		this.gameType = gameType;
		saveField("gameType", gameType);
	}
	

	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `roomID` = '").append(roomID).append("',");
        sBuilder.append(" `setID` = '").append(setID).append("',");
        sBuilder.append(" `endTime` = '").append(endTime).append("',");
        sBuilder.append(" `playBackRes` = '").append(playBackRes).append("',");
        sBuilder.append(" `dPos` = '").append(dPos).append("',");
        sBuilder.append(" `playerList` = '").append(playerList).append("',");
        sBuilder.append(" `playBackCode` = '").append(playBackCode).append("',");

        sBuilder.append(" `setCount` = '").append(setCount).append("',");
        sBuilder.append(" `roomKey` = '").append(roomKey).append("',");

        sBuilder.append(" `gameType` = '").append(gameType).append("',");


        
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `PlayerPlayBack` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`roomID` bigint(20) NOT NULL DEFAULT '0' COMMENT '房间ID',"
                + "`setID` int(11) NOT NULL DEFAULT '0' COMMENT '局数ID',"
                + "`endTime` int(11) NOT NULL DEFAULT '0' COMMENT '结束时间',"
                + "`playBackRes`  mediumtext CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '回放数据JSON' ,"
                + "`dPos` int(4) NOT NULL DEFAULT '-1' COMMENT '庄家位置',"
                + "`playerList`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '玩家列表JSON' ,"
                + "`playBackCode` int(11) NOT NULL DEFAULT '0' COMMENT '回放编码',"
                
                + "`setCount` int(11) NOT NULL DEFAULT '0' COMMENT '房间总局数',"
                + "`roomKey` varchar(25) NOT NULL DEFAULT '' COMMENT '房间号',"
                
                + "`gameType` int(4) NOT NULL DEFAULT '-1' COMMENT '游戏类型',"

                
                + "PRIMARY KEY (`id`),"
                + "INDEX `playBackCode` (`playBackCode`) USING BTREE"
        		+ ") COMMENT='玩家游戏记录回放'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);

        return sql;
    }


}
