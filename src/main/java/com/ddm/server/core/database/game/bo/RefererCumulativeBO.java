package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 推广累计表
 * @author Huaxing
 *
 */
public class RefererCumulativeBO extends BaseBO {
	
    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "用户ID")
    private long pid;
    @DataBaseField(type = "int(4)", fieldname = "receiveType", comment = "领取类型(1,2)")
    private int receiveType;
    @DataBaseField(type = "int(11)", fieldname = "receiveCardNum", comment = "领取卡数")
    private int receiveCardNum;
    @DataBaseField(type = "int(11)", fieldname = "createTime", comment = "时间")
    private int createTime;
    @DataBaseField(type = "int(11)", fieldname = "playerNum", comment = "累计人数")
    private int playerNum;
    
	public RefererCumulativeBO () {
    	id = 0L;
    	pid = 0L;
    	receiveType = 0;
    	receiveCardNum = 0;
    	createTime = 0;
    	playerNum = 0;
	}
    
	public RefererCumulativeBO(ResultSet rs) throws Exception {
    	id = rs.getLong(1);
    	pid = rs.getLong(2);
    	receiveType = rs.getInt(3);
    	receiveCardNum = rs.getInt(4);
    	createTime = rs.getInt(5);
    	playerNum = rs.getInt(6);
	}

    
	public long getPid() {
		return pid;
	}

	public void setPid(long pid) {
		if (this.pid == pid)
			return;
		this.pid = pid;
	}
	
	public void savePid(long pid) {
		if (this.pid == pid)
			return;
		this.pid = pid;
		saveField("pid", pid);
	}

	public int getReceiveType() {
		return receiveType;
	}

	public void setReceiveType(int receiveType) {
		if (this.receiveType == receiveType)
			return;
		this.receiveType = receiveType;
	}

	public void saveReceiveType(int receiveType) {
		if (this.receiveType == receiveType)
			return;
		this.receiveType = receiveType;
		saveField("receiveType", receiveType);
	}
	
	public int getReceiveCardNum() {
		return receiveCardNum;
	}

	public void setReceiveCardNum(int receiveCardNum) {
		if (this.receiveCardNum == receiveCardNum)
			return;
		this.receiveCardNum = receiveCardNum;
	}

	public void saveReceiveCardNum(int receiveCardNum) {
		if (this.receiveCardNum == receiveCardNum)
			return;
		this.receiveCardNum = receiveCardNum;
		saveField("receiveCardNum", receiveCardNum);
	}
	
	public int getCreateTime() {
		return createTime;
	}

	public void setCreateTime(int createTime) {
		if (this.createTime == createTime)
			return;
		this.createTime = createTime;
	}

	public void saveCreateTime(int createTime) {
		if (this.createTime == createTime)
			return;
		this.createTime = createTime;
		saveField("createTime", createTime);
	}
	
	
	
	public int getPlayerNum() {
		return playerNum;
	}

	public void setPlayerNum(int playerNum) {
		if (this.playerNum == playerNum)
			return;
		this.playerNum = playerNum;
	}

	public void savePlayerNum(int playerNum) {
		if (this.playerNum == playerNum)
			return;
		this.playerNum = playerNum;
		saveField("playerNum", playerNum);

	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new RefererCumulativeBO(rs));
	}

	@Override
	public String getItemsName() {
		return "`id`, `pid`, `receiveType`, `receiveCardNum`, `createTime`, `playerNum`";

	}

	@Override
	public String getTableName() {
		return "`refererCumulative`";

	}

	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(receiveType).append("', ");
        strBuf.append("'").append(receiveCardNum).append("', ");
        strBuf.append("'").append(createTime).append("', ");
        strBuf.append("'").append(playerNum).append("', ");

        strBuf.deleteCharAt(strBuf.length() - 2);
        return strBuf.toString();
	}

	@Override
	public void setId(long iID) {
		id = iID;
	}

	@Override
	public long getId() {
		return id;
	}

	@Override
	public long getAsynTaskTag() {
		return 0;
	}

	@Override
	protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `receiveType` = '").append(receiveType).append("',");
        sBuilder.append(" `receiveCardNum` = '").append(receiveCardNum).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.append(" `playerNum` = '").append(playerNum).append("',");
        
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}

	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}
	
    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `refererCumulative` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '用户ID',"
                + "`receiveType` int(4) NOT NULL DEFAULT '0' COMMENT '领取类型(1,2)',"
                + "`receiveCardNum` int(11) NOT NULL DEFAULT '0' COMMENT '领取卡数',"
                + "`createTime` int(11) NOT NULL DEFAULT '0' COMMENT '时间',"
                + "`playerNum` int(11) NOT NULL DEFAULT '0' COMMENT '累计人数',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='推广累计表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
	
}
