package com.ddm.server.business.player.feature;

import com.ddm.server.business.player.Player;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月21日
 */
public class PlayerItem extends Feature {

    public PlayerItem(Player data) {
        super(data);
    }

    @Override
    public void loadDB() {
    }

//    public boolean check(int uniformID, int count) {
//        return check(uniformID, count, null);
//    }
//
//    public boolean check(int uniformID, int count, IItemFilter<?> filter) {
//        RefUniformItem ref = RefDataMgr.get(RefUniformItem.class, uniformID);
//        if (ref == null) {
//            return false;
//        }
//        return check(ref.Type, ref.ItemID, count, filter);
//    }
//
//    public boolean check(PrizeType type, int itemID, int count) {
//        return check(type, itemID, count, null);
//    }
//
//    @SuppressWarnings({ "rawtypes", "unchecked" })
//    public boolean check(PrizeType type, int itemID, int count, IItemFilter<?> filter) {
//        // type -> ilogic
//        Class<? extends Feature> clazz = ItemContainerTable.getItemLogic(type);
//        if (clazz != null) {
//            IUniItemContainer iContainer = (IUniItemContainer) player.getFeature(clazz);
//            return iContainer.check(itemID, count, filter);
//        } else {
//            return player.getFeature(PlayerCurrency.class).check(type, count,0);
//        }
//    }
//
//    public boolean check(List<Integer> uniformIDList, List<Integer> countList) {
//        for (int i = 0; i < uniformIDList.size() && i < countList.size(); ++i) {
//            int uniformid = uniformIDList.get(i);
//            int count = countList.get(i);
//            if (!check(uniformid, count)) {
//                return false;
//            }
//        }
//        return true;
//    }
//
//    public boolean check(List<Integer> uniformIDList, List<Integer> countList, IItemFilter<?>... filter) {
//        Map<PrizeType, IItemFilter<?>> map = mapFilter(filter);
//
//        for (int i = 0; i < uniformIDList.size() && i < countList.size(); ++i) {
//            int uniformid = uniformIDList.get(i);
//            int count = countList.get(i);
//            RefUniformItem ref = RefDataMgr.get(RefUniformItem.class, uniformid);
//            if (ref == null) {
//                return false;
//            }
//            if (!check(ref.Type, ref.ItemID, count, map.get(ref.Type))) {
//                return false;
//            }
//        }
//        return true;
//    }
//
//    public boolean check(List<UniformItem> list) {
//        for (UniformItem uniformItem : list) {
//            if (!check(uniformItem.getUniformId(), uniformItem.getCount())) {
//                return false;
//            }
//        }
//        return true;
//    }
//
//    public boolean check(List<UniformItem> list, IItemFilter<?>... filter) {
//        Map<PrizeType, IItemFilter<?>> map = mapFilter(filter);
//
//        for (UniformItem uniformItem : list) {
//            int uniformid = uniformItem.getUniformId();
//            int count = uniformItem.getCount();
//            RefUniformItem ref = RefDataMgr.get(RefUniformItem.class, uniformid);
//            if (ref == null) {
//                return false;
//            }
//            if (!check(ref.Type, ref.ItemID, count, map.get(ref.Type))) {
//                return false;
//            }
//        }
//        return true;
//    }
//
//    public boolean check(Reward reward) {
//        return this.check(reward.merge());
//    }
//
//    public boolean check(Reward reward, IItemFilter<?>... filter) {
//        return this.check(reward.merge(), filter);
//    }
//
//    private void consumeLog(PrizeType type, int itemID, int count, ItemFlow reason) {
//        RefUniformItem item = ItemUtils.getRefUniformItem(type, itemID);
//        if (item == null) {
//            return;
//        }
//    }
//
//    public void consume(int uniformID, int count, ItemFlow reason) {
//        consume(uniformID, count, reason, null);
//    }
//
//    public void consume(int uniformID, int count, ItemFlow reason, IItemFilter<?> filter) {
//        RefUniformItem ref = RefDataMgr.get(RefUniformItem.class, uniformID);
//        if (ref == null) {
//            return;
//        }
//        consume(ref.Type, ref.ItemID, count, reason, filter);
//    }
//
//    public void consume(PrizeType type, int itemID, int count, ItemFlow reason) {
//        consume(type, itemID, count, reason, null);
//    }
//
//    @SuppressWarnings({ "unchecked", "rawtypes" })
//    public void consume(PrizeType type, int itemID, int count, ItemFlow reason, IItemFilter<?> filter) {
//        // type -> ilogic
//        Class<? extends Feature> clazz = ItemContainerTable.getItemLogic(type);
//        if (clazz != null) {
//            IUniItemContainer iContainer = (IUniItemContainer<?>) player.getFeature(clazz);
//            iContainer.consume(itemID, count, reason, filter);
//            consumeLog(type, itemID, count, reason);
//        } else {
//            player.getFeature(PlayerCurrency.class).consume(type, count, reason,-1,0,ResOpType.Lose);
//        }
//    }
//
//    public void consume(List<Integer> uniformIDList, List<Integer> countList, ItemFlow reason) {
//        for (int i = 0; i < uniformIDList.size() && i < countList.size(); ++i) {
//            int uniformid = uniformIDList.get(i);
//            int count = countList.get(i);
//            consume(uniformid, count, reason);
//        }
//    }
//
//    public void consume(List<Integer> uniformIDList, List<Integer> countList, ItemFlow reason, IItemFilter<?>... filter) {
//        Map<PrizeType, IItemFilter<?>> map = mapFilter(filter);
//
//        for (int i = 0; i < uniformIDList.size() && i < countList.size(); ++i) {
//            int uniformid = uniformIDList.get(i);
//            int count = countList.get(i);
//            RefUniformItem ref = RefDataMgr.get(RefUniformItem.class, uniformid);
//            if (ref == null) {
//                continue;
//            }
//            consume(ref.Type, ref.ItemID, count, reason, map.get(ref.Type));
//        }
//    }
//
//    public void consume(List<UniformItem> list, ItemFlow reason) {
//        for (UniformItem uniformItem : list) {
//            int uniformid = uniformItem.getUniformId();
//            int count = uniformItem.getCount();
//            consume(uniformid, count, reason);
//        }
//    }
//
//    public void consume(List<UniformItem> list, ItemFlow reason, IItemFilter<?>... filter) {
//        Map<PrizeType, IItemFilter<?>> map = mapFilter(filter);
//
//        for (UniformItem uniformItem : list) {
//            int uniformid = uniformItem.getUniformId();
//            int count = uniformItem.getCount();
//            RefUniformItem ref = RefDataMgr.get(RefUniformItem.class, uniformid);
//            if (ref == null) {
//                continue;
//            }
//            consume(ref.Type, ref.ItemID, count, reason, map.get(ref.Type));
//        }
//    }
//
//    public void consume(Reward reward, ItemFlow reason) {
//        this.consume(reward.merge(), reason);
//    }
//
//    public void consume(Reward reward, ItemFlow reason, IItemFilter<?>... filter) {
//        this.consume(reward.merge(), reason, filter);
//    }
//
//    public boolean checkAndConsume(int uniformID, int count, ItemFlow reason) {
//        if (!check(uniformID, count)) {
//            return false;
//        }
//        consume(uniformID, count, reason);
//        return true;
//    }
//
//    public boolean checkAndConsume(int uniformID, int count, ItemFlow reason, IItemFilter<?> filter) {
//        if (!check(uniformID, count, filter)) {
//            return false;
//        }
//        consume(uniformID, count, reason, filter);
//        return true;
//    }
//
//    public boolean checkAndConsume(PrizeType type, int itemID, int count, ItemFlow reason) {
//        if (!check(type, itemID, count)) {
//            return false;
//        }
//        consume(type, itemID, count, reason);
//        return true;
//    }
//
//    public boolean checkAndConsume(PrizeType type, int itemID, int count, ItemFlow reason, IItemFilter<?> filter) {
//        if (!check(type, itemID, count, filter)) {
//            return false;
//        }
//        consume(type, itemID, count, reason, filter);
//        return true;
//    }
//
//    public boolean checkAndConsume(List<Integer> uniformIDList, List<Integer> countList, ItemFlow reason) {
//        if (!check(uniformIDList, countList)) {
//            return false;
//        }
//        consume(uniformIDList, countList, reason);
//        return true;
//    }
//
//    public boolean checkAndConsume(List<Integer> uniformIDList, List<Integer> countList, ItemFlow reason, IItemFilter<?>... filter) {
//        if (!check(uniformIDList, countList, filter)) {
//            return false;
//        }
//        consume(uniformIDList, countList, reason, filter);
//        return true;
//    }
//
//    public boolean checkAndConsume(List<UniformItem> list, ItemFlow reason) {
//        if (!check(list)) {
//            return false;
//        }
//        consume(list, reason);
//        return true;
//    }
//
//    public boolean checkAndConsume(List<UniformItem> list, ItemFlow reason, IItemFilter<?>... filter) {
//        if (!check(list, filter)) {
//            return false;
//        }
//        consume(list, reason, filter);
//        return true;
//    }
//
//    public boolean checkAndConsume(Reward reward, ItemFlow reason) {
//        List<UniformItem> list = reward.merge();
//        if (!check(list)) {
//            return false;
//        }
//        consume(list, reason);
//        return true;
//    }
//
//    public boolean checkAndConsume(Reward reward, ItemFlow reason, IItemFilter<?>... filter) {
//        List<UniformItem> list = reward.merge();
//        if (!check(list, filter)) {
//            return false;
//        }
//        consume(list, reason, filter);
//        return true;
//    }
//
//    public Map<PrizeType, IItemFilter<?>> mapFilter(IItemFilter<?>... filter) {
//        Map<PrizeType, IItemFilter<?>> map = new HashMap<>();
//        for (IItemFilter<?> f : filter) {
//            map.put(f.getType(), f);
//        }
//        return map;
//    }
//
//    public int gain(int uniformID, int count, ItemFlow reason) {
//        RefUniformItem ref = RefDataMgr.get(RefUniformItem.class, uniformID);
//        if (ref == null) {
//            return 0;
//        }
//        return gain(ref.Type, ref.ItemID, count, reason);
//    }
//
//    public int gain(PrizeType type, int itemID, int count, ItemFlow reason) {
//    	
//        CommLogD.info("PlayerItem gain() type:{},itemID:{},count:{},reason:{}", type,itemID,count,reason);
//
//    	
//        Class<? extends Feature> clazz = ItemContainerTable.getItemLogic(type);
//        if (clazz != null) {
//            IUniItemContainer<?> iContainer = (IUniItemContainer<?>) player.getFeature(clazz);
//            return iContainer.gain(itemID, count, reason);
//        } else {
//            return player.getFeature(PlayerCurrency.class).gain(type, count, reason,-1,0,ResOpType.None);
//        }
//    }
//
//    public Reward gain(List<Integer> uniformIDList, List<Integer> countList, ItemFlow reason) {
//        Reward rtn = new Reward();
//        for (int i = 0; i < uniformIDList.size() && i < countList.size(); ++i) {
//            int gained = gain(uniformIDList.get(i), countList.get(i), reason);
//            if (gained != 0) {
//                rtn.add(new UniformItem(uniformIDList.get(i), gained));
//            }
//        }
//        return rtn;
//    }
//
//    /**
//     * @param reward
//     * @param reason
//     * @return
//     */
//    public Reward gain(Reward reward, ItemFlow reason) {
//        Iterator<UniformItem> iterator = reward.iterator();
//        while (iterator.hasNext()) {
//            UniformItem item = iterator.next();
//            int gained = gain(item.getUniformId(), item.getCount(), reason);
//            if (gained == 0) {
//                iterator.remove();
//            } else {
//                item.setCount(gained);
//            }
//        }
//        return reward;
//    }
}