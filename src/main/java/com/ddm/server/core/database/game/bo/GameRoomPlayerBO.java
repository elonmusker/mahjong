package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 游戏房间玩家
 * @author Huaxing
 *
 */
public class GameRoomPlayerBO extends BaseBO{

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "roomID", comment = "房间ID")
    private long roomID;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家pid")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "pointChg", comment = "积分改变")
    private int pointChg;
    @DataBaseField(type = "int(4)", fieldname = "type", comment = "房间种类(1、麻将，2、扑克)")
    private int type;
    @DataBaseField(type = "int(11)", fieldname = "roomType", comment = "房间类型")
    private int roomType;
    public GameRoomPlayerBO() {
        id = 0;
        roomID = 0L;
        pid = 0L;
        pointChg = 0;
        type = 0;
        roomType = 0;
    }

    public GameRoomPlayerBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        roomID = rs.getLong(2);
        pid = rs.getLong(3);
        pointChg = rs.getInt(4);
        type = rs.getInt(5);
        roomType = rs.getInt(6);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new GameRoomPlayerBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `roomID`, `pid`, `pointChg`,`type`,`roomType`";
    }

    @Override
    public String getTableName() {
        return "`GameRoomPlayer`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(roomID).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(pointChg).append("', ");
        strBuf.append("'").append(type).append("', ");
        strBuf.append("'").append(roomType).append("', ");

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






	
	public long getPid() {
		return pid;
	}

	public void setPid(long pid) {
		if (pid == this.pid)
			return;
		this.pid = pid;
	}
	
	public void savePid(long pid) {
		if (pid == this.pid)
			return;
		this.pid = pid;
		saveField("pid", pid);
	}

	public int getPointChg() {
		return pointChg;
	}

	public void setPointChg(int pointChg) {
		if (pointChg == this.pointChg)
			return;
		this.pointChg = pointChg;
	}

	public void savePointChg(int pointChg) {
		if (pointChg == this.pointChg)
			return;
		this.pointChg = pointChg;
		saveField("pointChg", pointChg);
	}

	
	public int getType() {
		return type;
	}

	public void setType(int type) {
		if (this.type == type)
			return;
		this.type = type;
	}
	
	public void saveType(int type) {
		if (this.type == type)
			return;
		this.type = type;
		saveField("type", type);
	}
	
    public int getRoomType() {
		return roomType;
	}

	public void setRoomType(int roomType) {
		if (roomType == this.roomType)
			return;
		this.roomType = roomType;
	}
	
	public void saveRoomType(int roomType) {
		if (roomType == this.roomType)
			return;
		this.roomType = roomType;
		saveField("roomType", roomType);
	}

	
	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `roomID` = '").append(roomID).append("',");
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `pointChg` = '").append(pointChg).append("',");
        sBuilder.append(" `type` = '").append(type).append("',");
        sBuilder.append(" `roomType` = '").append(roomType).append("',");

        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `GameRoomPlayer` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`roomID` bigint(20) NOT NULL DEFAULT '0' COMMENT '房间ID',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家ID',"
                + "`pointChg` int(11) NOT NULL DEFAULT '0' COMMENT '积分改变',"
                + "`type` int(4) NOT NULL DEFAULT '0' COMMENT '房间种类(1、麻将，2、扑克)',"
                + "`roomType` int(11) NOT NULL DEFAULT '0' COMMENT '房间类型',"
                + "PRIMARY KEY (`id`),"
                + "KEY `roomID` (`roomID`) USING BTREE,"
                + "KEY `pid` (`pid`,`roomType`,`type`)"
                + ") COMMENT='游戏房间玩家'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
