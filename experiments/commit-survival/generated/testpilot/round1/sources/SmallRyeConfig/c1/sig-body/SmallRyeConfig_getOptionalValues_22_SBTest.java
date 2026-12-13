package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_22_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Build a config with two comma‑separated properties
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addKeyValue("my.list", "alpha,beta,gamma")
                .addKeyValue("my.numbers", "10,20,30")
                .build();

        // Factory that creates an ArrayList with the expected size
        IntFunction<ArrayList<String>> stringListFactory = size -> new ArrayList<>(size);
        IntFunction<ArrayList<Integer>> intListFactory = size -> new ArrayList<>(size);

        // 1. Retrieve a present list of Strings
        Optional<ArrayList<String>> optStrings = config.getOptionalValues(
                "my.list", String.class, stringListFactory);
        assertTrue("String list should be present", optStrings.isPresent());
        List<String> strings = optStrings.get();
        assertEquals("String list size", 3, strings.size());
        assertEquals("First element", "alpha", strings.get(0));
        assertEquals("Second element", "beta", strings.get(1));
        assertEquals("Third element", "gamma", strings.get(2));

        // 2. Retrieve a present list of Integers (conversion from String)
        Optional<ArrayList<Integer>> optInts = config.getOptionalValues(
                "my.numbers", Integer.class, intListFactory);
        assertTrue("Integer list should be present", optInts.isPresent());
        List<Integer> ints = optInts.get();
        assertEquals("Integer list size", 3, ints.size());
        assertEquals(Integer.valueOf(10), ints.get(0));
        assertEquals(Integer.valueOf(20), ints.get(1));
        assertEquals(Integer.valueOf(30), ints.get(2));

        // 3. Missing property should yield Optional.empty()
        Optional<ArrayList<String>> missing = config.getOptionalValues(
                "non.existent", String.class, stringListFactory);
        assertFalse("Missing property should return empty Optional", missing.isPresent());
    }
}
