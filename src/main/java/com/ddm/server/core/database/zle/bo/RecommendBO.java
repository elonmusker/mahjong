package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class RecommendBO extends ZleBaseBO {

    private long id;
    private String wx_openid;
    private long accountid;
    private String name;
    private String updatetime;
    private int referer;
    private long familyID;
    private String wx_unionid;
    private int onelevel_agents_id;
    private int top_agents_id;
    private int real_referer;

    
    public RecommendBO() {
    	id = 0L;
    	wx_openid ="";
    	accountid = 0L;
    	name  = "";
    	updatetime = "";
    	referer = 0;
    	familyID = 0L;
    	wx_unionid = "";
    	onelevel_agents_id = 0;
    	top_agents_id = 0;
    	real_referer = 0;
    }


	public RecommendBO(ResultSet rs) throws Exception {
    	id = rs.getLong(1);
    	wx_openid = rs.getString(2);
    	accountid = rs.getLong(3);
    	name  = rs.getString(4);
    	updatetime = rs.getString(5);
    	referer = rs.getInt(6);
    	familyID = rs.getLong(7);
    	wx_unionid = rs.getString(8);
    	onelevel_agents_id = rs.getInt(9);
    	top_agents_id = rs.getInt(10);
    	real_referer = rs.getInt(11);
    }
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new RecommendBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `wx_openid`, `accountid`, `name`, `updatetime`, `referer`, `familyID`, `wx_unionid`,`onelevel_agents_id`,`top_agents_id`,`real_referer`";
    }

    @Override
    public String getTableName() {
        return "`db_recommend`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(wx_openid).append("', ");
        strBuf.append("'").append(accountid).append("', ");
        strBuf.append("'").append(name).append("', ");
        strBuf.append("'").append(updatetime).append("', ");
        strBuf.append("'").append(referer).append("', ");        
        strBuf.append("'").append(familyID).append("', ");    
        strBuf.append("'").append(wx_unionid).append("', ");   
        strBuf.append("'").append(onelevel_agents_id).append("', ");      
        strBuf.append("'").append(top_agents_id).append("', ");   
        strBuf.append("'").append(real_referer).append("', ");      

        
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





    public String getWx_openid() {
		return wx_openid;
	}


	public void setWx_openid(String wx_openid) {
		if (wx_openid.equals( this.wx_openid))
			return;
		this.wx_openid = wx_openid;	
	}

	public void saveWx_openid(String wx_openid) {
		if (wx_openid.equals( this.wx_openid))
			return;
		this.wx_openid = wx_openid;	
        saveField("wx_openid", wx_openid);
	}

	public long getAccountid() {
		return accountid;
	}

	public void setAccountid(long accountid) {
		if (accountid == this.accountid)
			return;
		this.accountid = accountid;	
	}
	public void saveAccountid(long accountid) {
		if (accountid == this.accountid)
			return;
		this.accountid = accountid;	
        saveField("accountid", accountid);

	}

	public String getName() {
		return name;
	}


	public void setName(String name) {
		if (name.equals( this.name))
			return;
		this.name = name;	
	}
	public void saveName(String name) {
		if (name.equals( this.name))
			return;
		this.name = name;	
        saveField("name", name);
	}

	public String getUpdatetime() {
		return updatetime;
	}


	public void setUpdatetime(String updatetime) {
		if (updatetime .equals( this.updatetime))
			return;
		this.updatetime = updatetime;	
	}

	public void saveUpdatetime(String updatetime) {
		if (updatetime .equals(this.updatetime))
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

	public String getWx_unionid() {
		return wx_unionid;
	}


	public void setWx_unionid(String wx_unionid) {
		if (wx_unionid .equals( this.wx_unionid))
			return;
		this.wx_unionid = wx_unionid;
	}

	public void saveWx_unionid(String wx_unionid) {
		if (wx_unionid .equals( this.wx_unionid))
			return;
		this.wx_unionid = wx_unionid;
		saveField("wx_unionid", wx_unionid);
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
	
	
	
	
	public int getReal_referer() {
		return real_referer;
	}


	public void setReal_referer(int real_referer) {
		if (this.real_referer ==  real_referer)
			return;
		this.real_referer = real_referer;
	}
	
	public void saveReal_referer(int real_referer) {
		if (this.real_referer ==  real_referer)
			return;
		this.real_referer = real_referer;
		saveField("real_referer", real_referer);
	}


	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `wx_openid` = '").append(wx_openid).append("',");
        sBuilder.append(" `accountid` = '").append(accountid).append("',");
        sBuilder.append(" `name` = '").append(name).append("',");
        sBuilder.append(" `updatetime` = '").append(updatetime).append("',");
        sBuilder.append(" `referer` = '").append(referer).append("',");
        sBuilder.append(" `familyID` = '").append(familyID).append("',");
        sBuilder.append(" `wx_unionid` = '").append(wx_unionid).append("',");
        sBuilder.append(" `onelevel_agents_id` = '").append(onelevel_agents_id).append("',");
        sBuilder.append(" `top_agents_id` = '").append(top_agents_id).append("',");
        sBuilder.append(" `real_referer` = '").append(real_referer).append("',");

        
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }


}
