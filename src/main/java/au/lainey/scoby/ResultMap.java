package au.lainey.scoby;

import java.util.Collections;
import java.util.Map;

public class ResultMap<K, V> {
    private final Map<K, V> map;

    public ResultMap(Map<K, V> map) {
        this.map = map;
    }

    public Result<V> get(K k) {
        return map.containsKey(k) ? Result.ok(map.get(k)) : Result.empty();
    }

    public static <K, V> ResultMap<K, V> resultMap(Map<K, V> map) {
        return new ResultMap<>(Collections.unmodifiableMap(map));
    }
}
