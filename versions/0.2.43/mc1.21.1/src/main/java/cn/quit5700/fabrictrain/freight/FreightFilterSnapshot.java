package cn.quit5700.fabrictrain.freight;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.*;

/** Transmits each item ID once, even when it is selected for many cars. */
public final class FreightFilterSnapshot {
    private FreightFilterSnapshot() {}

    public static void write(JsonObject snapshot, List<Set<String>> rules) {
        Map<String, Integer> palette = new LinkedHashMap<>();
        for (var rule : rules)
            for (String id : rule)
                palette.computeIfAbsent(id, key -> palette.size());
        var ids = new JsonArray();
        palette.keySet().forEach(ids::add);
        snapshot.add("filter_items", ids);

        var rows = new JsonArray();
        for (var rule : rules) {
            var mask = new BitSet(palette.size());
            rule.forEach(id -> mask.set(palette.get(id)));
            rows.add(Base64.getEncoder().encodeToString(mask.toByteArray()));
        }
        snapshot.add("filters", rows);
    }

    public static List<Set<String>> read(JsonObject snapshot) {
        var result = new ArrayList<Set<String>>();
        var palette = snapshot.getAsJsonArray("filter_items");
        for (var row : snapshot.getAsJsonArray("filters")) {
            var selected = new HashSet<String>();
            if (palette == null) {
                for (var id : row.getAsJsonArray()) selected.add(id.getAsString());
            } else {
                var mask = BitSet.valueOf(Base64.getDecoder().decode(row.getAsString()));
                for (int i = mask.nextSetBit(0); i >= 0 && i < palette.size(); i = mask.nextSetBit(i + 1))
                    selected.add(palette.get(i).getAsString());
            }
            result.add(selected);
        }
        return result;
    }
}
