package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GameSetBO extends BaseBO{

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "roomID", comment = "房间ID")
    private long roomID;
    @DataBaseField(type = "int(11)", fieldname = "setID", comment = "局数ID")
    private int setID;
    @DataBaseField(type = "bigint(20)", size = 4, fieldname = "pos2pid", comment = "每个位置pid")
    private List<Long> pos2pid;
    @DataBaseField(type = "int(11)", size = 4, fieldname = "pointChg", comment = "积分改变")
    private List<Integer> pointChg;
    @DataBaseField(type = "int(11)", fieldname = "endTime", comment = "结束时间")
    private int endTime;
    @DataBaseField(type = "text", fieldname = "dataJsonRes", comment = "结果数据JSON")
    private String dataJsonRes;
    @DataBaseField(type = "int(11)", fieldname = "playBackCode", comment = "回放编码")
    private int playBackCode = 0;
    public GameSetBO() {
        id = 0;
        roomID = 0L;
        setID = 0;
        pos2pid = new ArrayList<>(4);
        for (int i = 0; i < 4; ++i) {
            pos2pid.add(0L);
        }
        pointChg = new ArrayList<>(4);
        for (int i = 0; i < 4; ++i) {
            pointChg.add(0);
        }
        endTime = 0;
        dataJsonRes = "";
        playBackCode = 0;
    }

    public GameSetBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        roomID = rs.getLong(2);
        setID = rs.getInt(3);
        pos2pid = new ArrayList<>(4);
        for (int i = 0; i < 4; ++i) {
            pos2pid.add(rs.getLong(i + 4));
        }
        pointChg = new ArrayList<>(4);
        for (int i = 0; i < 4; ++i) {
            pointChg.add(rs.getInt(i + 8));
        }
        endTime = rs.getInt(12);
        dataJsonRes = rs.getString(13);
        playBackCode = rs.getInt(14);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new GameSetBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `roomID`, `setID`, `pos2pid_0`, `pos2pid_1`, `pos2pid_2`, `pos2pid_3`, `pointChg_0`, `pointChg_1`, `pointChg_2`, `pointChg_3`, `endTime`, `dataJsonRes`,`playBackCode`";
    }

    @Override
    public String getTableName() {
        return "`gameSet`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(roomID).append("', ");
        strBuf.append("'").append(setID).append("', ");
        for (int i = 0; i < pos2pid.size(); ++i) {
            strBuf.append("'").append(pos2pid.get(i)).append("', ");
        }
        for (int i = 0; i < pointChg.size(); ++i) {
            strBuf.append("'").append(pointChg.get(i)).append("', ");
        }
        strBuf.append("'").append(endTime).append("', ");
        strBuf.append("'").append(dataJsonRes).append("', ");
        strBuf.append("'").append(playBackCode).append("', ");

        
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

    // 每个位置pid
    public int getPos2pidSize() { return this.pos2pid.size(); }
    public List<Long> getPos2pidAll() { return new ArrayList<>(pos2pid); }
    public void setPos2pidAll(long value) { for (int i = 0; i < this.pos2pid.size(); ++i) this.pos2pid.set(i, value); }
    public void savePos2pidAll(long value) { setPos2pidAll(value); saveAll(); }
    public long getPos2pid(int index) { return this.pos2pid.get(index); }
    public void setPos2pid(int index, long value) {
        if(value==this.pos2pid.get(index))
            return;
        this.pos2pid.set(index, value);
    }
    public void savePos2pid(int index, long value) {
        if(value==this.pos2pid.get(index))
            return;
        this.pos2pid.set(index, value);
        saveField("pos2pid_" + index, this.pos2pid.get(index));
    }

    // 积分改变
    public int getPointChgSize() { return this.pointChg.size(); }
    public List<Integer> getPointChgAll() { return new ArrayList<>(pointChg); }
    public void setPointChgAll(int value) { for (int i = 0; i < this.pointChg.size(); ++i) this.pointChg.set(i, value); }
    public void savePointChgAll(int value) { setPointChgAll(value); saveAll(); }
    public int getPointChg(int index) { return this.pointChg.get(index); }
    public void setPointChg(int index, int value) {
        if(value==this.pointChg.get(index))
            return;
        this.pointChg.set(index, value);
    }
    public void savePointChg(int index, int value) {
        if(value==this.pointChg.get(index))
            return;
        this.pointChg.set(index, value);
        saveField("pointChg_" + index, this.pointChg.get(index));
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



    public String getDataJsonRes() {
		return dataJsonRes;
	}

	public void setDataJsonRes(String dataJsonRes) {
		if (dataJsonRes.equals(this.dataJsonRes)) 
			return;
		this.dataJsonRes = dataJsonRes;
	}

	public void saveDataJsonRes(String dataJsonRes) {
		if (dataJsonRes .equals(this.dataJsonRes)) 
			return;
		this.dataJsonRes = dataJsonRes;
		saveField("dataJsonRes", dataJsonRes);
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
	
	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `roomID` = '").append(roomID).append("',");
        sBuilder.append(" `setID` = '").append(setID).append("',");
        for (int i = 0; i < pos2pid.size(); ++i) {
            sBuilder.append(" `pos2pid_").append(i).append("` = '").append(pos2pid.get(i)).append("',");
        }
        for (int i = 0; i < pointChg.size(); ++i) {
            sBuilder.append(" `pointChg_").append(i).append("` = '").append(pointChg.get(i)).append("',");
        }
        sBuilder.append(" `endTime` = '").append(endTime).append("',");
        
        sBuilder.append(" `dataJsonRes` = '").append(dataJsonRes).append("',");
        sBuilder.append(" `playBackCode` = '").append(playBackCode).append("',");
        
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `gameSet` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`roomID` bigint(20) NOT NULL DEFAULT '0' COMMENT '房间ID',"
                + "`setID` int(11) NOT NULL DEFAULT '0' COMMENT '局数ID',"
                + "`pos2pid_0` bigint(20) NOT NULL DEFAULT '0' COMMENT '每个位置pid',"
                + "`pos2pid_1` bigint(20) NOT NULL DEFAULT '0' COMMENT '每个位置pid',"
                + "`pos2pid_2` bigint(20) NOT NULL DEFAULT '0' COMMENT '每个位置pid',"
                + "`pos2pid_3` bigint(20) NOT NULL DEFAULT '0' COMMENT '每个位置pid',"
                + "`pointChg_0` int(11) NOT NULL DEFAULT '0' COMMENT '积分改变',"
                + "`pointChg_1` int(11) NOT NULL DEFAULT '0' COMMENT '积分改变',"
                + "`pointChg_2` int(11) NOT NULL DEFAULT '0' COMMENT '积分改变',"
                + "`pointChg_3` int(11) NOT NULL DEFAULT '0' COMMENT '积分改变',"
                + "`endTime` int(11) NOT NULL DEFAULT '0' COMMENT '结束时间',"
                + "`dataJsonRes`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '结果数据JSON' ,"
                + "`playBackCode` int(11) NOT NULL DEFAULT '0' COMMENT '回放编码',"
                + "PRIMARY KEY (`id`),"
                + "KEY `roomID` (`roomID`)"
                + ") COMMENT='一局游戏'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
