package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSources_negative_Test {

//     private List<ConfigSourceWithPriority> configSourcesWithPriorities;

//     @BeforeEach
    void setupBeforeEach() {
        // Prepare a list containing both a positive‑priority and a negative‑priority source
        configSourcesWithPriorities = new ArrayList<>();
        // A dummy ConfigSource – its behaviour is irrelevant for the current tests
        ConfigSource dummyConfigSource = mock(ConfigSource.class);
        // Positive‑priority source
        SmallRyeConfig.ConfigSourceWithPriority positive = new SmallRyeConfig.ConfigSourceWithPriority() {

            @Override
            public int priority() {
                return 10;
            }

            @Override
            public ConfigSource getSource() {
                return dummyConfigSource;
            }
        };
        configSourcesWithPriorities.add(positive);
        // Negative‑priority source
        SmallRyeConfig.ConfigSourceWithPriority negative = new SmallRyeConfig.ConfigSourceWithPriority() {

            @Override
            public int priority() {
                return -5;
            }

            @Override
            public ConfigSource getSource() {
                return dummyConfigSource;
            }
        };
        configSourcesWithPriorities.add(negative);
    }

//     @Test
//     void testNegativeFlagTrue() {
//         SmallRyeConfigSources sut = new SmallRyeConfigSources(configSourcesWithPriorities, true);
//         assertTrue(sut.negative(), "negative() should return true when constructed with negative = true");
//     }

//     @Test
//     void testNegativeFlagFalse() {
//         SmallRyeConfigSources sut = new SmallRyeConfigSources(configSourcesWithPriorities, false);
//         assertFalse(sut.negative(), "negative() should return false when constructed with negative = false");
//     }
}