package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
/**
 * 玩家充值
 * @author Huaxing
 *
 */
public class PlayerRechargeBO extends BaseBO {
    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "accountID", comment = "玩家账号ID")
    private long accountID;
    @DataBaseField(type = "varchar(255)", fieldname = "updatetime", comment = "充值时间")
    private String updatetime;
	@DataBaseField(type = "int(11)", fieldname = "referer", comment ="推荐人")
    private int referer;
    @DataBaseField(type = "bigint(20)", fieldname = "familyID", comment = "工会ID")
    private long familyID;
    @DataBaseField(type = "int(11)", fieldname = "onelevel_agents_id", comment ="一级代理ID")
    private int onelevel_agents_id;
    @DataBaseField(type = "int(11)", fieldname = "top_agents_id", comment ="顶级代理ID")
    private int top_agents_id;
    @DataBaseField(type = "int(11)", fieldname = "app_price", comment ="金额")
    private int app_price;
    @DataBaseField(type = "varchar(50)", fieldname = "order_id", comment = "充值单号")
    private String order_id;
    public PlayerRechargeBO () {
    	id = 0L;
    	accountID = 0L;
    	updatetime ="";
    	referer =0;
    	familyID = 0L;
    	onelevel_agents_id = 0;
    	top_agents_id = 0;
    	app_price = 0;
    	order_id = "";
    }

    public PlayerRechargeBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        accountID = rs.getLong(2);
        updatetime = rs.getString(3);
        referer = rs.getInt(4);
        familyID = rs.getLong(5);
        onelevel_agents_id = rs.getInt(6);
        top_agents_id = rs.getInt(7);
        app_price = rs.getInt(8);
        order_id =rs.getString(9);
    }

    
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
		// TODO Auto-generated method stub
        list.add(new PlayerRechargeBO(rs));

	}

	@Override
	public String getItemsName() {
		// TODO Auto-generated method stub
		return "`id`,`accountID`, `updatetime`, `referer`, `familyID`,`onelevel_agents_id`,`top_agents_id`,`app_price`,`order_id`";
	}

	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`playerrecharge`";
	}

	@Override
	public String getItemsValue() {
		// TODO Auto-generated method stub
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(accountID).append("', ");
        strBuf.append("'").append(updatetime).append("', ");
        strBuf.append("'").append(referer).append("', ");
        strBuf.append("'").append(familyID).append("', ");
        strBuf.append("'").append(onelevel_agents_id).append("', ");        
        strBuf.append("'").append(top_agents_id).append("', ");      
        strBuf.append("'").append(app_price).append("', ");      
        
        strBuf.append("'").append(order_id).append("', ");      

        
        strBuf.deleteCharAt(strBuf.length() - 2);
        return strBuf.toString();
	}

	@Override
	protected String getUpdateKeyValue() {
		// TODO Auto-generated method stub
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `accountID` = '").append(accountID).append("',");
        sBuilder.append(" `updatetime` = '").append(updatetime).append("',");
        sBuilder.append(" `referer` = '").append(referer).append("',");
        sBuilder.append(" `familyID` = '").append(familyID).append("',");
        sBuilder.append(" `onelevel_agents_id` = '").append(onelevel_agents_id).append("',");
        sBuilder.append(" `top_agents_id` = '").append(top_agents_id).append("',");
        sBuilder.append(" `app_price` = '").append(app_price).append("',");
        sBuilder.append(" `order_id` = '").append(order_id).append("',");

        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}

	
	@Override
	public long getAsynTaskTag() {
		// TODO Auto-generated method stub
        return getId();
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
	
    // 玩家账号ID
    public long getAccountID() { return this.accountID; }
    public void setAccountID(long accountID) {
        if(accountID==this.accountID) 
            return;
        this.accountID = accountID; 
    }
    public void saveAccountID(long accountID) {
        if(accountID==this.accountID) 
            return;
        this.accountID = accountID;
        saveField("accountID", accountID);
    }
    
    
	
	public String getUpdatetime() {
		return updatetime;
	}

	public void setUpdatetime(String updatetime) {
		if (this.updatetime.equals( updatetime))
			return;
		this.updatetime = updatetime;
	}

	public void saveUpdatetime(String updatetime) {
		if (this.updatetime .equals( updatetime))
			return;
		this.updatetime = updatetime;
		saveField("updatetime", updatetime);

	}
	public int getReferer() {
		return referer;
	}
	public void setReferer(int referer) {
		if (referer == this.referer)
			return;
		this.referer = referer;	
	}
	
	public void saveReferer(int referer) {
		if (referer == this.referer)
			return;
		this.referer = referer;	
		saveField("referer", referer);
	}

	public long getFamilyID() {
		return familyID;
	}
	
	public void setFamilyID(long familyID) {
		if (familyID == this.familyID)
			return;
		this.familyID = familyID;	
	}
	public void saveFamilyID(long familyID) {
		if (familyID == this.familyID)
			return;
		this.familyID = familyID;	
		saveField("familyID", familyID);
	}
	
	public int getOnelevel_agents_id() {
		return onelevel_agents_id;
	}
	public void setOnelevel_agents_id(int onelevel_agents_id) {
		if (onelevel_agents_id == this.onelevel_agents_id)
			return;
		this.onelevel_agents_id = onelevel_agents_id;
	}
	public void saveOnelevel_agents_id(int onelevel_agents_id) {
		if (onelevel_agents_id == this.onelevel_agents_id)
			return;
		this.onelevel_agents_id = onelevel_agents_id;
		saveField("onelevel_agents_id", onelevel_agents_id);
	}

	public int getTop_agents_id() {
		return top_agents_id;
	}

	public void setTop_agents_id(int top_agents_id) {
		if (top_agents_id == this.top_agents_id)
			return;
		this.top_agents_id = top_agents_id;
	}

	public void saveTop_agents_id(int top_agents_id) {
		if (top_agents_id == this.top_agents_id)
			return;
		this.top_agents_id = top_agents_id;
		saveField("top_agents_id", top_agents_id);
	}
	
	
	
    public int getApp_price() {
		return app_price;
	}

	public void setApp_price(int app_price) {
		if (app_price == this.app_price)
			return;
		this.app_price = app_price;
	}
	
	public void saveApp_price(int app_price) {
		if (app_price == this.app_price)
			return;
		this.app_price = app_price;
		saveField("app_price", app_price);
	}

	public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `playerrecharge` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`accountID` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家账号ID',"
                + "`updatetime` varchar(255) NOT NULL DEFAULT '' COMMENT '充值时间',"
                + "`referer` int(11) NOT NULL DEFAULT '0' COMMENT '推荐人',"
                + "`familyID` bigint(20) NOT NULL DEFAULT '0' COMMENT '工会ID',"
                + "`onelevel_agents_id` int(11) NOT NULL DEFAULT '0' COMMENT '一级代理ID',"
                + "`top_agents_id`  int(11) NOT NULL DEFAULT '0' COMMENT '顶级代理ID',"
                + "`app_price`  int(11) NOT NULL DEFAULT '0' COMMENT '顶级代理ID',"
                + "`order_id` varchar(50) NOT NULL DEFAULT '' COMMENT '充值单号',"
                +"PRIMARY KEY (`id`),"
                +"KEY `UF` (`updatetime`,`familyID`) USING BTREE"
                + ") COMMENT='玩家充值'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }

}
