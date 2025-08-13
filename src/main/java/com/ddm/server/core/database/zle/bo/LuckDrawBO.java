package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class LuckDrawBO extends ZleBaseBO {
	private long id;
	private String prizeName;
	private int prizeType = 0;
	private int rewardNum = 0;
	private int chance = 0;
	private int selected = 0;
	public LuckDrawBO() {
		id = 0L;
		prizeName = "";
		prizeType = 0;
		rewardNum = 0;
		chance = 0;
		selected = 0;
	}

	public LuckDrawBO(ResultSet rs) throws Exception {
		id = rs.getLong(1);
		prizeName = rs.getString(2);
		prizeType = rs.getInt(3);
		rewardNum = rs.getInt(4);
		chance = rs.getInt(5);
		selected = rs.getInt(6);
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
		// TODO Auto-generated method stub
		list.add(new LuckDrawBO(rs));

	}

	@Override
	public String getItemsName() {
		// TODO Auto-generated method stub
		return "`id`,`prizeName`,`prizeType`, `rewardNum`, `chance`,`selected`";
	}

	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`luckDraw`";
	}

	@Override
	public String getItemsValue() {
		// TODO Auto-generated method stub
		StringBuilder strBuf = new StringBuilder();
		strBuf.append("'").append(id).append("', ");
		strBuf.append("'").append(prizeName).append("', ");
		strBuf.append("'").append(prizeType).append("', ");
		strBuf.append("'").append(rewardNum).append("', ");
		strBuf.append("'").append(chance).append("', ");
		strBuf.append("'").append(selected).append("', ");
		strBuf.deleteCharAt(strBuf.length() - 2);
		return strBuf.toString();
	}

	@Override
	protected String getUpdateKeyValue() {
		// TODO Auto-generated method stub
		StringBuilder sBuilder = new StringBuilder();
		sBuilder.append(" `prizeName` = '").append(prizeName).append("',");
		sBuilder.append(" `prizeType` = '").append(prizeType).append("',");
		sBuilder.append(" `rewardNum` = '").append(rewardNum).append("',");
		sBuilder.append(" `chance` = '").append(chance).append("',");
		sBuilder.append(" `selected` = '").append(selected).append("',");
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



	public int getPrizeType() {
		return prizeType;
	}

	public void setPrizeType(int prizeType) {
		if (this.prizeType == prizeType)
			return;
		this.prizeType = prizeType;
	}
	
	public void savePrizeType(int prizeType) {
		if (this.prizeType == prizeType)
			return;
		this.prizeType = prizeType;
		saveField("prizeType", prizeType);
	}


	public int getRewardNum() {
		return rewardNum;
	}

	public void setRewardNum(int rewardNum) {
		if (this.rewardNum == rewardNum)
			return;
		this.rewardNum = rewardNum;
	}

	public void saveRewardNum(int rewardNum) {
		if (this.rewardNum == rewardNum)
			return;
		this.rewardNum = rewardNum;
		saveField("rewardNum", rewardNum);
	}
	
	public int getChance() {
		return chance;
	}

	public void setChance(int chance) {
		if (this.chance == chance)
			return;
		this.chance = chance;
	}

	public void saveChance(int chance) {
		if (this.chance == chance)
			return;
		this.chance = chance;
		saveField("chance", chance);
	}

	public int getSelected() {
		return selected;
	}

	public void setSelected(int selected) {
		if(this.selected == selected)
			return;
		this.selected = selected;
	}
	
	public void saveSelected(int selected) {
		if(this.selected == selected)
			return;
		this.selected = selected;
		saveField("selected", selected);
	}


	public String getPrizeName() {
		return prizeName;
	}

	public void setPrizeName(String prizeName) {
		if (this.prizeName.equals(prizeName))
			return;
		this.prizeName = prizeName;
	}

	public void savePrizeName(String prizeName) {
		if (this.prizeName.equals(prizeName))
			return;
		this.prizeName = prizeName;
		saveField("prizeName", prizeName);

	}

}
