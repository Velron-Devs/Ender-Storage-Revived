package velrondevs.endersolutions.lib.capability;

import velrondevs.endersolutions.lib.quack.util.SneakyUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CapabilityCache {

    private final SideCache[] cache;

    private @Nullable ServerLevel level;
    private @Nullable BlockPos pos;
    private int moveCookie;

    public CapabilityCache() {
        cache = new SideCache[7];
        for (int i = 0; i < cache.length; i++) {
            cache[i] = new SideCache();
        }
    }

    public CapabilityCache(ServerLevel level, BlockPos pos) {
        this();
        setLevelPos(level, pos);
    }

    public void setLevelPos(ServerLevel level, BlockPos pos) {
        clear();
        this.level = level;
        this.pos = pos;
        this.moveCookie++;
    }

    public void clear() {
        for (SideCache sideCache : cache) {
            sideCache.cache.clear();
            sideCache.listener = null;
        }
    }

    public <T> T getCapabilityOr(BlockCapability<T, Direction> capability, Direction to, T default_) {
        T ret = getCapability(capability, to);
        if (ret == null) return default_;

        return ret;
    }

    public <T> @Nullable T getCapability(BlockCapability<T, @Nullable Direction> capability, Direction to) {
        return getCapability(capability, to, to.getOpposite());
    }

    public <T, C> @Nullable T getCapability(BlockCapability<T, C> capability, Direction to, C ctx) {
        Objects.requireNonNull(capability, "Null capability.");
        if (level == null || pos == null) return null;

        SideCache sideCache = cache[idxForDir(to)];
        CacheKey key = new CacheKey(capability, ctx);
        CacheValue<T> val = SneakyUtils.unsafeCast(sideCache.cache.get(key));
        if (val != null) return val.obj;

        BlockPos there = pos.relative(to);
        T obj;
        if (level.isLoaded(there)) {
            obj = level.getCapability(capability, there, ctx);
            sideCache.addListener(there);
        } else {
            obj = null;
        }
        sideCache.cache.put(key, new CacheValue<>(obj));
        return obj;
    }

    private static int idxForDir(@Nullable Direction dir) {
        return dir == null ? 6 : dir.ordinal();
    }

    private final class SideCache {

        private final Map<CacheKey, CacheValue<?>> cache = new HashMap<>();
        private @Nullable ICapabilityInvalidationListener listener;

        public void addListener(BlockPos pos) {
            if (listener != null) return;
            if (level == null) throw new RuntimeException("Level is null?? What?");

            listener = new ICapabilityInvalidationListener() {
                private final int cookie = moveCookie;

                @Override
                public boolean onInvalidate() {
                    if (cookie != moveCookie) return false;

                    cache.clear();
                    return true;
                }
            };
            level.registerCapabilityListener(pos, listener);
        }
    }

    private record CacheKey(BlockCapability<?, ?> capability, @Nullable Object context) { }

    private record CacheValue<T>(@Nullable T obj) { }

}
