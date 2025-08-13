package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ApplyAgencyBO extends ZleBaseBO {
	private long id;
	private long pid;
	private long accountID;
	private String nickName;//昵称
	private String realName;//真实姓名
	private long phone;
	private int applyTime;
    private long familyID = 10001;
    private int onelevelAgentsId;
    private int topAgentsId;
    private int referer;

	public ApplyAgencyBO () {
		id = 0L;
		pid = 0L;
		accountID = 0L;
		nickName = "";
		realName = "";
		phone = 0L;
		applyTime = 0;
		familyID = 0L;
		onelevelAgentsId = 0;
		topAgentsId = 0;
		referer = 0;
		
	}
	
	
	public ApplyAgencyBO(ResultSet rs) throws Exception {
		id = rs.getLong(1);
		pid = rs.getLong(2);
		accountID = rs.getLong(3);
		nickName = rs.getString(4);
		realName  = rs.getString(5);
		phone = rs.getLong(6);
		applyTime = rs.getInt(7);
		familyID = rs.getLong(8);
		onelevelAgentsId = rs.getInt(9);
		topAgentsId = rs.getInt(10);
		referer = rs.getInt(11);
    }
	
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ApplyAgencyBO(rs));
    }
    
    
	@Override
	public String getItemsName() {
        return "`id`, `pid`, `accountID`, `nickName`, `realName`, `phone`, `applyTime`,`familyID`, `onelevelAgentsId`,`topAgentsId`,`referer`";
	}
	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`db_apply_agency`";
	}
	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(accountID).append("', ");
        strBuf.append("'").append(nickName).append("', ");
        strBuf.append("'").append(realName).append("', ");
        strBuf.append("'").append(phone).append("', ");        
        strBuf.append("'").append(applyTime).append("', ");   
        strBuf.append("'").append(familyID).append("', ");            
        strBuf.append("'").append(onelevelAgentsId).append("', ");            
        strBuf.append("'").append(topAgentsId).append("', ");        
        strBuf.append("'").append(referer).append("', ");            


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
        return getId();
    }
	@Override
	protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `accountID` = '").append(accountID).append("',");
        sBuilder.append(" `nickName` = '").append(nickName).append("',");
        sBuilder.append(" `realName` = '").append(realName).append("',");
        sBuilder.append(" `phone` = '").append(phone).append("',");
        sBuilder.append(" `applyTime` = '").append(applyTime).append("',");  
        sBuilder.append(" `familyID` = '").append(familyID).append("',");        
        sBuilder.append(" `onelevelAgentsId` = '").append(onelevelAgentsId).append("',");        
        sBuilder.append(" `topAgentsId` = '").append(topAgentsId).append("',");        
        sBuilder.append(" `referer` = '").append(referer).append("',");        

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
		this.pid = pid;
	}


	public long getAccountID() {
		return accountID;
	}


	public void setAccountID(long accountID) {
		this.accountID = accountID;
	}


	public String getNickName() {
		return nickName;
	}


	public void setNickName(String nickName) {
		this.nickName = nickName;
	}


	public String getRealName() {
		return realName;
	}


	public void setRealName(String realName) {
		this.realName = realName;
	}


	public long getPhone() {
		return phone;
	}


	public void setPhone(long phone) {
		this.phone = phone;
	}


	public int getApplyTime() {
		return applyTime;
	}


	public void setApplyTime(int applyTime) {
		this.applyTime = applyTime;
	}


	public long getFamilyID() {
		return familyID;
	}


	public void setFamilyID(long familyID) {
		this.familyID = familyID;
	}


	public int getOnelevelAgentsId() {
		return onelevelAgentsId;
	}


	public void setOnelevelAgentsId(int onelevelAgentsId) {
		this.onelevelAgentsId = onelevelAgentsId;
	}


	public int getTopAgentsId() {
		return topAgentsId;
	}


	public void setTopAgentsId(int topAgentsId) {
		this.topAgentsId = topAgentsId;
	}


	public int getReferer() {
		return referer;
	}


	public void setReferer(int referer) {
		this.referer = referer;
	}
	
	
	
}
