package com.ddm.server.business.global.arena.abs;

/**
 * 比赛场工厂
 * @author Administrator
 *
 */
public abstract class ArenaCreator {  
    //创建一个产品对象，其输入参数类型可以自行设置  
    public abstract <T extends BaseArenaGame> T createProduct(Class<?> clazz);  
}  