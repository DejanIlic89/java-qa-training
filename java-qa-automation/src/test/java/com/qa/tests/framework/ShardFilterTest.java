package com.qa.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.qa.execution.platform.sharding.ShardFilter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.platform.engine.TestDescriptor;
import org.junit.platform.engine.UniqueId;
import org.junit.platform.engine.support.descriptor.AbstractTestDescriptor;

@Tag("framework")
class ShardFilterTest {

    private static final UniqueId JUPITER_CLASS =
            UniqueId.forEngine("junit-jupiter")
                    .append("class", "com.qa.tests.api.books.BookApiTest");

    private static final UniqueId CUCUMBER_FEATURE =
            UniqueId.forEngine("junit-platform-suite")
                    .append("suite", "com.qa.bdd.runners.RunCucumberTest")
                    .append("engine", "cucumber")
                    .append("feature", "classpath:features/api/books.feature");

    @Test
    void shouldIncludeTestsWhenShardingIsDisabled() {
        ShardFilter filter = new ShardFilter(1, 1);

        assertTrue(
                filter.apply(descriptor(JUPITER_CLASS, TestDescriptor.Type.CONTAINER)).included());

        assertTrue(
                filter.apply(
                                descriptor(
                                        CUCUMBER_FEATURE.append("scenario", "10"),
                                        TestDescriptor.Type.TEST))
                        .included());
    }

    @Test
    void shouldRejectInvalidShardConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new ShardFilter(0, 1));

        assertThrows(IllegalArgumentException.class, () -> new ShardFilter(4, 0));

        assertThrows(IllegalArgumentException.class, () -> new ShardFilter(4, 5));
    }

    @Test
    void shouldAssignJupiterClassToExactlyOneShard() {
        TestDescriptor testClass = descriptor(JUPITER_CLASS, TestDescriptor.Type.CONTAINER);

        assertEquals(1, assignedShards(testClass, 4).size());
    }

    @Test
    void shouldKeepJupiterMethodsOnSameShard() {
        TestDescriptor testClass = descriptor(JUPITER_CLASS, TestDescriptor.Type.CONTAINER);

        TestDescriptor firstMethod =
                descriptor(
                        JUPITER_CLASS.append("method", "createBook()"), TestDescriptor.Type.TEST);

        TestDescriptor secondMethod =
                descriptor(JUPITER_CLASS.append("method", "getBook()"), TestDescriptor.Type.TEST);

        assertEquals(assignedShards(testClass, 4), assignedShards(firstMethod, 4));

        assertEquals(assignedShards(testClass, 4), assignedShards(secondMethod, 4));
    }

    @Test
    void shouldAssignCucumberExamplesToExactlyOneShard() {
        Set<Integer> usedShards = new HashSet<>();

        for (int line = 11; line <= 18; line++) {
            TestDescriptor scenario =
                    descriptor(
                            CUCUMBER_FEATURE
                                    .append("scenario", "8")
                                    .append("example", String.valueOf(line)),
                            TestDescriptor.Type.TEST);

            List<Integer> owners = assignedShards(scenario, 4);

            assertEquals(1, owners.size());
            assertEquals(owners, assignedShards(scenario, 4));

            usedShards.addAll(owners);
        }

        assertTrue(usedShards.size() > 1);
    }

    @Test
    void shouldPreserveCucumberFeatureContainers() {
        TestDescriptor feature = descriptor(CUCUMBER_FEATURE, TestDescriptor.Type.CONTAINER);

        assertEquals(4, assignedShards(feature, 4).size());
    }

    private static List<Integer> assignedShards(TestDescriptor descriptor, int shardCount) {

        return IntStream.rangeClosed(1, shardCount)
                .filter(index -> new ShardFilter(shardCount, index).apply(descriptor).included())
                .boxed()
                .toList();
    }

    private static TestDescriptor descriptor(UniqueId id, TestDescriptor.Type type) {

        return new AbstractTestDescriptor(id, "Test fixture") {

            @Override
            public Type getType() {
                return type;
            }
        };
    }
}
