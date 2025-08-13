package com.ddm.server.business.global.mjbase;

import com.ddm.common.cenum.mj.MJCEnum.MJCType;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;


/**
 * 概率的选择
 * @author Huaxing
 *
 */
public class ChanceSelect {
    static Map<MJCType, Integer> MJCtypeMap = new HashMap<MJCType, Integer>();
    static {
    	MJCtypeMap.put(MJCType.KE, 15);
    	MJCtypeMap.put(MJCType.SHUN, 85);
    	

    }

    

    static Map<Integer, Integer> PlayerFourMap = new HashMap<Integer, Integer>();
    static {
    	PlayerFourMap.put(8, 3);
    	PlayerFourMap.put(5, 8);
    	PlayerFourMap.put(4, 9);
    	PlayerFourMap.put(7, 25);
    	PlayerFourMap.put(6, 32);

    }

    static Map<Integer, Integer> GoodCardMap = new HashMap<Integer, Integer>();
    static {
    	GoodCardMap.put(0, 10);//好牌
    	GoodCardMap.put(1, 6);//普通
    }
    
    
    public static <T> T chanceSelect(Map<T, Integer> keyChanceMap) {
        if (keyChanceMap == null || keyChanceMap.size() == 0)
            return null;

        Integer sum = 0;
        for (Integer value : keyChanceMap.values()) {
            sum += value;
        }
        // 从1开始
        Integer rand = new Random().nextInt(sum) + 1;

        for (Map.Entry<T, Integer> entry : keyChanceMap.entrySet()) {
            rand -= entry.getValue();
            // 选中
            if (rand <= 0) {
                return entry.getKey();
            }
        }
        return null;
    }
    
}
