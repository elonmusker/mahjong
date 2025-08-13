package com.ddm.common.proto.c2s.cclass;



/**
 * 玩家房间战绩
 * @author Huaxing
 *
 */
public class PlayerGiveRoomCardRecord {
    private long createTime; //赠送时间
    private long  givePlayerID; //赠送者ID
    private long  receiverPlayerID; //接受者ID
//    private String msgInfo; //赠送正文
    private int giveRoomCard; //赠送房卡数量
	public long getCreateTime() {
		return createTime;
	}
	public void setCreateTime(long createTime) {
		this.createTime = createTime;
	}
	public long getGivePlayerID() {
		return givePlayerID;
	}
	public void setGivePlayerID(long givePlayerID) {
		this.givePlayerID = givePlayerID;
	}
	public long getReceiverPlayerID() {
		return receiverPlayerID;
	}
	public void setReceiverPlayerID(long receiverPlayerID) {
		this.receiverPlayerID = receiverPlayerID;
	}
//	public String getMsgInfo() {
//		return msgInfo;
//	}
//	public void setMsgInfo(String msgInfo) {
//		this.msgInfo = msgInfo;
//	}
	public int getGiveRoomCard() {
		return giveRoomCard;
	}
	public void setGiveRoomCard(int giveRoomCard) {
		this.giveRoomCard = giveRoomCard;
	}





}
