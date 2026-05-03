package ioc;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.lang.reflect.Constructor;
import java.util.*;
import java.util.Deque;
import java.util.ArrayDeque;

public class ApplicationContext {
    private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();
    private final Map<String, Object> singletons = new HashMap<>();
    private final ThreadLocal<Deque<String>> creationStack = ThreadLocal.withInitial(ArrayDeque::new);

    public ApplicationContext(String xmlPath) throws Exception {
        loadDefinitions(xmlPath);
    }

    private void loadDefinitions(String xmlPath) throws Exception {
        File f = new File(xmlPath);
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        Document doc = dBuilder.parse(f);
        doc.getDocumentElement().normalize();

        NodeList comps = doc.getElementsByTagName("component");
        for (int i = 0; i < comps.getLength(); i++) {
            Node n = comps.item(i);
            if (n.getNodeType() != Node.ELEMENT_NODE) continue;
            Element e = (Element) n;
            String id = e.getAttribute("id");
            String cls = e.getAttribute("class");
            boolean primary = "true".equalsIgnoreCase(e.getAttribute("primary"));
            BeanDefinition bd = new BeanDefinition(id, cls, primary);

            NodeList args = e.getElementsByTagName("constructor-arg");
            for (int j = 0; j < args.getLength(); j++) {
                Node an = args.item(j);
                if (an.getNodeType() != Node.ELEMENT_NODE) continue;
                Element ae = (Element) an;
                String ref = ae.getAttribute("ref");
                if (ref != null && !ref.isEmpty()) bd.addConstructorArgRef(ref);
            }

            // parse property elements for setter injection
            NodeList props = e.getElementsByTagName("property");
            for (int j = 0; j < props.getLength(); j++) {
                Node pn = props.item(j);
                if (pn.getNodeType() != Node.ELEMENT_NODE) continue;
                Element pe = (Element) pn;
                String name = pe.getAttribute("name");
                String ref = pe.getAttribute("ref");
                if (name != null && !name.isEmpty() && ref != null && !ref.isEmpty()) {
                    bd.addProperty(name, ref);
                }
            }

            definitions.put(id, bd);
        }
    }

    public <T> T getBean(Class<T> type) {
        List<String> candidates = new ArrayList<>();
        for (Map.Entry<String, BeanDefinition> e : definitions.entrySet()) {
            try {
                Class<?> cls = Class.forName(e.getValue().getClassName());
                if (type.isAssignableFrom(cls)) candidates.add(e.getKey());
            } catch (ClassNotFoundException ex) {
                throw new RuntimeException(ex);
            }
        }

        if (candidates.isEmpty()) throw new RuntimeException("No bean found for type " + type.getName());
        if (candidates.size() == 1) return type.cast(getBean(candidates.get(0)));

        // multiple candidates -> prefer primary
        for (String id : candidates) {
            if (definitions.get(id).isPrimary()) return type.cast(getBean(id));
        }

        // fallback to first
        return type.cast(getBean(candidates.get(0)));
    }

    public Object getBean(String id) {
        if (singletons.containsKey(id)) return singletons.get(id);
        BeanDefinition bd = definitions.get(id);
        if (bd == null) throw new RuntimeException("No such bean: " + id);

        Deque<String> stack = creationStack.get();
        if (stack.contains(id)) {
            StringBuilder sb = new StringBuilder();
            for (String s : stack) sb.append(s).append(" -> ");
            sb.append(id);
            throw new ioc.CyclicDependencyException("Cyclic dependency detected: " + sb.toString());
        }

        stack.push(id);
        try {
            Object inst = createBean(bd);
            singletons.put(id, inst);
            return inst;
        } finally {
            stack.pop();
        }
    }

    private Object createBean(BeanDefinition bd) {
        try {
            Class<?> cls = Class.forName(bd.getClassName());

            // If constructor args explicitly provided in config, use them (resolve by id)
            if (!bd.getConstructorArgRefs().isEmpty()) {
                List<Object> args = new ArrayList<>();
                for (String ref : bd.getConstructorArgRefs()) {
                    args.add(getBean(ref));
                }
                for (Constructor<?> ctor : cls.getConstructors()) {
                    if (ctor.getParameterCount() == args.size()) {
                        Object inst = ctor.newInstance(args.toArray());
                        // apply property setters if any
                        applyProperties(bd, inst);
                        return inst;
                    }
                }
                throw new RuntimeException("No matching constructor for bean " + bd.getId());
            }

            // No explicit args: try to find a constructor and resolve args by type
            Constructor<?>[] ctors = cls.getConstructors();
            // prefer constructor with most parameters
            Arrays.sort(ctors, Comparator.comparingInt((Constructor<?> c) -> c.getParameterCount()).reversed());
            for (Constructor<?> ctor : ctors) {
                Class<?>[] ptypes = ctor.getParameterTypes();
                Object[] args = new Object[ptypes.length];
                boolean ok = true;
                for (int i = 0; i < ptypes.length; i++) {
                    try {
                        args[i] = getBean(ptypes[i]);
                    } catch (Exception ex) {
                        ok = false;
                        break;
                    }
                }
                if (ok) {
                    Object inst = ctor.newInstance(args);
                    applyProperties(bd, inst);
                    return inst;
                }
            }

            // no-arg constructor
            Object inst = cls.getDeclaredConstructor().newInstance();
            applyProperties(bd, inst);
            return inst;
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void applyProperties(BeanDefinition bd, Object inst) {
        if (bd.getProperties().isEmpty()) return;
        Class<?> cls = inst.getClass();
        for (Map.Entry<String, String> e : bd.getProperties().entrySet()) {
            String prop = e.getKey();
            String ref = e.getValue();
            Object value = getBean(ref);
            // setter name: set + capitalized prop
            String setterName = "set" + Character.toUpperCase(prop.charAt(0)) + prop.substring(1);
            try {
                // find method with single parameter compatible with value type
                for (java.lang.reflect.Method m : cls.getMethods()) {
                    if (!m.getName().equals(setterName)) continue;
                    if (m.getParameterCount() != 1) continue;
                    Class<?> ptype = m.getParameterTypes()[0];
                    if (ptype.isAssignableFrom(value.getClass())) {
                        m.invoke(inst, value);
                        break;
                    }
                }
            } catch (Exception ex) {
                throw new RuntimeException("Failed to set property '" + prop + "' on bean " + bd.getId(), ex);
            }
        }
    }
}
