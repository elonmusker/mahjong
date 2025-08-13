package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 抽奖记录
 * @author Huaxing
 *
 */
public class LuckDrawRecordBO extends ZleBaseBO {
	private long id;
	private long pid = 0;
	private String pName ="";
	private String prizeName ="";
	private int prizeTime = 0;
	private int prizeType = 0;
	private int rewardNum = 0;
	private int state = 1;
	private int receiveTime = 0;
	public LuckDrawRecordBO() {
		id = 0L;
		pid = 0L;
		pName = "";
		prizeName = "";
		prizeTime = 0;
		prizeType = 0;
		rewardNum = 0;
		state = 1;
		receiveTime = 0;
	}

	public LuckDrawRecordBO(ResultSet rs) throws Exception {
		id = rs.getLong(1);
		pid = rs.getLong(2);
		pName = rs.getString(3);
		prizeName = rs.getString(4);
		prizeTime = rs.getInt(5);
		prizeType = rs.getInt(6);
		rewardNum = rs.getInt(7);
		state = rs.getInt(8);
		receiveTime = rs.getInt(9);
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
		// TODO Auto-generated method stub
		list.add(new LuckDrawRecordBO(rs));

	}

	@Override
	public String getItemsName() {
		// TODO Auto-generated method stub
		return "`id`,`pid`,`pName`,`prizeName`, `prizeTime`, `prizeType`, `rewardNum`, `state`, `receiveTime`";
	}

	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`luckDrawRecord`";
	}

	@Override
	public String getItemsValue() {
		// TODO Auto-generated method stub
		StringBuilder strBuf = new StringBuilder();
		strBuf.append("'").append(id).append("', ");
		strBuf.append("'").append(pid).append("', ");
		strBuf.append("'").append(StringUtils.escapeExprSpecialWord(pName)).append("', ");
		strBuf.append("'").append(prizeName).append("', ");
		strBuf.append("'").append(prizeTime).append("', ");
		
		strBuf.append("'").append(prizeType).append("', ");
		strBuf.append("'").append(rewardNum).append("', ");
		strBuf.append("'").append(state).append("', ");
		strBuf.append("'").append(receiveTime).append("', ");

		strBuf.deleteCharAt(strBuf.length() - 2);
		return strBuf.toString();
	}

	@Override
	protected String getUpdateKeyValue() {
		// TODO Auto-generated method stub
		StringBuilder sBuilder = new StringBuilder();
		sBuilder.append(" `pid` = '").append(pid).append("',");
		sBuilder.append(" `pName` = '").append(StringUtils.escapeExprSpecialWord(pName)).append("',");
		sBuilder.append(" `prizeName` = '").append(prizeName).append("',");
		sBuilder.append(" `prizeTime` = '").append(prizeTime).append("',");
		
		sBuilder.append(" `prizeType` = '").append(prizeType).append("',");
		sBuilder.append(" `rewardNum` = '").append(rewardNum).append("',");

		sBuilder.append(" `state` = '").append(state).append("',");
		sBuilder.append(" `receiveTime` = '").append(receiveTime).append("',");

		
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




	public int getPrizeTime() {
		return prizeTime;
	}

	public void setPrizeTime(int prizeTime) {
		if (this.prizeTime == prizeTime)
			return;
		this.prizeTime = prizeTime;
	}
	
	public void savePrizeTime(int prizeTime) {
		if (this.prizeTime == prizeTime)
			return;
		this.prizeTime = prizeTime;
		saveField("prizeTime", prizeTime);
	}

	
	
	
	public long getPid() {
		return pid;
	}

	public void setPid(long pid) {
		if(this.pid == pid)
			return;
		this.pid = pid;
	}

	public void savePid(long pid) {
		if(this.pid == pid)
			return;
		this.pid = pid;
		saveField("pid", pid);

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

	
	
	public String getpName() {
		return pName;
	}

	public void setpName(String pName) {
		if (this.pName.equals(pName))
			return;
		this.pName = StringUtils.escapeExprSpecialWord(pName);
	}
	
	public void savepName(String pName) {
		if (this.pName.equals(pName))
			return;
		this.pName = StringUtils.escapeExprSpecialWord(pName);
		saveField("pName", this.pName);
	}

	public int getPrizeType() {
		return prizeType;
	}

	public void setPrizeType(int prizeType) {
		this.prizeType = prizeType;
	}

	public int getRewardNum() {
		return rewardNum;
	}

	public void setRewardNum(int rewardNum) {
		this.rewardNum = rewardNum;
	}

	public int getState() {
		return state;
	}

	public void setState(int state) {
		this.state = state;
	}

	public int getReceiveTime() {
		return receiveTime;
	}

	public void setReceiveTime(int receiveTime) {
		this.receiveTime = receiveTime;
	}



}
