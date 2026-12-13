package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructGroup_2_SBTest {

    // a dummy config‑mapping interface – the actual methods are irrelevant for this test
    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {
        String someValue();
    }

    @Test
    public void testConstructGroup() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // original naming strategy that the context starts with
        NamingStrategy originalStrategy = Mockito.mock(NamingStrategy.class);
        // naming strategy that applyNamingStrategy will return
        NamingStrategy newStrategy = Mockito.mock(NamingStrategy.class);
        // the object that ConfigMappingLoader is supposed to create
        DummyConfig expectedMapping = Mockito.mock(DummyConfig.class);

        // create a ConfigMappingContext that overrides applyNamingStrategy
        ConfigMappingContext context = new ConfigMappingContext() {
            @Override
            protected NamingStrategy applyNamingStrategy(NamingStrategy ns) {
                // ignore the supplied strategy and return the stubbed newStrategy
                return newStrategy;
            }
        };

        // inject the original naming strategy via reflection (the field is private)
        Field nsField = ConfigMappingContext.class.getDeclaredField("namingStrategy");
        nsField.setAccessible(true);
        nsField.set(context, originalStrategy);

        // stub the static ConfigMappingLoader call
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class)) {
            loaderMock.when(() -> ConfigMappingLoader.configMappingObject(DummyConfig.class, context))
                      .thenReturn(expectedMapping);

            // ----- act -----------------------------------------------------------
            DummyConfig actual = context.constructGroup(DummyConfig.class);

            // ----- assert --------------------------------------------------------
            // the returned object must be the one supplied by the loader stub
            assertSame("constructGroup should return the object produced by ConfigMappingLoader",
                       expectedMapping, actual);

            // after the call the context's namingStrategy must have been replaced
            NamingStrategy afterStrategy = (NamingStrategy) nsField.get(context);
            assertSame("applyNamingStrategy should replace the namingStrategy field",
                       newStrategy, afterStrategy);
        }
    }
}
