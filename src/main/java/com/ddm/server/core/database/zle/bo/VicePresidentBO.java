package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 副会长列表
 * @author Huaxing
 *
 */
public class VicePresidentBO extends ZleBaseBO {
    private long id;
    private String playerID;
    private long familyID;
    private long fencheng;
    private String shoukuanzhanghao;
    private String shoukuanren;
    private String beizhu;
    private long min_tixian;
    private long roomcard_num;
    private String have_youxi;
   

	
    public VicePresidentBO() {
    	id = 0L;
    	playerID = "";
    	familyID = 0L;
    	fencheng = 0L;
    	shoukuanzhanghao = "";
    	shoukuanren = "";
    	beizhu = "";
    	min_tixian = 0L;
    	roomcard_num = 0L;
    	have_youxi = "";
    }
    
	public VicePresidentBO(ResultSet rs) throws Exception {
		id = rs.getLong(1);
		playerID = rs.getString(2);
		familyID = rs.getLong(3);
		fencheng = rs.getLong(4);
		shoukuanzhanghao = rs.getString(5);
		shoukuanren = rs.getString(6);
		beizhu = rs.getString(7);
		min_tixian = rs.getLong(8);
		roomcard_num = rs.getLong(9);
		have_youxi = rs.getString(10);

	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
		list.add(new VicePresidentBO(rs));
	}

	@Override
	public String getItemsName() {
		// TODO Auto-generated method stub
        return "`id`, `playerID`, `familyID`, `fencheng`, `shoukuanzhanghao`, `shoukuanren`, `beizhu`, `min_tixian`,`roomcard_num`,`have_youxi`";
	}

	@Override
	public String getTableName() {
		return "`db_vice_president`";
	}

	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(playerID).append("', ");
        strBuf.append("'").append(familyID).append("', ");
        strBuf.append("'").append(fencheng).append("', ");
        strBuf.append("'").append(shoukuanzhanghao).append("', ");
        strBuf.append("'").append(shoukuanren).append("', ");        
        strBuf.append("'").append(beizhu).append("', ");    
        strBuf.append("'").append(min_tixian).append("', ");   
        strBuf.append("'").append(roomcard_num).append("', ");      
        strBuf.append("'").append(have_youxi).append("', ");      

        
        strBuf.deleteCharAt(strBuf.length() - 2);
        return strBuf.toString();

	}

	@Override
	protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `playerID` = '").append(playerID).append("',");
        sBuilder.append(" `familyID` = '").append(familyID).append("',");
        sBuilder.append(" `fencheng` = '").append(fencheng).append("',");
        sBuilder.append(" `shoukuanzhanghao` = '").append(shoukuanzhanghao).append("',");
        sBuilder.append(" `shoukuanren` = '").append(shoukuanren).append("',");
        sBuilder.append(" `beizhu` = '").append(beizhu).append("',");
        sBuilder.append(" `min_tixian` = '").append(min_tixian).append("',");
        sBuilder.append(" `roomcard_num` = '").append(roomcard_num).append("',");
        sBuilder.append(" `have_youxi` = '").append(have_youxi).append("',");

        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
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
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}

	public long getFamilyID() {
		return familyID;
	}

	public void setFamilyID(long familyID) {
		this.familyID = familyID;
	}

	public long getFencheng() {
		return fencheng;
	}

	public void setFencheng(long fencheng) {
		this.fencheng = fencheng;
	}

	public String getShoukuanzhanghao() {
		return shoukuanzhanghao;
	}

	public void setShoukuanzhanghao(String shoukuanzhanghao) {
		this.shoukuanzhanghao = shoukuanzhanghao;
	}

	public long getMin_tixian() {
		return min_tixian;
	}

	public void setMin_tixian(long min_tixian) {
		this.min_tixian = min_tixian;
	}

	public String getHave_youxi() {
		return have_youxi;
	}

	public void setHave_youxi(String have_youxi) {
		this.have_youxi = have_youxi;
	}

}
