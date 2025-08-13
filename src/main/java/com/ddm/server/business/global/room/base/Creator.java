package com.ddm.server.business.global.room.base;

import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;

public abstract class Creator {  
    //创建一个产品对象，其输入参数类型可以自行设置  
    public abstract <T extends RoomDelegateAbstract<T>> T createProduct(Class<T> clazz);  
}  