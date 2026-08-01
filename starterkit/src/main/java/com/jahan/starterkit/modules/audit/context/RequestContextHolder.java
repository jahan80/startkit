package com.jahan.starterkit.modules.audit.context;

public class RequestContextHolder {
    private static final ThreadLocal<RequestContext> context = new ThreadLocal<>();

    public static void setContext(RequestContext requestContext) {
        context.set(requestContext);
    }

    public static RequestContext getContext() {
        return context.get();
    }

    public static void clear() {
        context.remove();
    }
}