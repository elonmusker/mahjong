package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ClubListBO extends ZleBaseBO {
	private long id; //俱乐部ID
	private int clubsign;//随机的俱乐部标识ID
	private String name;//俱乐部名称
	private String minister;//俱乐部管理员玩家ID(可多个,ID用逗号隔开)
	private int status;//1为正常,2为已解散
	private String notice;//俱乐部公告
	private String have_youxi;//俱乐部可配游戏种类
    private int maxplayernum ;//俱乐部玩家上限人数
    private int roomcard;//俱乐部房卡数量
    private int maxplayeruse;//俱乐部玩家每人每日最高消耗俱乐部房卡上限
    private int roomcardattention;//俱乐部房卡提醒限度
    private String creattime;//创建时间
    private String distime;//解散时间
    private String chatMsg;//聊天信息
    private String createGameSet;//俱乐部创建房间一键设置
    private String agentsID;//工会ID
    
	public ClubListBO () {
		id = 0L;
		clubsign = 0;
		name = "";
		minister = "";
		status = 0;
		notice = "";
		have_youxi = "";
		maxplayernum = 0;
		roomcard = 0;
		maxplayeruse = 0;
		roomcardattention = 0;
		creattime = "";
		distime = "";
		chatMsg = "";
		createGameSet = "";
		agentsID = "";
	}
	
	
	public ClubListBO(ResultSet rs) throws Exception {
		id = rs.getLong(1);
		clubsign = rs.getInt(2);
		name = rs.getString(3);
		minister = rs.getString(4);
		status  = rs.getInt(5);
		notice = rs.getString(6);
		have_youxi = rs.getString(7);
		maxplayernum = rs.getInt(8);
		roomcard = rs.getInt(9);
		maxplayeruse = rs.getInt(10);
		roomcardattention = rs.getInt(11);
		creattime = rs.getString(12);
		distime = rs.getString(13);
		chatMsg = rs.getString(14);
		createGameSet = rs.getString(15);
		agentsID = rs.getString(16);
    }
	
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ClubListBO(rs));
    }
    
    
	@Override
	public String getItemsName() {
        return "`id`, `clubsign`, `name`, `minister`, `status`, `notice`, `have_youxi`,`maxplayernum`, `roomcard`,`maxplayeruse`,`roomcardattention`,`creattime`,`distime`,`chatMsg`,`createGameSet`,`agentsID`";
	}
	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`db_clublist`";
	}
	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(clubsign).append("', ");
        strBuf.append("'").append(name).append("', ");
        strBuf.append("'").append(minister).append("', ");
        strBuf.append("'").append(status).append("', ");
        strBuf.append("'").append(notice).append("', ");        
        strBuf.append("'").append(have_youxi).append("', ");   
        strBuf.append("'").append(maxplayernum).append("', ");            
        strBuf.append("'").append(roomcard).append("', ");          
        strBuf.append("'").append(maxplayeruse).append("', "); 
        strBuf.append("'").append(roomcardattention).append("', ");           
        strBuf.append("'").append(creattime).append("', ");        
        strBuf.append("'").append(distime == null ? "" : distime.replace("'","''")).append("', ");    
        strBuf.append("'").append( chatMsg == null ? "" : chatMsg.replace("'","''")).append("', ");
        strBuf.append("'").append(createGameSet).append("', ");
//        strBuf.append("'").append(agentsID == null ? "" : agentsID.replace("'","''")).append("', ");
        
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
        sBuilder.append(" `clubsign` = '").append(clubsign).append("',");
        sBuilder.append(" `name` = '").append(name).append("',");
        sBuilder.append(" `minister` = '").append(minister).append("',");
        sBuilder.append(" `status` = '").append(status).append("',");
        sBuilder.append(" `notice` = '").append(notice).append("',");
        sBuilder.append(" `have_youxi` = '").append(have_youxi).append("',");  
        sBuilder.append(" `maxplayernum` = '").append(maxplayernum).append("',");        
        sBuilder.append(" `roomcard` = '").append(roomcard).append("',");      
        sBuilder.append(" `maxplayeruse` = '").append(maxplayeruse).append("',"); 
        sBuilder.append(" `roomcardattention` = '").append(roomcardattention).append("',");    
        sBuilder.append(" `creattime` = '").append(creattime).append("',");        
        sBuilder.append(" `distime` = '").append( distime == null ? "" : distime.replace("'","''")).append("',"); 
        sBuilder.append(" `chatMsg` = '").append( chatMsg == null ? "" : chatMsg.replace("'","''")).append("',"); 
        sBuilder.append(" `createGameSet` = '").append(createGameSet).append("',"); 
        //sBuilder.append(" `agentsID` = '").append(agentsID == null ? "" : agentsID.replace("'","''")).append("',"); 
        
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}
	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}


	/**
	 * @return clubsign
	 */
	public int getClubsign() {
		return clubsign;
	}


	/**
	 * @param clubsign 要设置的 clubsign
	 */
	public void setClubsign(int clubsign) {
		this.clubsign = clubsign;
	}


	/**
	 * @return name
	 */
	public String getName() {
		return name;
	}


	/**
	 * @param name 要设置的 name
	 */
	public void setName(String name) {
		this.name = name;
	}


	/**
	 * @return minister
	 */
	public String getMinister() {
		return minister;
	}


	/**
	 * @param minister 要设置的 minister
	 */
	public void setMinister(String minister) {
		this.minister = minister;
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
	 * @return notice
	 */
	public String getNotice() {
		return notice;
	}


	/**
	 * @param notice 要设置的 notice
	 */
	public void setNotice(String notice) {
		this.notice = notice;
	}


	/**
	 * @return have_youxi
	 */
	public String getHave_youxi() {
		return have_youxi;
	}


	/**
	 * @param have_youxi 要设置的 have_youxi
	 */
	public void setHave_youxi(String have_youxi) {
		this.have_youxi = have_youxi;
	}


	/**
	 * @return maxplayernum
	 */
	public int getMaxplayernum() {
		return maxplayernum;
	}


	/**
	 * @param maxplayernum 要设置的 maxplayernum
	 */
	public void setMaxplayernum(int maxplayernum) {
		this.maxplayernum = maxplayernum;
	}


	/**
	 * @return roomcard
	 */
	public int getRoomcard() {
		return roomcard;
	}


	/**
	 * @param roomcard 要设置的 roomcard
	 */
	public void setRoomcard(int roomcard) {
		this.roomcard = roomcard;
	}

	public void saveRoomcard(int roomcard) {
        if(this.roomcard == roomcard) 
            return;
        this.roomcard = roomcard;
        saveField("roomcard", roomcard);
    }

	/**
	 * @return roomcardattention
	 */
	public int getRoomcardattention() {
		return roomcardattention;
	}


	/**
	 * @param roomcardattention 要设置的 roomcardattention
	 */
	public void setRoomcardattention(int roomcardattention) {
		this.roomcardattention = roomcardattention;
	}

	public void saveRoomcardattention(int roomcardattention) {
        if(this.roomcardattention == roomcardattention) 
            return;
        this.roomcardattention = roomcardattention;
        saveField("roomcardattention", roomcardattention);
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
	 * @return distime
	 */
	public String getDistime() {
		return distime;
	}


	/**
	 * @param distime 要设置的 distime
	 */
	public void setDistime(String distime) {
		this.distime = distime;
	}


	/**
	 * @return maxplayeruse
	 */
	public int getMaxplayeruse() {
		return maxplayeruse;
	}


	/**
	 * @param maxplayeruse 要设置的 maxplayeruse
	 */
	public void setMaxplayeruse(int maxplayeruse) {
		this.maxplayeruse = maxplayeruse;
	}


	/**
	 * @return chatMsg
	 */
	public String getChatMsg() {
		return chatMsg;
	}


	/**
	 * @param chatMsg 要设置的 chatMsg
	 */
	public void setChatMsg(String chatMsg) {
		this.chatMsg = chatMsg;
	}


	/**
	 * @return createGameSet
	 */
	public String getCreateGameSet() {
		return createGameSet;
	}


	/**
	 * @param createGameSet 要设置的 createGameSet
	 */
	public void setCreateGameSet(String createGameSet) {
		this.createGameSet = createGameSet;
	}


	public String getAgentsID() {
		return agentsID;
	}
}
