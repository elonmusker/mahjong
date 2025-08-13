package com.ddm.common.server.cache;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

import java.net.URL;

/**
 * Created by Huaxing on 2016/11/18.
 */
public class EhcacheUtil {

    private static final String path = "/ehcache-setting.xml";
    private static final String CAHEC_NAME = "baseCache";
    private URL url;

    private CacheManager manager;

    private static EhcacheUtil ehCache;

    private EhcacheUtil(String path) {
        url = getClass().getResource(path);
        manager = CacheManager.create(url);
        
    }

    public static EhcacheUtil getInstance() {
        if (ehCache== null) {
            ehCache= new EhcacheUtil(path);
        }
        return ehCache;
    }

   
    
    public void put(String cacheName, String key, Object value) {
        Cache cache = manager.getCache(cacheName);
        Element element = new Element(key, value);
        cache.put(element);
    }

    public void put(String key,Object value) {
        Cache cache = manager.getCache(CAHEC_NAME);
        Element element = new Element(key, value);
        cache.put(element);
    }
    
    public Object getValue(String key) {
        Cache cache = manager.getCache(CAHEC_NAME);
        Element element = cache.get(key);
        return element == null ? null : element.getObjectValue();
    }
    
    public Object get(String cacheName, String key) {
        Cache cache = manager.getCache(cacheName);
        Element element = cache.get(key);
        return element == null ? null : element.getObjectValue();
    }

    public Cache get(String cacheName) {
        return manager.getCache(cacheName);
    }

    public void remove(String cacheName, String key) {
        Cache cache = manager.getCache(cacheName);
        cache.remove(key);
    }
    public void remove(String key) {
        Cache cache = manager.getCache(CAHEC_NAME);
        cache.remove(key);
    }
}