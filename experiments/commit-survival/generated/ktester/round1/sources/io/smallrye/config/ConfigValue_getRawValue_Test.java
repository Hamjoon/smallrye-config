import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;

class ConfigValueLowerConfigSource implements ConfigSource {

    private final Map<String, String> properties = new HashMap<>();

    @Override
    public Set<String> getPropertyNames() {
        return properties.keySet();
    }

    @Override
    public String getValue(String propertyName) {
        return properties.get(propertyName);
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override
    public int getOrdinal() {
        return 900;
    }

    /**
     * Returns an unmodifiable view of the stored properties.
     * This satisfies the {@link ConfigSource#getProperties()} contract.
     */
    @Override
    public Map<String, String> getProperties() {
        return Collections.unmodifiableMap(properties);
    }
}
