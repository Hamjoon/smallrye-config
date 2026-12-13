package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import io.smallrye.config.ConfigMapping.NamingStrategy;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getNameBuilder_Test {

    @Mock
    SmallRyeConfig mockConfig;

    @Mock
    SmallRyeConfigBuilder.MappingBuilder mockMappingBuilder;

    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // Stub the mapping builder to avoid NPEs in the constructor logic
        when(mockMappingBuilder.getMappingsInstances()).thenReturn(Collections.emptyMap());
        when(mockMappingBuilder.getMappings()).thenReturn(Collections.emptySet());
        // Create the context under test
        context = new ConfigMappingContext(mockConfig, mockMappingBuilder);
    }

    @Test
    void getNameBuilder_returnsSameInstanceOnRepeatedCalls() {
        StringBuilder first = context.getNameBuilder();
        StringBuilder second = context.getNameBuilder();
        assertSame(first, second, "getNameBuilder should return the same StringBuilder instance each time");
    }

    @Test
    void getNameBuilder_isInitiallyEmpty() {
        StringBuilder sb = context.getNameBuilder();
        assertEquals(0, sb.length(), "The StringBuilder returned by getNameBuilder should be initially empty");
    }

    @Test
    void modificationsToReturnedBuilderAreVisibleOnSubsequentCalls() {
        StringBuilder sb1 = context.getNameBuilder();
        sb1.append("test-value");
        StringBuilder sb2 = context.getNameBuilder();
        assertEquals("test-value", sb2.toString(), "Changes made to the StringBuilder should be reflected in subsequent calls");
    }

    @Test
    void differentContextsHaveDifferentBuilders() {
        ConfigMappingContext other = new ConfigMappingContext(mockConfig, mockMappingBuilder);
        StringBuilder sb1 = context.getNameBuilder();
        StringBuilder sb2 = other.getNameBuilder();
        assertNotSame(sb1, sb2, "Each ConfigMappingContext should have its own StringBuilder instance");
        assertEquals(0, sb1.length(), "Builder of first context should be initially empty");
        assertEquals(0, sb2.length(), "Builder of second context should be initially empty");
    }

    @Test
    void applyPrefixDoesNotAffectNameBuilder() {
        context.applyPrefix("my.prefix");
        StringBuilder sb = context.getNameBuilder();
        assertEquals(0, sb.length(), "applyPrefix should not modify the internal StringBuilder");
    }

    @Test
    void applyNamingStrategyDoesNotAffectNameBuilder() {
        context.applyNamingStrategy(NamingStrategy.KEBAB_CASE);
        StringBuilder sb = context.getNameBuilder();
        assertEquals(0, sb.length(), "applyNamingStrategy should not modify the internal StringBuilder");
    }

    @Test
    void applyBeanStyleGettersDoesNotAffectNameBuilder() {
        context.applyBeanStyleGetters(Boolean.TRUE);
        StringBuilder sb = context.getNameBuilder();
        assertEquals(0, sb.length(), "applyBeanStyleGetters should not modify the internal StringBuilder");
    }

    @Test
    void concurrentAccessReturnsSameBuilderInstance() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        Set<StringBuilder> results = ConcurrentHashMap.newKeySet();
        Runnable task = () -> {
            try {
                // wait for the signal to start
                startLatch.await();
                results.add(context.getNameBuilder());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        };
        IntStream.range(0, threadCount).forEach(i -> executor.submit(task));
        // let all threads proceed
        startLatch.countDown();
        // wait for all to finish
        doneLatch.await();
        executor.shutdownNow();
        assertEquals(1, results.size(), "All threads should receive the same StringBuilder instance");
    }

    @Test
    void builderRetainsLargeAppendedContent() {
        StringBuilder sb = context.getNameBuilder();
        String large = "a".repeat(10_000);
        sb.append(large);
        StringBuilder sbAgain = context.getNameBuilder();
        assertSame(sb, sbAgain, "Builder reference must stay the same after large append");
        assertEquals(10_000, sbAgain.length(), "Builder length should reflect the 10,000‑character append");
        assertEquals(large, sbAgain.toString(), "Builder content must match the appended large string");
    }

    @Test
    void setLengthBeyondCurrentCreatesNullChars() {
        StringBuilder sb = context.getNameBuilder();
        // Initially empty, set length to 5
        sb.setLength(5);
        assertEquals(5, sb.length(), "Builder length should be 5 after setLength(5)");
        // All newly created characters are the null character '\0'
        for (int i = 0; i < 5; i++) {
            assertEquals('\0', sb.charAt(i), "New characters after setLength should be '\\0'");
        }
    }

    @Test
    void trimToSizeDoesNotChangeReferenceOrContent() {
        StringBuilder sb = context.getNameBuilder();
        sb.append("trim-test");
        sb.trimToSize();
        StringBuilder sbAgain = context.getNameBuilder();
        assertSame(sb, sbAgain, "trimToSize must not replace the StringBuilder instance");
        assertEquals("trim-test", sbAgain.toString(), "Content must remain unchanged after trimToSize");
    }

    @Test
    void clearBuilderAndReuse() {
        StringBuilder sb = context.getNameBuilder();
        sb.append("some text");
        // clear the builder
        sb.setLength(0);
        StringBuilder sbAgain = context.getNameBuilder();
        assertSame(sb, sbAgain, "Clearing the builder should not replace the instance");
        assertEquals(0, sbAgain.length(), "Builder should be empty after clear");
    }
}