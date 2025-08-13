package com.ddm.server.business.global.entity;

import com.google.gson.Gson;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
/**
 * 游戏Json
 * @param <T>
 */
public class GameJson<T> implements Serializable {
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;



	private T gameJson;






	public GameJson(T gameJson) {
		super();
		this.gameJson = gameJson;
	}

	public T getGameJson() {
		return gameJson;
	}

	public void setGameJson(T gameJson) {
		this.gameJson = gameJson;
	}

	public static GameJson<?> fromJson(String json, Class<?> clazz) {
		Gson gson = new Gson();
		Type objectType = type(GameJson.class, clazz);
		return gson.fromJson(json, objectType);
	}

	public String toJson(Class<T> clazz) {
		Gson gson = new Gson();
		Type objectType = type(GameJson.class, clazz);
		return gson.toJson(this, objectType);
	}

	static ParameterizedType type(final Class<?> raw, final Type... args) {
		return new ParameterizedType() {
			public Type getRawType() {
				return raw;
			}

			public Type[] getActualTypeArguments() {
				return args;
			}

			public Type getOwnerType() {
				return null;
			}
		};
	}
}