package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ClubMemberBO extends ZleBaseBO {
	private long id;//
	private long clubID;//俱乐部编号
	private int playerID;//玩家游戏短ID
	private int status;//0x01未批准,0x02已拒绝,0x04为已加入,0x08为已踢出,0x10已邀请,0x20邀请被拒
	private int isminister;//是否是管理,不是为null,是为1
	private String creattime;//申请时间
	private String updatetime;//处理时间
    private String deletetime ;//踢出时间
    private int clubRoomCard;//俱乐部房卡
    private String changeRoomCardTime;//俱乐部改变房卡时间
    private String Image ;//玩家俱乐部上传的图片
	public ClubMemberBO () {
		id = 0L;
		clubID = 0L;
		playerID = 0;
		status = 0;
		isminister = 0;
		creattime = "";
		updatetime = "";
		deletetime = "";
		clubRoomCard = 0;
		changeRoomCardTime = "";
		Image = "";
	}
	
	
	public ClubMemberBO(ResultSet rs) throws Exception {
		id = rs.getLong(1);
		clubID = rs.getInt(2);
		playerID = rs.getInt(3);
		status = rs.getInt(4);
		isminister  = rs.getInt(5);
		creattime = rs.getString(6);
		updatetime = rs.getString(7);
		deletetime = rs.getString(8);
		clubRoomCard = rs.getInt(9);
		changeRoomCardTime = rs.getString(10);
		Image	= rs.getString(11);
    }
	
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ClubMemberBO(rs));
    }
    
    
	@Override
	public String getItemsName() {
        return "`id`, `clubID`, `playerID`, `status`, `isminister`, `creattime`, `updatetime`,`deletetime`,`clubRoomCard`,`changeRoomCardTime`,`Image`";
	}
	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`db_clubmember`";
	}
	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(clubID).append("', ");
        strBuf.append("'").append(playerID).append("', ");
        strBuf.append("'").append(status).append("', ");
        strBuf.append("'").append(isminister).append("', ");
        strBuf.append("'").append(creattime).append("', ");        
        strBuf.append("'").append(updatetime).append("', ");   
        strBuf.append("'").append(deletetime).append("', ");           
        strBuf.append("'").append(clubRoomCard).append("', ");
        strBuf.append("'").append(changeRoomCardTime == null ? "" : changeRoomCardTime.replace("'","''")).append("', ");  
        strBuf.append("'").append( Image == null ? "" : Image.replace("'","''")).append("', "); 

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
        sBuilder.append(" `clubID` = '").append(clubID).append("',");
        sBuilder.append(" `playerID` = '").append(playerID).append("',");
        sBuilder.append(" `status` = '").append(status).append("',");
        sBuilder.append(" `isminister` = '").append(isminister).append("',");
        sBuilder.append(" `creattime` = '").append(creattime).append("',");
        sBuilder.append(" `updatetime` = '").append(updatetime).append("',");  
        sBuilder.append(" `deletetime` = '").append(deletetime).append("',");  
        sBuilder.append(" `clubRoomCard` = '").append(clubRoomCard).append("',");  
        sBuilder.append(" `changeRoomCardTime` = '").append(changeRoomCardTime == null ? "" : changeRoomCardTime.replace("'","''")).append("',");
        sBuilder.append(" `Image` = '").append(Image == null ? "" : Image.replace("'","''")).append("',");  
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}
	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}


	/**
	 * @return clubID
	 */
	public long getClubID() {
		return clubID;
	}


	/**
	 * @param clubID 要设置的 clubID
	 */
	public void setClubID(long clubID) {
		this.clubID = clubID;
	}


	/**
	 * @return playerID
	 */
	public int getPlayerID() {
		return playerID;
	}


	/**
	 * @param playerID 要设置的 playerID
	 */
	public void setPlayerID(int playerID) {
		this.playerID = playerID;
	}


	/**
	 * @return status
	 */
	public int getStatus() {
		return status;
	}


	/**
	 * @param status 要设置的 status
	 */
	public void setStatus(int status) {
		this.status = status;
	}


	/**
	 * @return isminister
	 */
	public int getIsminister() {
		return isminister;
	}


	/**
	 * @param isminister 要设置的 isminister
	 */
	public void setIsminister(int isminister) {
		this.isminister = isminister;
	}


	/**
	 * @return creattime
	 */
	public String getCreattime() {
		return creattime;
	}


	/**
	 * @param creattime 要设置的 creattime
	 */
	public void setCreattime(String creattime) {
		this.creattime = creattime;
	}


	/**
	 * @return updatetime
	 */
	public String getUpdatetime() {
		return updatetime;
	}


	/**
	 * @param updatetime 要设置的 updatetime
	 */
	public void setUpdatetime(String updatetime) {
		this.updatetime = updatetime;
	}


	/**
	 * @return deletetime
	 */
	public String getDeletetime() {
		return deletetime;
	}


	/**
	 * @param deletetime 要设置的 deletetime
	 */
	public void setDeletetime(String deletetime) {
		this.deletetime = deletetime;
	}


	/**
	 * @return clubRoomCard
	 */
	public int getClubRoomCard() {
		return clubRoomCard;
	}


	/**
	 * @param clubRoomCard 要设置的 clubRoomCard
	 */
	public void setClubRoomCard(int clubRoomCard) {
		this.clubRoomCard = clubRoomCard;
	}


	/**
	 * @return image1
	 */
	public String getImage() {
		return Image;
	}


	/**
	 * @param image1 要设置的 image1
	 */
	public void setImage(String image1) {
		Image = image1;
	}


	/**
	 * @return changeRoomCardTime
	 */
	public String getChangeRoomCardTime() {
		return changeRoomCardTime;
	}


	/**
	 * @param changeRoomCardTime 要设置的 changeRoomCardTime
	 */
	public void setChangeRoomCardTime(String changeRoomCardTime) {
		this.changeRoomCardTime = changeRoomCardTime;
	}



}
