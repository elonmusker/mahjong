package com.ddm.server.business.player.Robot;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.server.common.Config;
import com.ddm.server.business.global.room.GoldRoomMgr;

public class Robot implements Runnable {

	private int pid;
	private String name;
	private String url;
	private int sex;
	private int gold;
	


	public Robot(int pid, String[] data) {
		this.pid = pid;
		this.name = data[0];
		this.url = data[1];
	}
	

	public int getPid() {
		return this.pid;
	}

	public String getName() {
		return this.name;
	}

	public String getUrl() {
//		return "http://www.zle.com/headImage/" + this.url;
		return Config.getRobotHeadImageUrl() + this.url;
	}

	public int getSex() {
		return this.sex;
	}

	@Override
	public void run() {
		String name = Thread.currentThread().getName();
		System.out.println("Thread Start【 " + name + "】");
		try {
			doTask();

		} catch (InterruptedException e) {
			System.out.printf("Thread %s: Interrupted\n", name);
			return;
		}
		System.out.println("Thread end " + name);
	}

	private void doTask() throws InterruptedException {
		// Random random = new Random((new Date()).getTime());
		// int value = (int) (random.nextDouble() * 100);
		// System.out.printf("Thread 【%s】: %d\n",
		// Thread.currentThread().getName(), value);
		// TimeUnit.SECONDS.sleep(value);

	}

	
	public void enterRoom(String key,ClassType classType) {
		GoldRoomMgr goldRoomMgr = GoldRoomMgr.getInstance();
		goldRoomMgr.findAndEnterGold(this.getPid(), key);
		
		if (ClassType.PK.equals(classType)){
			goldRoomMgr.getRoomByKeyGold(key).startTrusteeShipTime();
		}
	}


	/**
	 * @return gold
	 */
	public int getGold() {
		return gold;
	}


	/**
	 * @param gold 要设置的 gold
	 */
	public void setGold(int gold) {
		this.gold = gold;
	}

}
