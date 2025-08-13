package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GameTypeBO extends ZleBaseBO {
	private long id;
	private int gametype; //游戏类型


	public GameTypeBO () {
		id = 0;
		gametype = 0;
	}
	
	
	public GameTypeBO(ResultSet rs) throws Exception {
		id = rs.getLong(1);
		gametype = rs.getInt(2);
    }
	
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new GameTypeBO(rs));
    }
    
    
	@Override
	public String getItemsName() {
        return "`id`, `gametype`";
	}
	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`gametype`";
	}
	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(gametype).append("', ");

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
        sBuilder.append(" `gametype` = '").append(gametype).append("',");

        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}
	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}


	public int getGametype() {
		return gametype;
	}


	public void setGametype(int gametype) {
		this.gametype = gametype;
	}


}
