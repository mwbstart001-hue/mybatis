package com.example.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Map 参数构造器
 * 简化 MyBatis Map 参数的构建过程，支持链式调用
 */
public final class MapBuilder {

    private final Map<String, Object> map;

    private MapBuilder() {
        this.map = new HashMap<String, Object>();
    }

    private MapBuilder(int initialCapacity) {
        this.map = new HashMap<String, Object>(initialCapacity);
    }

    public static MapBuilder create() {
        return new MapBuilder();
    }

    public static MapBuilder create(int initialCapacity) {
        return new MapBuilder(initialCapacity);
    }

    public MapBuilder put(String key, Object value) {
        this.map.put(key, value);
        return this;
    }

    public MapBuilder putIfAbsent(String key, Object value) {
        this.map.putIfAbsent(key, value);
        return this;
    }

    public MapBuilder putAll(Map<String, Object> otherMap) {
        if (otherMap != null && !otherMap.isEmpty()) {
            this.map.putAll(otherMap);
        }
        return this;
    }

    public Map<String, Object> build() {
        return this.map;
    }

    public static Map<String, Object> of(String key, Object value) {
        return MapBuilder.create().put(key, value).build();
    }

    public static Map<String, Object> of(String key1, Object value1, String key2, Object value2) {
        return MapBuilder.create()
                .put(key1, value1)
                .put(key2, value2)
                .build();
    }

    public static Map<String, Object> of(String key1, Object value1, String key2, Object value2, 
                                          String key3, Object value3) {
        return MapBuilder.create()
                .put(key1, value1)
                .put(key2, value2)
                .put(key3, value3)
                .build();
    }
}
