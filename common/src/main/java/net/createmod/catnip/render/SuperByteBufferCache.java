package net.createmod.catnip.render;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

public class SuperByteBufferCache {
	private static final SuperByteBufferCache INSTANCE = new SuperByteBufferCache();

	public static SuperByteBufferCache getInstance() {
		return INSTANCE;
	}

	protected final Map<Compartment<?>, Cache<Object, SuperByteBuffer>> caches = new HashMap<>();

	public synchronized void registerCompartment(Compartment<?> compartment) {
		caches.put(compartment, CacheBuilder.newBuilder()
			.<Object, SuperByteBuffer>removalListener(n -> {
				if (n.getValue() != null) {
					n.getValue().delete();
				}
			})
			.build());
	}

	public synchronized void registerCompartment(Compartment<?> compartment, long ticksUntilExpired) {
		caches.put(compartment, CacheBuilder.newBuilder()
			.expireAfterAccess(ticksUntilExpired * 50, TimeUnit.MILLISECONDS)
			.<Object, SuperByteBuffer>removalListener(n -> {
				if (n.getValue() != null) {
					n.getValue().delete();
				}
			})
			.build());
	}

	public <T> SuperByteBuffer get(Compartment<T> compartment, T key, Callable<SuperByteBuffer> callable) {
		Cache<Object, SuperByteBuffer> cache = caches.get(compartment);
		if (cache == null) {
			registerCompartment(compartment);
			cache = caches.get(compartment);
		}
		try {
			return cache.get(key, callable);
		} catch (ExecutionException e) {
			throw new RuntimeException("Unable to populate Buffer Cache for key: " + key + " <" + key.getClass().getSimpleName() + ">", e);
		}
	}

	public <T> void invalidate(Compartment<T> compartment, T key) {
		Cache<Object, SuperByteBuffer> cache = caches.get(compartment);
		if (cache != null) {
			cache.invalidate(key);
		}
	}

	public void invalidate(Compartment<?> compartment) {
		Cache<Object, SuperByteBuffer> cache = caches.get(compartment);
		if (cache != null) {
			cache.invalidateAll();
		}
	}

	public void invalidate() {
		caches.forEach((compartment, cache) -> cache.invalidateAll());
	}

	public static class Compartment<T> {}
}
