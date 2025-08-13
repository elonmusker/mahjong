package com.ddm.server.business.player.item;

import com.ddm.common.cenum.PrizeType;

public interface IItemFilter<Item> {

    PrizeType getType();

    boolean isFiltered(Item item);
}
