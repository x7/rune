package me.x7.rune.util;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Reflect {

    private static final Map<String, Method> METHODS = new ConcurrentHashMap<>();

    private Reflect() {
    }

    public static boolean exists(String type) {
        return type(type) != null;
    }

    public static Class<?> type(String name) {
        try {
            return Class.forName(name);
        } catch(ClassNotFoundException | LinkageError e) {
            return null;
        }
    }

    private static Method find(Class<?> type, String name, Object[] params) {
        StringBuilder key = new StringBuilder(type.getName() + "#" + name);
        for(Object param : params) {
            key.append('#').append(param == null ? "" : param.getClass().getName());
        }

        return find(type, name, params, key.toString());
    }

    private static Method find(Class<?> type, String name, Object[] params, String key) {
        Method known = METHODS.get(key);
        if(known != null) {
            return known;
        }

        for(Class<?> at = type; at != null; at = at.getSuperclass()) {
            Method found = declared(at, name, params);
            if(found != null) {
                METHODS.put(key, found);
                return found;
            }
        }

        return null;
    }

    private static boolean fits(Method method, String name, Object[] params) {
        if(!method.getName().equals(name) || method.getParameterCount() != params.length) {
            return false;
        }

        for(int i = 0; i < params.length; i++) {
            Class<?> wanted = method.getParameterTypes()[i];
            if(params[i] != null && !wanted.isPrimitive() && !wanted.isInstance(params[i])) {
                return false;
            }
        }

        return true;
    }

    private static Method declared(Class<?> type, String name, Object[] params) {
        for(Method method : type.getDeclaredMethods()) {
            if(fits(method, name, params) && open(method)) {
                return method;
            }
        }

        for(Class<?> parent : type.getInterfaces()) {
            Method found = declared(parent, name, params);
            if(found != null) {
                return found;
            }
        }

        return null;
    }

    private static boolean open(Method method) {
        try {
            method.setAccessible(true);

            return true;
        } catch(RuntimeException e) {
            return false;
        }
    }

    public static Object call(Object target, String name, Object... params) {
        return invoke(target.getClass(), target, name, params);
    }

    public static Object callStatic(Class<?> type, String name, Object... params) {
        return invoke(type, null, name, params);
    }

    private static Object invoke(Class<?> type, Object target, String name, Object... params) {
        Method method = find(type, name, params);
        if(method == null) {
            throw new IllegalStateException("No " + name + " in " + type.getName());
        }

        try {
            return method.invoke(target, params);
        } catch(ReflectiveOperationException e) {
            throw new IllegalStateException(e.getCause() == null ? e : e.getCause());
        }
    }
}
