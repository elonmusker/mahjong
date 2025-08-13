package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 推广分享表
 * @author Huaxing
 *
 */
public class RefererShareBO extends BaseBO {
	
    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "用户ID")
    private long pid;
    @DataBaseField(type = "int(4)", fieldname = "type", comment = "类型")
    private int type;
    @DataBaseField(type = "int(11)", fieldname = "receiveCardNum", comment = "领取卡数")
    private int receiveCardNum;
    @DataBaseField(type = "int(11)", fieldname = "createTime", comment = "时间")
    private int createTime;
//	用户ID 类型 领取卡数 时间
    
    
    
    

    public RefererShareBO() {
    	id = 0L;
    	pid = 0L;
    	type = 0;
    	receiveCardNum = 0;
    	createTime = 0;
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
	
	public RefererShareBO(ResultSet rs) throws Exception {
    	id = rs.getLong(1);
    	pid = rs.getLong(2);
    	type = rs.getInt(3);
    	receiveCardNum = rs.getInt(4);
    	createTime = rs.getInt(5);
	}
    
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new RefererShareBO(rs));
	}

	@Override
	public String getItemsName() {
		return "`id`, `pid`, `type`, `receiveCardNum`, `createTime`";
	}

	@Override
	public String getTableName() {
		return "`refererShare`";

	}

	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(type).append("', ");
        strBuf.append("'").append(receiveCardNum).append("', ");
        strBuf.append("'").append(createTime).append("', ");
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
        sBuilder.append(" `type` = '").append(type).append("',");
        sBuilder.append(" `receiveCardNum` = '").append(receiveCardNum).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}

	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}
	
    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `refererShare` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '用户ID',"
                + "`type` int(4) NOT NULL DEFAULT '0' COMMENT '类型',"
                + "`receiveCardNum` int(11) NOT NULL DEFAULT '0' COMMENT '领取卡数',"
                + "`createTime` int(11) NOT NULL DEFAULT '0' COMMENT '时间',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='推广分享表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }

}
