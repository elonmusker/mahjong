package com.ddm.server.business.global.room.base;

import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;

public class ConcreteCreator extends Creator {  
  

	@SuppressWarnings("unchecked")
	@Override
	public <T extends RoomDelegateAbstract<T>> T createProduct(Class<T> clazz) {
		RoomDelegateAbstract<?> baseRoom = null;  
        try {  
        	baseRoom = (RoomDelegateAbstract<?>) Class.forName(clazz.getName()).newInstance();  
        } catch (Exception e) { //异常处理  
            e.printStackTrace();  
        }  
        return (T) baseRoom;  
	}  
} 