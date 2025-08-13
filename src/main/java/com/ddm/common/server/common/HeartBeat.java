package com.ddm.common.server.common;


public class HeartBeat {

//    private static boolean started = false;
//
//    public static void start() {
//        if (started) {
//            return;
//        }
//        String url = Config.GmHeartBeatAddr();
//        if (url == null || url.isEmpty() || url.indexOf("//////") != -1) {
//            return;
//        }
//
//        SyncTaskManager.task(new SyncTask() {
//            @Override
//            public void run() {
//                try {
//                    GMParam param = new GMParam();
//                    param.put("world_id", Integer.getInteger("world_sid", 0));
//                    HttpUtils.NotifyGM(url, param);
//                } catch (Exception e) {
//                    CommLogD.error("给GM后台发送心跳包发生错误", e);
//                }
//                SyncTaskManager.task(this, 10 * 1000);
//            }
//        });
//    }
}
