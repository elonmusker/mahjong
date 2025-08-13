/**
 * License THE WORK (AS DEFINED BELOW) IS PROVIDED UNDER THE TERMS OF THIS
 * CREATIVE COMMONS PUBLIC LICENSE ("CCPL" OR "LICENSE"). THE WORK IS PROTECTED
 * BY COPYRIGHT AND/OR OTHER APPLICABLE LAW. ANY USE OF THE WORK OTHER THAN AS
 * AUTHORIZED UNDER THIS LICENSE OR COPYRIGHT LAW IS PROHIBITED.
 *
 * BY EXERCISING ANY RIGHTS TO THE WORK PROVIDED HERE, YOU ACCEPT AND AGREE TO
 * BE BOUND BY THE TERMS OF THIS LICENSE. TO THE EXTENT THIS LICENSE MAY BE
 * CONSIDERED TO BE A CONTRACT, THE LICENSOR GRANTS YOU THE RIGHTS CONTAINED
 * HERE IN CONSIDERATION OF YOUR ACCEPTANCE OF SUCH TERMS AND CONDITIONS.
 *
 */
package com.ddm.common.server.common.utils;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Lists {

	public static <E> List<E> newConcurrentList() {
		return new CopyOnWriteArrayList<>();
	}

	public static <E> List<E> newConcurrentList(Collection<? extends E> c) {
		return new CopyOnWriteArrayList<>(c);
	}

	public static <E> ArrayList<E> newArrayList() {
		return new ArrayList<>();
	}

	public static <E> ArrayList<E> newArrayList(Collection<? extends E> c) {
		return new ArrayList<>(c);
	}

	public static <E> LinkedList<E> newLinkedList() {
		return new LinkedList<>();
	}

	public static <E> LinkedList<E> newLinkedList(Collection<? extends E> c) {
		return new LinkedList<>(c);
	}

	public static <E> HashSet<E> newHashSet() {
		return new HashSet<>();
	}

	public static <E> HashSet<E> newHashSet(Collection<? extends E> c) {
		return new HashSet<>(c);
	}

	/**
	 * 将一个list均分成n个list,主要通过偏移量来实现的
	 * 
	 * @param source
	 * @return
	 */
	public static <T> List<List<T>> averageAssign(List<T> source, int n) {
		List<List<T>> result = new ArrayList<List<T>>();

		while (source.size() > n) {
			List<T> ret = source.subList(0, n);
			source = source.subList(n, source.size());
			result.add(ret);
		}
		if (source.size() <= n) {
			result.add(source);
		}
		return result;
	}
}
