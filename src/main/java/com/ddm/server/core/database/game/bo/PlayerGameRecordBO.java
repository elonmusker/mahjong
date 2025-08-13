package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 玩家游戏记录
 * @author Huaxing
 *
 */
public class PlayerGameRecordBO extends BaseBO {
	
    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "*所属玩家ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "lastLogin", comment = "最近一次登录时间")
    private int lastLogin;
    @DataBaseField(type = "int(11)", fieldname = "lastLogout", comment = "最近一次登出时间")
    private int lastLogout;
    @DataBaseField(type = "varchar(300)", fieldname = "gameList", comment = "游戏列表")
    private String gameList;
    @DataBaseField(type = "int(11)", fieldname = "lastLogout", comment = "记录时间")
    private int createTime;
    
    
    public PlayerGameRecordBO () {
        id = 0;
        pid = 0L;
        lastLogin = 0;
        lastLogout = 0;
        gameList = "";
        createTime = 0;
    }
    
    public PlayerGameRecordBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        lastLogin = rs.getInt(3);
        lastLogout = rs.getInt(4);
        gameList = rs.getString(5);
        createTime = rs.getInt(6);

    }

    
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
		// TODO Auto-generated method stub
        list.add(new PlayerGameRecordBO(rs));

	}

	@Override
	public String getItemsName() {
		// TODO Auto-generated method stub
        return "`id`, `pid`, `lastLogin`, `lastLogout`, `gameList`, `createTime`";
	}

	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`playerGameRecord`";
	}

	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(lastLogin).append("', ");
        strBuf.append("'").append(lastLogout).append("', ");
        strBuf.append("'").append(gameList).append("', ");
        strBuf.append("'").append(createTime).append("', ");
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
		return getPid();
	}

	@Override
	protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `lastLogin` = '").append(lastLogin).append("',");
        sBuilder.append(" `lastLogout` = '").append(lastLogout).append("',");
        sBuilder.append(" `gameList` = '").append(gameList).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}

	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
		// TODO Auto-generated method stub
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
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
        saveField("pid", pid);
	}

	public int getLastLogin() {
		return lastLogin;
	}

	public void setLastLogin(int lastLogin) {
        if(lastLogin==this.lastLogin) 
            return;
		this.lastLogin = lastLogin;
	}
	
	public void saveLastLogin(int lastLogin) {
        if(lastLogin==this.lastLogin) 
            return;
		this.lastLogin = lastLogin;
        saveField("lastLogin", lastLogin);
	}

	public int getLastLogout() {
		return lastLogout;
	}

	public void setLastLogout(int lastLogout) {
        if(lastLogout==this.lastLogout) 
            return;
		this.lastLogout = lastLogout;
	}
	
	public void saveLastLogout(int lastLogout) {
        if(lastLogout==this.lastLogout) 
            return;
		this.lastLogout = lastLogout;
		saveField("lastLogout", lastLogout);
	}

	public String getGameList() {
		return gameList;
	}

	public void setGameList(String gameList) {
        if(gameList.equals(this.gameList)) 
            return;
		this.gameList = gameList;
	}
	public void saveGameList(String gameList) {
        if(gameList.equals(this.gameList)) 
            return;
		this.gameList = gameList;
		saveField("gameList", gameList);
	}
	public int getCreateTime() {
		return createTime;
	}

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
	public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `playerGameRecord` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家ID',"
                + "`lastLogin` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次登录时间',"
                + "`lastLogout` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次登出时间',"
                + "`gameList` varchar(300) NOT NULL DEFAULT '' COMMENT '游戏列表',"
                + "`createTime` int(11) NOT NULL DEFAULT '0' COMMENT '记录时间',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='玩家游戏记录'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
	
}
