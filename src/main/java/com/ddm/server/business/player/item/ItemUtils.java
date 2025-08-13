package com.ddm.server.business.player.item;

import com.ddm.common.cenum.PrizeType;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefUniformItem;

import java.util.HashMap;
import java.util.Map;

public class ItemUtils {

    private static Map<PrizeType, Map<Integer, Integer>> uniformitems;

    static {
        uniformitems = new HashMap<>();
        RefContainer<RefUniformItem> container = RefDataMgr.getAll(RefUniformItem.class);
        for (RefUniformItem ref : container.values()) {
            Map<Integer, Integer> items = uniformitems.get(ref.Type);
            if (items == null) {
                items = new HashMap<>();
                uniformitems.put(ref.Type, items);
            }
            items.put(ref.ItemID, ref.id);
        }
    }

    public static int getUniformId(PrizeType type, int itemId) {
        Map<Integer, Integer> items = uniformitems.get(type);
        if (items == null) {
            return 0;
        }
        if (items.size() == 0) {
            return items.values().iterator().next();
        }
        Integer item = items.get(itemId);
        if (item == null) {
            return 0;
        }
        return item;
    }

    public static RefUniformItem getRefUniformItem(PrizeType type, int itemId) {
        Map<Integer, Integer> items = uniformitems.get(type);
        if (items == null || items.size() == 0) {
            return null;
        }
        Integer item = items.get(itemId);
        if (item == null) {
            return null;
        }
        return RefDataMgr.get(RefUniformItem.class, item);
    }
}
