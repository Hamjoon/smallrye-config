package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConfigMappingContext_getRootsMap_9_SBTest {

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void testGetRootsMap() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a ConfigMappingContext with mocked collaborators
        // --------------------------------------------------------------------
        Config configMock = Mockito.mock(Config.class);
        ConfigMapping mappingMock = Mockito.mock(ConfigMapping.class);
        ConfigMapping.NamingStrategy namingStrategy = ConfigMapping.NamingStrategy.KEBAB_CASE;

        ConfigMappingContext context = new ConfigMappingContext(configMock, mappingMock, namingStrategy);

        // --------------------------------------------------------------------
        // Arrange – build a synthetic roots map and inject it via reflection
        // --------------------------------------------------------------------
        // Use raw types to avoid dealing with the internal ConfigMappingObject class
        Map syntheticRoots = new HashMap<>();

        Map<String, Object> innerMap = new HashMap<>();
        Object dummyValue = new Object();
        innerMap.put("dummyKey", dummyValue);

        syntheticRoots.put(String.class, innerMap);

        // Inject the map into the private 'roots' field
        Field rootsField = ConfigMappingContext.class.getDeclaredField("roots");
        rootsField.setAccessible(true);
        rootsField.set(context, syntheticRoots);

        // --------------------------------------------------------------------
        // Act – retrieve the roots map from the context
        // --------------------------------------------------------------------
        // The actual return type is Map<Class<?>, Map<String, ConfigMappingObject>>
        // We cast to a wildcard map for the purpose of the test.
        Map<Class<?>, Map<String, ?>> returnedRoots = (Map) context.getRootsMap();

        // --------------------------------------------------------------------
        // Assert – the returned map should be the same instance we injected
        // --------------------------------------------------------------------
        assertSame("The returned roots map should be the same instance that was injected",
                syntheticRoots, returnedRoots);

        // Additional sanity checks using Hamcrest matchers
        assertThat(returnedRoots, hasKey(String.class));
        assertThat(returnedRoots.get(String.class), hasKey("dummyKey"));
        assertSame("The inner map should contain the dummy value we put in",
                dummyValue, returnedRoots.get(String.class).get("dummyKey"));
    }
}
