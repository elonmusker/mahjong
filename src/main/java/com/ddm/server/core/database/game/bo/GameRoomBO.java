package com.ddm.server.core.database.game.bo;

import BaseTask.AsynTask.AsyncCallBackTaskBase;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/*
 * 游戏房间记录
 * */
public class GameRoomBO extends BaseBO {
    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "ownner", comment = "房主")
    private long ownner;
    @DataBaseField(type = "bigint(20)", size = 4, fieldname = "pos2pid", comment = "每个位置pid")
    private List<Long> pos2pid;
    @DataBaseField(type = "int(11)", size = 4, fieldname = "finalPoint", comment = "最终积分结算")
    private List<Integer> finalPoint;
    @DataBaseField(type = "int(11)", size = 4, fieldname = "huCnt", comment = "胡牌次数")
    private List<Integer> huCnt;
    @DataBaseField(type = "int(11)", fieldname = "createTime", comment = "创建时间")
    private int createTime;
    @DataBaseField(type = "int(11)", fieldname = "endTime", comment = "结束时间")
    private int endTime;
    @DataBaseField(type = "int(11)", fieldname = "setCount", comment = "局数")
    private int setCount;
    @DataBaseField(type = "int(11)", fieldname = "roomType", comment = "房间类型")
    private int roomType;
    @DataBaseField(type = "int(11)", fieldname = "gameType", comment = "游戏类型")
    private int gameType;
    @DataBaseField(type = "int(4)",fieldname = "playerNum",comment = "参与人数")
    private int playerNum;
    @DataBaseField(type = "text", fieldname = "dataJsonCfg", comment = "配置数据JSON")
    private String dataJsonCfg;
    @DataBaseField(type = "text", fieldname = "dataJsonRes", comment = "结果数据JSON")
    private String dataJsonRes;
    @DataBaseField(type = "varchar(25)", fieldname = "roomKey", comment = "房间号")
    private String roomKey;
    @DataBaseField(type = "int(4)", fieldname = "type", comment = "房间种类(1、麻将，2、扑克)")
    private int type;
    @DataBaseField(type = "text", fieldname = "playerList", comment = "用户列表JSON")
    private String playerList;
    @DataBaseField(type = "bigint(20)", fieldname = "clubID", comment = "俱乐部ID")
    private long clubID;
    @DataBaseField(type = "int(11)", fieldname = "createType", comment = "房间创建类型(0：正常,1：代开)")
    private int createType;
    
    
    
    public GameRoomBO() {
        id = 0;
        ownner = 0L;
        pos2pid = new ArrayList<>(4);
        for (int i = 0; i < 4; ++i) {
            pos2pid.add(0L);
        }
        finalPoint = new ArrayList<>(4);
        for (int i = 0; i < 4; ++i) {
            finalPoint.add(0);
        }

        huCnt = new ArrayList<>(4);
        for (int i = 0; i < 4; ++i) {
            huCnt.add(0);
        }
        createTime = 0;
        endTime = 0;
        setCount = 0;
        roomType = 0;
        gameType = -1;
        playerNum = 0;
        dataJsonCfg = "";
        dataJsonRes = "";
        roomKey = "";
        type = 0;
        playerList = "";
        clubID = 0;
        createType = 0;
    }

    public GameRoomBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        ownner = rs.getLong(2);
        pos2pid = new ArrayList<>(4);
        for (int i = 0; i < 4; ++i) {
            pos2pid.add(rs.getLong(i + 3));
        }
        finalPoint = new ArrayList<>(4);
        for (int i = 0; i < 4; ++i) {
            finalPoint.add(rs.getInt(i + 7));
        }
        huCnt = new ArrayList<>(4);
        for (int i = 0; i < 4; ++i) {
            huCnt.add(rs.getInt(i + 11));
        }
        createTime = rs.getInt(15);
        endTime = rs.getInt(16);

        setCount = rs.getInt(17);
        roomType = rs.getInt(18);
        gameType = rs.getInt(19);
        
        playerNum = rs.getInt(20);
        
        dataJsonCfg = rs.getString(21);
        dataJsonRes = rs.getString(22);
        roomKey = rs.getString(23);
        type = rs.getInt(24);
        playerList = rs.getString(25);
        clubID = rs.getInt(26);
        createType = rs.getInt(27);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new GameRoomBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `ownner`, `pos2pid_0`, `pos2pid_1`, `pos2pid_2`, `pos2pid_3`,"
        		+ " `finalPoint_0`, `finalPoint_1`, `finalPoint_2`, `finalPoint_3`, "
        		+ "`huCnt_0`, `huCnt_1`, `huCnt_2`, `huCnt_3`, `createTime`, `endTime`, "
        		+ "`setCount`,`roomType`,`gameType`,`playerNum`, `dataJsonCfg`,`dataJsonRes`,"
        		+ "`roomKey`,`type`,`playerList`,`clubID`,`createType`";
    }

    @Override
    public String getTableName() {
        return "`gameRoom`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(ownner).append("', ");
        for (int i = 0; i < pos2pid.size(); ++i) {
            strBuf.append("'").append(pos2pid.get(i)).append("', ");
        }
        for (int i = 0; i < finalPoint.size(); ++i) {
            strBuf.append("'").append(finalPoint.get(i)).append("', ");
        }
        for (int i = 0; i < huCnt.size(); ++i) {
            strBuf.append("'").append(huCnt.get(i)).append("', ");
        }
        strBuf.append("'").append(createTime).append("', ");
        strBuf.append("'").append(endTime).append("', ");
        strBuf.append("'").append(setCount).append("', ");
        
        strBuf.append("'").append(roomType).append("', ");
        strBuf.append("'").append(gameType).append("', ");
        
        strBuf.append("'").append(playerNum).append("', ");

        strBuf.append("'").append(dataJsonCfg).append("', ");
        strBuf.append("'").append(dataJsonRes).append("', ");
        strBuf.append("'").append(roomKey).append("', ");
        strBuf.append("'").append(type).append("', ");
        strBuf.append("'").append(playerList).append("', ");
        strBuf.append("'").append(clubID).append("', ");
        strBuf.append("'").append(createType).append("', ");        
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

    // 房主
    public long getOwnner() { return this.ownner; }
    public void setOwnner(long ownner) {
        if(ownner==this.ownner) 
            return;
        this.ownner = ownner; 
    }
    public void saveOwnner(long ownner) {
        if(ownner==this.ownner) 
            return;
        this.ownner = ownner;
        saveField("ownner", ownner);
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

    // 最终积分结算
    public int getFinalPointSize() { return this.finalPoint.size(); }
    public List<Integer> getFinalPointAll() { return new ArrayList<>(finalPoint); }
    public void setFinalPointAll(int value) { for (int i = 0; i < this.finalPoint.size(); ++i) this.finalPoint.set(i, value); }
    public void saveFinalPointAll(int value) { setFinalPointAll(value); saveAll(); }
    public int getFinalPoint(int index) { return this.finalPoint.get(index); }
    public void setFinalPoint(int index, int value) {
        if(value==this.finalPoint.get(index))
            return;
        this.finalPoint.set(index, value);
    }
    public void saveFinalPoint(int index, int value) {
        if(value==this.finalPoint.get(index))
            return;
        this.finalPoint.set(index, value);
        saveField("finalPoint_" + index, this.finalPoint.get(index));
    }



    // 胡牌次数
    public int getHuCntSize() { return this.huCnt.size(); }
    public List<Integer> getHuCntAll() { return new ArrayList<>(huCnt); }
    public void setHuCntAll(int value) { for (int i = 0; i < this.huCnt.size(); ++i) this.huCnt.set(i, value); }
    public void saveHuCntAll(int value) { setHuCntAll(value); saveAll(); }
    public int getHuCnt(int index) { return this.huCnt.get(index); }
    public void setHuCnt(int index, int value) {
        if(value==this.huCnt.get(index))
            return;
        this.huCnt.set(index, value);
    }
    public void saveHuCnt(int index, int value) {
        if(value==this.huCnt.get(index))
            return;
        this.huCnt.set(index, value);
        saveField("huCnt_" + index, this.huCnt.get(index));
    }

    // 创建时间
    public int getCreateTime() { return this.createTime; }
    public void setCreateTime(int createTime) {
        if(createTime==this.createTime) 
            return;
        this.createTime = createTime; 
    }
    public void saveCreateTime(int createTime) {
        if(createTime==this.createTime) 
            return;
        this.createTime = createTime;
        saveField("createTime", createTime);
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


    // 局数
    public int getSetCount() { return this.setCount; }
    public void setSetCount(int setCount) {
        if(setCount==this.setCount) 
            return;
        this.setCount = setCount; 
    }
    public void saveSetCount(int setCount) {
        if(setCount==this.setCount) 
            return;
        this.setCount = setCount;
        saveField("setCount", setCount);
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

	public int getGameType() {
		return gameType;
	}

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
	
	
	
	
	
	
	public int getPlayerNum() {
		return playerNum;
	}

	public void setPlayerNum(int playerNum) {
		if (playerNum == this.playerNum)
			return;
		this.playerNum = playerNum;
	}

	public void savePlayerNum(int playerNum) {
		if (playerNum == this.playerNum)
			return;
		this.playerNum = playerNum;
		saveField("playerNum", playerNum);
	}
	
	public String getDataJsonCfg() {
		return dataJsonCfg;
	}

	public void setDataJsonCfg(String dataJsonCfg) {
		if (dataJsonCfg .equals(this.dataJsonCfg))
			return;
		this.dataJsonCfg = dataJsonCfg;
	}
	
	public void saveDataJsonCfg(String dataJsonCfg) {
		if (dataJsonCfg.equals(this.dataJsonCfg))
			return;
		this.dataJsonCfg = dataJsonCfg;
		saveField("dataJsonCfg", dataJsonCfg);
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
		if (dataJsonRes.equals(this.dataJsonRes)) 
			return;
		this.dataJsonRes = dataJsonRes;
		saveField("dataJsonRes", dataJsonRes);
	}
	



    public String getRoomKey() {
		return roomKey;
	}

	public void setRoomKey(String roomKey) {
		if (this.roomKey .equals(roomKey))
			return;
		this.roomKey = roomKey;
	}
	
	public void saveRoomKey(String roomKey) {
		if (this.roomKey.equals(roomKey))
			return;
		this.roomKey = roomKey;
		saveField("roomKey", roomKey);
	}

	
	
	
	
	public int getType() {
		return type;
	}

	public void setType(int type) {
		if (this.type == type)
			return;
		this.type = type;
	}
	
//	public void saveType(int type) {
//		if (this.type == type)
//			return;
//		this.type = type;
//		saveField("type", type);
//	}
	
	
	
	

	public String getPlayerList() {
		return playerList;
	}

	public void setPlayerList(String playerList) {
		if (this.playerList.equals( playerList))
			return;
		this.playerList = playerList;
	}
	
	public void savePlayerList(String playerList) {
		if (this.playerList.equals(playerList))
			return;
		this.playerList = playerList;
		saveField("playerList", playerList);
	}

	

	public int getCreateType() {
		return createType;
	}

	public void setCreateType(int createType) {
		if (this.createType == createType)
			return;
		this.createType = createType;
	}
	
	public void saveCreateType(int createType) {
		if (this.createType == createType)
			return;
		this.createType = createType;
		saveField("createType", createType);
	}


	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `ownner` = '").append(ownner).append("',");
        for (int i = 0; i < pos2pid.size(); ++i) {
            sBuilder.append(" `pos2pid_").append(i).append("` = '").append(pos2pid.get(i)).append("',");
        }
        for (int i = 0; i < finalPoint.size(); ++i) {
            sBuilder.append(" `finalPoint_").append(i).append("` = '").append(finalPoint.get(i)).append("',");
        }

        for (int i = 0; i < huCnt.size(); ++i) {
            sBuilder.append(" `huCnt_").append(i).append("` = '").append(huCnt.get(i)).append("',");
        }
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.append(" `endTime` = '").append(endTime).append("',");
        sBuilder.append(" `setCount` = '").append(setCount).append("',");
        
        sBuilder.append(" `roomType` = '").append(roomType).append("',");
        sBuilder.append(" `gameType` = '").append(gameType).append("',");
        
        
        sBuilder.append(" `playerNum` = '").append(playerNum).append("',");

        sBuilder.append(" `dataJsonCfg` = '").append(dataJsonCfg).append("',");
        sBuilder.append(" `dataJsonRes` = '").append(dataJsonRes).append("',");
        sBuilder.append(" `roomKey` = '").append(roomKey).append("',");
        sBuilder.append(" `type` = '").append(type).append("',");
        sBuilder.append(" `playerList` = '").append(playerList).append("',");
        sBuilder.append(" `clubID` = '").append(clubID).append("',");
        sBuilder.append(" `createType` = '").append(createType).append("',");


        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `gameRoom` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`ownner` bigint(20) NOT NULL DEFAULT '0' COMMENT '房主',"
                + "`pos2pid_0` bigint(20) NOT NULL DEFAULT '0' COMMENT '每个位置pid',"
                + "`pos2pid_1` bigint(20) NOT NULL DEFAULT '0' COMMENT '每个位置pid',"
                + "`pos2pid_2` bigint(20) NOT NULL DEFAULT '0' COMMENT '每个位置pid',"
                + "`pos2pid_3` bigint(20) NOT NULL DEFAULT '0' COMMENT '每个位置pid',"
                + "`finalPoint_0` int(11) NOT NULL DEFAULT '0' COMMENT '最终积分结算',"
                + "`finalPoint_1` int(11) NOT NULL DEFAULT '0' COMMENT '最终积分结算',"
                + "`finalPoint_2` int(11) NOT NULL DEFAULT '0' COMMENT '最终积分结算',"
                + "`finalPoint_3` int(11) NOT NULL DEFAULT '0' COMMENT '最终积分结算',"
                + "`huCnt_0` int(11) NOT NULL DEFAULT '0' COMMENT '胡牌次数',"
                + "`huCnt_1` int(11) NOT NULL DEFAULT '0' COMMENT '胡牌次数',"
                + "`huCnt_2` int(11) NOT NULL DEFAULT '0' COMMENT '胡牌次数',"
                + "`huCnt_3` int(11) NOT NULL DEFAULT '0' COMMENT '胡牌次数',"
                + "`createTime` int(11) NOT NULL DEFAULT '0' COMMENT '创建时间',"
                + "`endTime` int(11) NOT NULL DEFAULT '0' COMMENT '结束时间',"
                + "`setCount` int(11) NOT NULL DEFAULT '0' COMMENT '局数',"
                
                + "`roomType` int(11) NOT NULL DEFAULT '0' COMMENT '房间类型',"
                + "`gameType` int(11) NOT NULL DEFAULT '-1' COMMENT '游戏类型',"
                + "`playerNum` int(4) NOT NULL DEFAULT '0' COMMENT '参与人数',"

                //+ "`dataJsonCfg` varchar(255) NOT NULL DEFAULT '' COMMENT '配置数据JSON',"
                + "`dataJsonCfg`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '配置数据JSON' ,"
                + "`dataJsonRes`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '结果数据JSON' ,"
                + "`roomKey` varchar(25) NOT NULL DEFAULT '' COMMENT '房间号',"
                + "`type` int(4) NOT NULL DEFAULT '0' COMMENT '房间种类(1、麻将，2、扑克)',"
                + "`playerList`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '玩家列表JSON' ,"
                + "`clubID` bigint(20) NOT NULL DEFAULT '0' COMMENT '俱乐部ID',"
                + "`createType` int(11) NOT NULL DEFAULT '0' COMMENT '房间创建类型(0：正常,1：代开)',"
                
                + "PRIMARY KEY (`id`) ,"
                + "INDEX `gameType` (`gameType`) USING BTREE "
                + ") COMMENT='游戏房间'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
    
    @Override
    public void del() {
        super.del();		
		BM.getBM(GameSetBO.class).delAll("roomID", id,new AsyncCallBackTaskBase<Integer>() {
			@Override
			public void runError() {
				CommLogD.error("异步清除 GameSetBO 数据失败 Time：{} ",CommTime.nowSecond());
			}
			@Override
			public void runSuc(Integer arg0) {
				CommLogD.info("异步清除 GameSetBO 数据，记录数 ：Integer : {},Time : {} ",arg0,CommTime.nowSecond());

			}
		});
		
		BM.getBM(GameRoomPlayerBO.class).delAll("roomID", id,new AsyncCallBackTaskBase<Integer>() {
			@Override
			public void runError() {
				CommLogD.error("异步清除 GameRoomPlayerBO 数据失败 Time：{} ",CommTime.nowSecond());
			}
			@Override
			public void runSuc(Integer arg0) {
				CommLogD.info("异步清除 GameRoomPlayerBO 数据，记录数 ：Integer : {},Time : {} ",arg0,CommTime.nowSecond());

			}
		});
    }

	/**
	 * @return clubID
	 */
	public long getClubID() {
		return clubID;
	}

	/**
	 * @param clubID 要设置的 clubID
	 */
	public void setClubID(long clubID) {
		this.clubID = clubID;
	}
}
