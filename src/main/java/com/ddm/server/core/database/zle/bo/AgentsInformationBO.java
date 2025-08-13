package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AgentsInformationBO extends ZleBaseBO {
	private long id;
	private String name;
	private int sex;
	private String weixin;//昵称
	private String phone;//真实姓名
	private long qq;


	public AgentsInformationBO () {
		id = 0L;
		name ="";
		sex = 0;
		weixin = "";
		phone = "";
		qq = 0L;
		
	}
	
	
	public AgentsInformationBO(ResultSet rs) throws Exception {
		id = rs.getLong(1);
		name = rs.getString(2);
		sex = rs.getInt(3);
		weixin = rs.getString(4);
		phone  = rs.getString(5);
		qq = rs.getLong(6);
    }
	
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new AgentsInformationBO(rs));
    }
    
    
	@Override
	public String getItemsName() {
        return "`id`, `name`, `sex`, `weixin`, `phone`, `qq`";
	}
	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`db_agentsInformation`";
	}
	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(name).append("', ");
        strBuf.append("'").append(sex).append("', ");
        strBuf.append("'").append(weixin).append("', ");
        strBuf.append("'").append(phone).append("', ");
        strBuf.append("'").append(qq).append("', ");               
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
        sBuilder.append(" `name` = '").append(name).append("',");
        sBuilder.append(" `sex` = '").append(sex).append("',");
        sBuilder.append(" `weixin` = '").append(weixin).append("',");
        sBuilder.append(" `phone` = '").append(phone).append("',");
        sBuilder.append(" `qq` = '").append(qq).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}
	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}


	public String getName() {
		return name;
	}


	public void setName(String name) {
		this.name = name;
	}


	public int getSex() {
		return sex;
	}


	public void setSex(int sex) {
		this.sex = sex;
	}


	public String getWeixin() {
		return weixin;
	}


	public void setWeixin(String weixin) {
		this.weixin = weixin;
	}


	public String getPhone() {
		return phone;
	}


	public void setPhone(String phone) {
		this.phone = phone;
	}


	public long getQq() {
		return qq;
	}


	public void setQq(long qq) {
		this.qq = qq;
	}



	
	
	
}
