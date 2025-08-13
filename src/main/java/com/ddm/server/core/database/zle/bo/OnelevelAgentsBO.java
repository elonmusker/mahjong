package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class OnelevelAgentsBO extends ZleBaseBO{
	private long id;
	private String name;
	private String have_youxi;
	
	public OnelevelAgentsBO () {
		id = 0L;
		name = "";
		have_youxi = "";
	}
	
	public OnelevelAgentsBO(ResultSet rs) throws Exception {
		id = rs.getLong(1);
		name = rs.getString(2);
		have_youxi = rs.getString(3);


	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
		list.add(new OnelevelAgentsBO(rs));
		
	}

	@Override
	public String getItemsName() {
		// TODO Auto-generated method stub
        return "`id`, `name`, `have_youxi`";
	}

	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`db_onelevel_agents`";
	}

	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(name).append("', ");
        strBuf.append("'").append(have_youxi).append("', ");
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



	public String getHave_youxi() {
		return have_youxi;
	}

	public void setHave_youxi(String have_youxi) {
		this.have_youxi = have_youxi;
	}

	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}

	@Override
	protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `name` = '").append(name).append("',");
        sBuilder.append(" `have_youxi` = '").append(have_youxi).append("',");

        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}

}
