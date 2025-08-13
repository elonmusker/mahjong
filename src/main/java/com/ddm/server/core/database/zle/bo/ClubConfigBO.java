package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ClubConfigBO extends ZleBaseBO {
	private long id;
	private int numforagents; //每个代理能开多少个俱乐部
	private int numforplayer;//每个玩家能加入多少个俱乐部
	private int ministernum;//每个俱乐部最多允许几个管理员
	private int clubIDlenth;//俱乐部标识ID的长度
	private int leastcard; //代理开启俱乐部的最低房卡限制(暂时没用)
	private int agentsID;//代理ID(暂时没用)
    private int level = 10001;//代理等级(暂时没用)
    private int maxplayernum;//俱乐部最高人数上限
    private int rewardRoomCard;//俱乐部奖励房卡
    private int createGameSetMax;//一个俱乐部最大可以设置几个自动房间


	public ClubConfigBO () {
		id = 0;
		numforagents = 0;
		numforplayer = 0;
		ministernum = 0;
		clubIDlenth = 0;
		leastcard = 0;
		agentsID = 0;
		level = 0;
		maxplayernum = 0;
		rewardRoomCard = 0;
		createGameSetMax = 0;
	}
	
	
	public ClubConfigBO(ResultSet rs) throws Exception {
		id = rs.getLong(1);
		numforagents = rs.getInt(2);
		numforplayer = rs.getInt(3);
		ministernum = rs.getInt(4);
		clubIDlenth  = rs.getInt(5);
		leastcard = rs.getInt(6);
		agentsID = rs.getInt(7);
		level = rs.getInt(8);
		maxplayernum = rs.getInt(9);
		rewardRoomCard = rs.getInt(10);
		createGameSetMax = rs.getInt(11);
    }
	
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ClubConfigBO(rs));
    }
    
    
	@Override
	public String getItemsName() {
        return "`id`, `numforagents`, `numforplayer`, `ministernum`, `clubIDlenth`, `leastcard`, `agentsID`,`level`, `maxplayernum`,`rewardRoomCard`,`createGameSetMax`";
	}
	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return "`db_clubconfig`";
	}
	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(numforagents).append("', ");
        strBuf.append("'").append(numforplayer).append("', ");
        strBuf.append("'").append(ministernum).append("', ");
        strBuf.append("'").append(clubIDlenth).append("', ");
        strBuf.append("'").append(leastcard).append("', ");        
        strBuf.append("'").append(agentsID).append("', ");   
        strBuf.append("'").append(level).append("', ");            
        strBuf.append("'").append(maxplayernum).append("', ");    
        strBuf.append("'").append(rewardRoomCard).append("', "); 
        strBuf.append("'").append(createGameSetMax).append("', ");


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
        sBuilder.append(" `numforagents` = '").append(numforagents).append("',");
        sBuilder.append(" `numforplayer` = '").append(numforplayer).append("',");
        sBuilder.append(" `ministernum` = '").append(ministernum).append("',");
        sBuilder.append(" `clubIDlenth` = '").append(clubIDlenth).append("',");
        sBuilder.append(" `leastcard` = '").append(leastcard).append("',");
        sBuilder.append(" `agentsID` = '").append(agentsID).append("',");  
        sBuilder.append(" `level` = '").append(level).append("',");        
        sBuilder.append(" `maxplayernum` = '").append(maxplayernum).append("',");   
        sBuilder.append(" `rewardRoomCard` = '").append(rewardRoomCard).append("',"); 
        sBuilder.append(" `createGameSetMax` = '").append(createGameSetMax).append("',"); 

        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}
	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}


	/**
	 * @return numforagents
	 */
	public int getNumforagents() {
		return numforagents;
	}


	/**
	 * @param numforagents 要设置的 numforagents
	 */
	public void setNumforagents(int numforagents) {
		this.numforagents = numforagents;
	}


	/**
	 * @return numforplayer
	 */
	public int getNumforplayer() {
		return numforplayer;
	}


	/**
	 * @param numforplayer 要设置的 numforplayer
	 */
	public void setNumforplayer(int numforplayer) {
		this.numforplayer = numforplayer;
	}


	/**
	 * @return ministernum
	 */
	public int getMinisternum() {
		return ministernum;
	}


	/**
	 * @param ministernum 要设置的 ministernum
	 */
	public void setMinisternum(int ministernum) {
		this.ministernum = ministernum;
	}


	/**
	 * @return clubIDlenth
	 */
	public int getClubIDlenth() {
		return clubIDlenth;
	}


	/**
	 * @param clubIDlenth 要设置的 clubIDlenth
	 */
	public void setClubIDlenth(int clubIDlenth) {
		this.clubIDlenth = clubIDlenth;
	}


	/**
	 * @return leastcard
	 */
	public int getLeastcard() {
		return leastcard;
	}


	/**
	 * @param leastcard 要设置的 leastcard
	 */
	public void setLeastcard(int leastcard) {
		this.leastcard = leastcard;
	}


	/**
	 * @return agentsID
	 */
	public int getAgentsID() {
		return agentsID;
	}


	/**
	 * @param agentsID 要设置的 agentsID
	 */
	public void setAgentsID(int agentsID) {
		this.agentsID = agentsID;
	}


	/**
	 * @return level
	 */
	public int getLevel() {
		return level;
	}


	/**
	 * @param level 要设置的 level
	 */
	public void setLevel(int level) {
		this.level = level;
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
	 * @return rewardRoomCard
	 */
	public int getRewardRoomCard() {
		return rewardRoomCard;
	}


	/**
	 * @param rewardRoomCard 要设置的 rewardRoomCard
	 */
	public void setRewardRoomCard(int rewardRoomCard) {
		this.rewardRoomCard = rewardRoomCard;
	}


	public int getCreateGameSetMax() {
		return createGameSetMax;
	}


	public void setCreateGameSetMax(int createGameSetMax) {
		this.createGameSetMax = createGameSetMax;
	}
}
