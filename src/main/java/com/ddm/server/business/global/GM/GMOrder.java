package com.ddm.server.business.global.GM;

public class GMOrder {
	
//	/**
//	 * 增加房卡
//	 * @param player 用户
//	 * @param reqString 触发事件："Give me ** roomCard."
//	 * @return 
//	 */
//	public void GMAddroomCard ( Player player, String reqString ) {
//		
//		if(player.getName().substring(0, 4).equals("[GM]")){
//			if(reqString.split("\\s+")[0].equals("Give")&&reqString.split("\\s+")[1].equals("me")){
//				int RoomCard =0;
//				PrizeType prizeType =null;
//				int before = player.getPlayerBO().getRoomCard();
//				int finalValue = before;
//				
//				if(reqString.split("\\s+")[3].equals("roomCard."))
//					prizeType = PrizeType.RoomCard;
//				
//				for(int i = 1 ;i<reqString.split("\\s+").length;i++){
//					if(reqString.split("\\s+")[i-1].equals("me")&&reqString.split("\\s+")[i+1].equals("roomCard."))
//						RoomCard = Integer.valueOf(reqString.split("\\s+")[i]);
//					
//				}
//				try {
//					if(prizeType!=null){
//						CommLogD.info("GM玩家增加房卡，房卡数目为："+ RoomCard+"张。");
//						finalValue = Math.min(RefDataMgr.getFactor("Hero_Max_Crystal",999999999), before + RoomCard);
//						player.getPlayerBO().saveRoomCard(finalValue);
//						CommLogD.info("GM玩家增加房卡成功。");
//						
//					}
//				} catch (Exception e) {
//					CommLogD.error("GM玩家充值失败！");
//				}
//			}
//			else {
//				CommLogD.error("GM玩家充值房卡数目有误！");
//			}
//		}
//		else{
//			CommLogD.error("该玩家不是GM玩家。");
//		}
//		
//	}
//	
//	/**
//	 * 清除房卡操作
//	 * @param player 用户
//	 * @param count 扣除房卡数量
//	 * @return
//	 */
//	public void DeleteroomCard (Player player, int count ){
//
//		if(player.getName().substring(0, 4).equals("[GM]")){
//			try {
//				CommLogD.info("GM玩家"+player.getName()+"扣除房卡数目为："+count+"张。");
//				int before = player.getPlayerBO().getRoomCard();
//				int finalValue = Math.min(RefDataMgr.getFactor("Hero_Max_Crystal",999999999), before - count);
//				player.getPlayerBO().saveRoomCard(finalValue);
//				CommLogD.info("GM玩家"+player.getName()+"扣除房卡成功。");
//				
//			} catch (Exception e) {
//				CommLogD.error("房卡扣除信息有误，请确认玩家信息和房卡扣除信息。");
//			}
//			
//		}
//		else{
//			CommLogD.error("非GM玩家，房卡扣除失败！");
//		}
//	}
	
}
