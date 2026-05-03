package ioc;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class BeanDefinition {
    private final String id;
    private final String className;
    private final boolean primary;
    private final List<String> constructorArgRefs = new ArrayList<>();
    private final Map<String, String> properties = new LinkedHashMap<>();

    public BeanDefinition(String id, String className, boolean primary) {
        this.id = id;
        this.className = className;
        this.primary = primary;
    }

    public String getId() {
        return id;
    }

    public String getClassName() {
        return className;
    }

    public boolean isPrimary() {
        return primary;
    }

    public List<String> getConstructorArgRefs() {
        return constructorArgRefs;
    }

    public void addConstructorArgRef(String ref) {
        this.constructorArgRefs.add(ref);
    }

    public Map<String, String> getProperties() {
        return properties;
    }

    public void addProperty(String name, String ref) {
        properties.put(name, ref);
    }
}
