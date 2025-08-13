package com.ddm.server.business.player.Robot;

import BaseTask.SyncTask.SyncTask;
import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommMath;
import com.ddm.server.business.global.room.GoldKeyMgr;
import com.ddm.server.business.global.room.GoldRoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class RobotMgr {

	private static RobotMgr instance = new RobotMgr();
	private Lock _lock = new ReentrantLock();// 锁对象
	ThreadGroup threadGroup = new ThreadGroup("LYMJ");

	HashMap<Integer, Robot> availableLst = new HashMap<Integer, Robot>();
	HashMap<Integer, Robot> onlineLst = new HashMap<Integer, Robot>();
	int min_entertime = 1;
	int max_entertime = 10;
	int min_entercnt = 1;
	int max_entercnt = 1;
	int mintime = 0;
	int maxtime = 3;
	int mincoin = 10000;
	int maxcoin = 1000000;

	public int limitID = 69010000;

	public static RobotMgr getInstance() {
		return instance;
	}

	public void init() {
		loadRobots("robots.txt");

		SyncTaskManager.task(new SyncTask() {
			@Override
			public void run() {
				Random random = new Random();

				List<String> goldKeys = GoldKeyMgr.getInstance().getAllRoomKeyByGameType();
				for (String key : goldKeys) {
					// 查找房间.
					RoomDelegateAbstract<?> room = GoldRoomMgr.getInstance().getRoomByKeyGold(key);
					if (room != null) {
						// 房间里面的空位
						int emptyPosSize = room.getPosMgr().getEmptyPosSize();
						if (0 < emptyPosSize) {
							int s = random.nextInt(max_entercnt) % (max_entercnt - min_entercnt + 1) + min_entercnt;
							s = s < emptyPosSize ? s : emptyPosSize;
							for (int i = 0; i < s; i++) {
								Robot rber = getRobot();
								if (null != rber) {
									rber.setGold(CommMath.randomInt(room.getMinGold(), room.getMaxGold()));
									rber.enterRoom(key,room.getClassType());
								}
							}
						}
					} else {
						continue;
					}
				}

	
				int s = random.nextInt(max_entertime) % (max_entertime - min_entertime + 1) + min_entertime;
				SyncTaskManager.task(this, s * 1000);// 检测频率
			}
		}, 0);

	}

	public boolean isRobot(Integer pid) {
		if (onlineLst.containsKey(pid)) {
			return true;
		}
		return false;
	}

	public Robot getRobot(int pid) {
		if (this.onlineLst.containsKey(pid)) {
			return this.onlineLst.get(pid);
		}
		return null;
	}

	// ===========================================================================================
	// ===========================================================================================
	// ===========================================================================================
	// ===========================================================================================

	// 载入机器人
	private void loadRobots(String filePath) {
		try {
			String encoding = "GBK";
			File file = new File(filePath);
			if (file.isFile() && file.exists()) { // 判断文件是否存在
				InputStreamReader read = new InputStreamReader(new FileInputStream(file), encoding);// 考虑到编码格式
				BufferedReader bufferedReader = new BufferedReader(read);
				String lineTxt = null;
				int num = 69001000;

				while ((lineTxt = bufferedReader.readLine()) != null) {
					String[] aa = lineTxt.split(";");
					if (lineTxt.contains("entertime")) {
						min_entertime = Integer.parseInt(aa[1]);
						max_entertime = Integer.parseInt(aa[2]);
					} else if (lineTxt.contains("entercount")) {
						min_entercnt = Integer.parseInt(aa[1]);
						max_entercnt = Integer.parseInt(aa[2]);
					} else if (lineTxt.contains("thinktime")) {
						mintime = Integer.parseInt(aa[1]);
						maxtime = Integer.parseInt(aa[2]);
					} else if (lineTxt.contains("coin")) {
						mincoin = Integer.parseInt(aa[1]);
						maxcoin = Integer.parseInt(aa[2]);
					} else {
						if (aa.length >= 2) {
							availableLst.put(num, new Robot(num, aa));
							num++;
						}
					}
				}
				read.close();
				CommLogD.info("机器人加载完成！{}", this.availableLst.size());
			} else {
				System.out.println("找不到机器人文件");
			}
		} catch (Exception e) {
			System.out.println("机器人读取出错");
			e.printStackTrace();
		}
	}

	private Robot getRobot() {
		if (this.availableLst.size() > 0) {
			this._lock.lock();
			Robot randomValue = null;
			try {
				Integer[] keys = availableLst.keySet().toArray(new Integer[0]);
				Random random = new Random();
				Integer randomKey = keys[random.nextInt(keys.length)];
				randomValue = this.availableLst.remove(randomKey);// availableLst.get(randomKey);
				onlineLst.put(randomKey, randomValue);
			} finally {
				this._lock.unlock();	
			}
			return randomValue;
		}
		return null;
	}

	public void freeRobot(int pid) {
		if (this.onlineLst.containsKey(pid)) {
			this._lock.lock();
			try {
				Robot rb = this.onlineLst.remove(pid);
				this.availableLst.put(pid, rb);
			} finally {
				this._lock.unlock();
			}
		}
	}

	public int getThinkTime() {
		Random random = new Random();
		int s = random.nextInt(maxtime) % (maxtime - mintime + 1) + mintime;
		return s * 1000;
	}

}
