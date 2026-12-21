package com.qa.execution.platform.sharding;

import java.util.List;
import org.junit.platform.engine.FilterResult;
import org.junit.platform.engine.TestDescriptor;
import org.junit.platform.engine.UniqueId;
import org.junit.platform.launcher.PostDiscoveryFilter;

public final class ShardFilter implements PostDiscoveryFilter {

    private final int shardCount;
    private final int shardIndex;

    public ShardFilter() {
        this(
                Integer.parseInt(System.getProperty("shard.count", "1")),
                Integer.parseInt(System.getProperty("shard.index", "1")));
    }

    public ShardFilter(int shardCount, int shardIndex) {
        if (shardCount < 1 || shardIndex < 1 || shardIndex > shardCount) {
            throw new IllegalArgumentException(
                    "Invalid shard configuration: " + shardIndex + "/" + shardCount);
        }

        this.shardCount = shardCount;
        this.shardIndex = shardIndex;
    }

    @Override
    public FilterResult apply(TestDescriptor descriptor) {

        if (shardCount == 1) {
            return FilterResult.included("Sharding disabled");
        }

        String key = findShardKey(descriptor);

        if (key == null) {
            return FilterResult.included("Structural container");
        }

        int assignedShard = Math.floorMod(key.hashCode(), shardCount) + 1;

        return assignedShard == shardIndex
                ? FilterResult.included("Assigned to current shard")
                : FilterResult.excluded("Assigned to another shard");
    }

    private String findShardKey(TestDescriptor descriptor) {

        List<UniqueId.Segment> segments = descriptor.getUniqueId().getSegments();

        for (int i = 0; i < segments.size(); i++) {

            UniqueId.Segment segment = segments.get(i);

            if (!"engine".equals(segment.getType())) {
                continue;
            }

            if ("junit-jupiter".equals(segment.getValue()) && i + 1 < segments.size()) {

                return "jupiter:" + segments.get(i + 1).getValue();
            }

            if ("cucumber".equals(segment.getValue()) && descriptor.isTest()) {

                return "cucumber:" + segments.subList(i + 1, segments.size());
            }
        }

        return null;
    }
}
