package com.ddm.server.business.player.item;

import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;

public interface IUniItemContainer<ItemType> {

    /**
     * @return 管理的物品类型
     */
    public PrizeType getType();

    /**
     * 判定指定id物品是否满足数量
     * 
     * @param id
     * @param count
     * @param filter
     * @return 条件满足则true，否则false
     */
    public boolean check(int id, int count, IItemFilter<ItemType> filter);

    /**
     * 消耗物品
     *
     * @param itemId
     * @param count
     * @param reason
     * @param filter
     * @return 物品存在且足够返回对应物品,否则返回空
     */
    public ItemType consume(int id, int count, ItemFlow reason, IItemFilter<ItemType> filter);

    /**
     * 获得物品
     * 
     * @param id
     * @param count
     * @param reason
     * @return 返回新物品的引用
     */
    public int gain(int id, int count, ItemFlow reason);
}