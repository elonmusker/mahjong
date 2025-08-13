package com.ddm.server.business.global.arena;

import com.ddm.server.business.global.arena.abs.ArenaCreator;
import com.ddm.server.business.global.arena.abs.BaseArenaGame;

/**
 * 比赛场创建工程
 * @author Administrator
 *
 */
public class ArenaConcreteCreator extends ArenaCreator {  
  

	@SuppressWarnings("unchecked")
	@Override
	public <T extends BaseArenaGame> T createProduct(Class<?> clazz) {
		BaseArenaGame baseRoom = null;  
        try {  
        	baseRoom = (BaseArenaGame) Class.forName(clazz.getName()).newInstance();  
        } catch (Exception e) { //异常处理  
            e.printStackTrace();  
        }  
        return (T) baseRoom;  
	}


} 