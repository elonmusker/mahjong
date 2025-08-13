package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlayerBindingFamilyBO extends BaseBO {
	
    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家账号ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "type", comment = "状态 (1工会、会长、一级代理、2副会长、3普通玩家)")
    private int type;
    @DataBaseField(type = "varchar(50)", fieldname = "value", comment = "传入值")
    private String value;
    @DataBaseField(type = "int(11)", fieldname = "time", comment = "时间")
    private int time;

    public PlayerBindingFamilyBO() {
    	id = 0L;
    	pid = 0L;
    	type = 0;
    	value ="";
    	time = 0;
    }
    
    public PlayerBindingFamilyBO(ResultSet rs) throws Exception {
    	id = rs.getLong(1);
    	pid = rs.getLong(2);
    	type = rs.getInt(3);
    	value = rs.getString(4);
    	time = rs.getInt(5);
    }
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new PlayerBindingFamilyBO(rs));
    }


	@Override
	public String getItemsName() {
        return "`id`, `pid`, `type`, `value`, `time`";
	}

	@Override
	public String getTableName() {
        return "`playerBindingFamily`";
	}

	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(type).append("', ");
        strBuf.append("'").append(value).append("', ");
        strBuf.append("'").append(time).append("', ");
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
		// TODO Auto-generated method stub
		return getId();
	}

	@Override
	protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `type` = '").append(type).append("',");
        sBuilder.append(" `value` = '").append(value).append("',");
        sBuilder.append(" `time` = '").append(time).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}

	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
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

	
	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		if (this.value .equals( value))
			return;
		this.value = value;
	}

	public void saveValue(String value) {
		if (this.value.equals( value))
			return;
		this.value = value;
		saveField("value", value);
	}

	
	public int getTime() {
		return time;
	}

	public void setTime(int time) {
		if (this.time == time)
			return;
		this.time = time;
	}

	public void saveTime(int time) {
		if (this.time == time)
			return;
		this.time = time;
		saveField("time", time);
	}
	
	public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `playerBindingFamily` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家账号ID',"
                + "`type` int(11) NOT NULL DEFAULT '0' COMMENT '状态 (1工会、会长、一级代理、2副会长、3普通玩家)',"
                + "`value` varchar(50) NOT NULL DEFAULT '' COMMENT '传入值',"
                + "`time` int(11) NOT NULL DEFAULT '0' COMMENT '时间',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='公会绑定'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }

}
