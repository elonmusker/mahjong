package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 竞技场
 * 参赛玩家
 * @author Huaxing
 *
 */
public class ArenaPlayerBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "aid", comment = "竞技场ID")
    private long aid;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "round", comment = "赛场轮数")
    private int round;
    @DataBaseField(type = "int(11)", fieldname = "updateTime", comment = "更新时间")
    private int updateTime;


    public ArenaPlayerBO() {
        id = 0L;
        aid = 0L;
        pid = 0L;
        round = 0;
        updateTime = 0;

    }

    public ArenaPlayerBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        aid = rs.getLong(2);
        pid = rs.getLong(3);
        round = rs.getInt(4);
        updateTime = rs.getInt(5);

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
        return "`id`, `aid`, `pid`, `round`, `updateTime`";
    }

    @Override
    public String getTableName() {
        return "`arena_player`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(aid).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(round).append("', ");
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



    /**
     * 获取 竞技场ID
     * @return
     */
    public long getAid() {
		return aid;
	}

    /**
     * 设置 竞技场ID
     * @param aid
     */
	public void setAid(long aid) {
		if (this.aid == aid)
			return;
		this.aid = aid;
	}
	
	/**
	 * 保存 竞技场ID
	 * @param aid
	 */
	public void saveAid(long aid) {
		if (this.aid == aid)
			return;
		this.aid = aid;
		saveField("aid", aid);
	}

	/**
	 * 获取 用户ID
	 * @return
	 */
	public long getPid() {
		return pid;
	}
	
	/**
	 * 设置 用户ID
	 * @param pid
	 */
	public void setPid(long pid) {
		if (this.pid == pid)
			return;
		this.pid = pid;
	}

	/**
	 * 保存 用户ID
	 * @param pid
	 */
	public void savePid(long pid) {
		if (this.pid == pid)
			return;
		this.pid = pid;
		saveField("pid", pid);
	}

	/**
	 * 获取 赛场轮数
	 * @return
	 */
	public int getRound() {
		return round;
	}
	
	/**
	 * 设置 赛场轮数
	 * @param point
	 */
	public void setRound(int round) {
		if (this.round == round)
			return;
		this.round = round;
	}
	
	/**
	 * 保存 赛场轮数
	 * @param point
	 */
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
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `round` = '").append(round).append("',");
        sBuilder.append(" `updateTime` = '").append(updateTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `arena_player` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`aid` bigint(20) NOT NULL DEFAULT '0' COMMENT '竞技场ID',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家ID',"
                + "`round` int(11) NOT NULL DEFAULT '0' COMMENT '赛场轮数',"
                + "`updateTime` int(11) NOT NULL DEFAULT '0' COMMENT '更新时间',"
                + "PRIMARY KEY (`id`),"
                + "KEY `aid` (`aid`,`round`),"
                + "KEY `pid` (`pid`)"
                + ") COMMENT='参赛玩家'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
