package com.ddm.server.business.player.item;

import BaseCommon.CommClass;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.server.common.CommLogD;
import com.ddm.server.business.player.feature.Feature;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unchecked")
public class ItemContainerTable {

    // <PrizeType, Class>
    private static Map<PrizeType, Class<? extends Feature>> table = new HashMap<>();

    static {
        List<Class<?>> clazzList = CommClass.getAllClassByInterface(IUniItemContainer.class, "business.player.feature");
        for (Class<?> clazz : clazzList) {
            try {
                Method method = clazz.getDeclaredMethod("getType");
                Constructor<?> constructor = clazz.getConstructors()[0];
                PrizeType type = (PrizeType) method.invoke(constructor.newInstance(new Object[] { null }));
                table.put(type, (Class<? extends Feature>) clazz);
            } catch (Exception e) {
                CommLogD.error("[ItemContainerTable]初始化物品管理列表失败", e);
            }
        }
    }

    public static Class<? extends Feature> getItemLogic(PrizeType type) {
        return table.get(type);
    }
}
