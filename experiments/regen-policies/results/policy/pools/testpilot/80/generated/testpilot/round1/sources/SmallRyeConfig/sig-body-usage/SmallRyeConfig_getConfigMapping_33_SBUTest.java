package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_33_SBUTest {

    // a simple mapping class that also implements ConfigMappingObject so it can be stored in the internal map
    public static class DummyMapping implements ConfigMappingObject {
    }

    @Test
    public void testGetConfigMapping() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a real SmallRyeConfig instance (no sources are required)
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // -----------------------------------------------------------------
        // 2. Spy the config so we can verify delegation when prefix == null
        // -----------------------------------------------------------------
        SmallRyeConfig spyConfig = Mockito.spy(config);
        DummyMapping dummyInstance = new DummyMapping();
        Mockito.doReturn(dummyInstance).when(spyConfig).getConfigMapping(DummyMapping.class);

        // -----------------------------------------------------------------
        // 3. Call the overload with a null prefix – it must delegate to the
        //    single‑argument version and return the same instance.
        // -----------------------------------------------------------------
        Object resultWhenNull = spyConfig.getConfigMapping(DummyMapping.class, null);
        assertSame("When prefix is null the method should delegate to getConfigMapping(Class)",
                dummyInstance, resultWhenNull);
        Mockito.verify(spyConfig, Mockito.times(1))
                .getConfigMapping(DummyMapping.class);

        // -----------------------------------------------------------------
        // 4. Prepare internal state for a non‑null prefix lookup.
        //    We need:
        //      - mappings map containing an entry for DummyMapping.class
        //      - a ConfigValidator that does nothing (to avoid NPE)
        // -----------------------------------------------------------------
        // a) create the inner map: prefix -> ConfigMappingObject
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("existing", dummyInstance); // the object we want to retrieve

        // b) create the outer map: Class -> (prefix -> object)
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        outer.put(DummyMapping.class, inner);

        // c) inject the maps via reflection
        Field mappingsField = SmallRyeConfig.class.getDeclaredField("mappings");
        mappingsField.setAccessible(true);
        mappingsField.set(spyConfig, outer);

        // d) inject a mock ConfigValidator (the method calls validateMapping)
        ConfigValidator validatorMock = Mockito.mock(ConfigValidator.class);
        Field validatorField = SmallRyeConfig.class.getDeclaredField("configValidator");
        validatorField.setAccessible(true);
        validatorField.set(spyConfig, validatorMock);

        // -----------------------------------------------------------------
        // 5. Successful lookup with a valid prefix
        // -----------------------------------------------------------------
        DummyMapping found = spyConfig.getConfigMapping(DummyMapping.class, "existing");
        assertSame("The object stored under the given prefix must be returned", dummyInstance, found);
        // the validator should have been called exactly once
        Mockito.verify(validatorMock, Mockito.times(1))
                .validateMapping(DummyMapping.class, "existing", dummyInstance);

        // -----------------------------------------------------------------
        // 6. Lookup with an unknown prefix – should throw the expected exception
        // -----------------------------------------------------------------
        try {
            spyConfig.getConfigMapping(DummyMapping.class, "unknown");
            fail("Expected a ConfigException because the prefix does not exist");
        } catch (RuntimeException e) {
            // The exact type is a ConfigException produced by ConfigMessages.msg.mappingPrefixNotFound
            // We only assert that the message contains the class name and the missing prefix.
            String msg = e.getMessage();
            assertTrue("Exception message should mention the mapping class name",
                    msg.contains(DummyMapping.class.getName()));
            assertTrue("Exception message should mention the missing prefix",
                    msg.contains("unknown"));
        }
    }
}
