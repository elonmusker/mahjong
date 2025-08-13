package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 比赛场-红包奖励记录
 * @author Administrator
 *
 */
public class RedBagRecordBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "所属玩家pid")
    private long pid;
    @DataBaseField(type = "bigint(20)", fieldname = "ascription_id", comment = "归属id")
    private long ascription_id;
    @DataBaseField(type = "int(11)", fieldname = "state", comment = "未领取[0],红包超时[1],领取成功[2]")
    private int state;
    @DataBaseField(type = "bigint(20)", fieldname = "order_number", comment = "订单号")
    private long order_number;
    @DataBaseField(type = "int(11)", fieldname = "money", comment = "金额(单位：分)")
    private int money;
    @DataBaseField(type = "int(11)", fieldname = "update_time", comment = "更新时间(秒级时间戳)")
    private int update_time;
    @DataBaseField(type = "int(11)", fieldname = "create_time", comment = "创建时间(秒级时间戳)")
    private int create_time;
    @DataBaseField(type = "int(4)", fieldname = "ascription_type", comment = "归属类型(1:比赛场,.....)")
    private int ascription_type;
    @DataBaseField(type = "varchar(255)", fieldname = "wishing", comment = "红包祝福语")
    private String wishing;
    @DataBaseField(type = "varchar(255)", fieldname = "act_name", comment = "活动名称")
    private String act_name;
    @DataBaseField(type = "varchar(255)", fieldname = "send_name ", comment = "商户名称")
    private String send_name;

    public RedBagRecordBO() {
        id = 0;
        pid = 0L;
        ascription_id = 0L;
        state = 0;
        order_number = 0L;
        money =0;
        update_time = 0;
        create_time = 0;
        ascription_type = 0;
        wishing="";
        act_name="";
        send_name="";
    }

    public RedBagRecordBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        ascription_id = rs.getLong(3);
        state = rs.getInt(4);
        order_number = rs.getLong(5);
        money = rs.getInt(6);
        update_time = rs.getInt(7);
        create_time = rs.getInt(8);
        ascription_type = rs.getInt(9);
        wishing = rs.getString(10);
        act_name = rs.getString(11);
        send_name = rs.getString(12);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new RedBagRecordBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getPid();
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `ascription_id`, `state`, `order_number`, `money`, `update_time`, `create_time`, `ascription_type`, `wishing`, `act_name`, `send_name`";
    }

    @Override
    public String getTableName() {
        return "`red_bag_record`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(ascription_id).append("', ");
        strBuf.append("'").append(state).append("', ");
        strBuf.append("'").append(order_number).append("', ");
        strBuf.append("'").append(money).append("', ");
        strBuf.append("'").append(update_time).append("', ");
        strBuf.append("'").append(create_time).append("', ");
        strBuf.append("'").append(ascription_type).append("', ");
        strBuf.append("'").append(wishing).append("', ");
        strBuf.append("'").append(act_name).append("', ");
        strBuf.append("'").append(send_name).append("', ");        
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

    // 所属玩家pid
    public long getPid() { return this.pid; }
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

    // 归属ID
    public long getascription_id() {
		return ascription_id;
	}
	public void setascription_id(long ascription_id) {
		if (this.ascription_id == ascription_id)
			return;
		this.ascription_id = ascription_id;
	}
	public void saveascription_id(long ascription_id) {
		if (this.ascription_id == ascription_id)
			return;
		this.ascription_id = ascription_id;
		saveField("ascription_id", ascription_id);
	}

	//  状态类型
	public int getState() {
		return state;
	}
	public void setState(int state) {
		if (this.state == state)
			return;
		this.state = state;
	}
	public void saveState(int state) {
		if (this.state == state)
			return;
		this.state = state;
		saveField("state", state);
	}

	// 订单ID
	public long getorder_number() {
		return order_number;
	}
	public void setorder_number(long order_number) {
		if (this.order_number == order_number)
			return;
		this.order_number = order_number;
	}
	public void saveorder_number(long order_number) {
		if (this.order_number == order_number)
			return;
		this.order_number = order_number;
		saveField("order_number", order_number);
	}
	
	// 金额
	public int getMoney() {
		return money;
	}
	public void setMoney(int money) {
		if (this.money == money)
			return;
		this.money = money;
	}
	public void saveMoney(int money) {
		if (this.money == money)
			return;
		this.money = money;
		saveField("money", money);
	}

	// 更新时间
	public int getupdate_time() {
		return this.update_time;
	}
	public void setupdate_time(int update_time) {
		if(this.update_time == update_time)
			return;
		this.update_time = update_time;
	}
	
	
	// 创建时间
	public int getcreate_time() {
		return create_time;
	}
	public void setcreate_time(int create_time) {
		if(this.create_time == create_time)
			return;
		this.create_time = create_time;
	}
	public void savecreate_time(int create_time) {
		if(this.create_time == create_time)
			return;
		this.create_time = create_time;
		saveField("create_time", create_time);
	}
	
	// 归属类型
	public int getascription_type() {
		return ascription_type;
	}
	public void setascription_type(int ascription_type) {
		if (this.ascription_type == ascription_type)
			return;
		this.ascription_type = ascription_type;
	}
	public void saveascription_type(int ascription_type) {
		if (this.ascription_type == ascription_type)
			return;
		this.ascription_type = ascription_type;
		saveField("ascription_type", ascription_type);
	}

	// 红包祝福语
	public String getWishing() {
		return wishing;
	}
	public void setWishing(String wishing) {
		if (this.wishing.equals(wishing))
			return;
		this.wishing = wishing;
	}	
	public void saveWishing(String wishing) {
		if (this.wishing.equals(wishing))
			return;
		this.wishing = wishing;
		saveField("wishing", wishing);
	}

	// 活动名称
	public String getact_name() {
		return act_name;
	}
	public void setact_name(String act_name) {
		if (this.act_name.equals(act_name))
			return;
		this.act_name = act_name;
	}
	public void saveact_name(String act_name) {
		if (this.act_name.equals(act_name))
			return;
		this.act_name = act_name;
		saveField("act_name", act_name);
	}

	// 商户名称
	public String getsend_name() {
		return send_name;
	}
	public void setsend_name(String send_name) {
		if (this.send_name.equals(send_name))
			return;
		this.send_name = send_name;
	}
	public void savesend_name(String send_name) {
		if (this.send_name.equals(send_name))
			return;
		this.send_name = send_name;
		saveField("send_name", send_name);
	}


	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `state` = '").append(state).append("',");
        sBuilder.append(" `update_time` = '").append(update_time).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }
    
    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `red_bag_record` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '所属玩家pid',"
                + "`ascription_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '归属Id',"
                + "`state` int(11) NOT NULL DEFAULT '0' COMMENT '未领取[0],红包超时[1],领取成功[2]',"
                + "`order_number` bigint(20) NOT NULL DEFAULT '0' COMMENT '订单号',"
                + "`money` int(11) NOT NULL DEFAULT '0' COMMENT '金额(单位：分)',"
                + "`update_time` int(11) NOT NULL DEFAULT '0' COMMENT '更新时间(秒级时间戳)',"
                + "`create_time` int(11) NOT NULL DEFAULT '0' COMMENT '创建时间(秒级时间戳)',"
                + "`ascription_type` int(4) NOT NULL DEFAULT '0' COMMENT '归属类型(1:比赛场,.....)',"
                + "`wishing` varchar(255) NOT NULL DEFAULT '' COMMENT '红包祝福语',"
                + "`act_name` varchar(255) NOT NULL DEFAULT '' COMMENT '活动名称',"
                + "`send_name` varchar(255) NOT NULL DEFAULT '' COMMENT '商户名称',"
                + "PRIMARY KEY (`id`),"
                + "KEY `pid` (`pid`,`state`)"
                + ") COMMENT='红包记录'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }

}
