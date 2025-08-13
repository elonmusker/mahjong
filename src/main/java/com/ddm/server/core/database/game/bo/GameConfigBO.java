package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 游戏配置
 * @author Huaxing
 *
 */
public class GameConfigBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "int(11)", fieldname = "gameType", comment = "游戏类型")
    private int gameType;
    @DataBaseField(type = "int(11)", fieldname = "roomCard", comment = "房卡")
    private int roomCard;
    @DataBaseField(type = "int(11)", fieldname = "minTime", comment = "时间")
    private int minTime;

    public GameConfigBO() {
        id = 0;
        gameType = 0;
        roomCard = 0;
        minTime = 0;
    }

    public GameConfigBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        gameType = rs.getInt(2);
        roomCard = rs.getInt(3);
        minTime = rs.getInt(4);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new GameConfigBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `gameType`, `roomCard`, `minTime`";
    }

    @Override
    public String getTableName() {
        return "`gameConfig`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(gameType).append("', ");
        strBuf.append("'").append(roomCard).append("', ");
        strBuf.append("'").append(minTime).append("', ");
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
	 

	public int getRoomCard() {
		return roomCard;
	}

	public void setRoomCard(int roomCard) {
		if (this.roomCard == roomCard)
			return;
		this.roomCard = roomCard;
	}

	public void saveRoomCard(int roomCard) {
		if (this.roomCard == roomCard)
			return;
		this.roomCard = roomCard;
		saveField("roomCard", roomCard);
	}

	
	public int getRoomTime() {
		return minTime;
	}

	public void setRoomTime(int roomTime) {
		if (this.minTime == roomTime)
			return;
		this.minTime = roomTime;
	}

	public void saveRoomTime(int roomTime) {
		if (this.minTime == roomTime)
			return;
		this.minTime = roomTime;
		saveField("minTime", roomTime);
	}

	
	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `gameType` = '").append(gameType).append("',");
        sBuilder.append(" `roomCard` = '").append(roomCard).append("',");
        sBuilder.append(" `minTime` = '").append(minTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `gameConfig` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`gameType` int(11) NOT NULL DEFAULT '0' COMMENT '游戏类型',"
                + "`roomCard` int(11) NOT NULL DEFAULT '0' COMMENT '房卡',"
                + "`minTime` int(11) NOT NULL DEFAULT '0' COMMENT '时间',"
                + "KEY `gameType` (`gameType`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='游戏配置'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
