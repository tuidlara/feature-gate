package com.arthur.switchboard.security;

import com.arthur.switchboard.entity.Application;

public class ApplicationContext {

    // permite guardar um valor associado à thread atual
    // cada requisição pode ter sua própria aplicação identificada
    private static final ThreadLocal<Application> CURRENT_APPLICATION = new ThreadLocal<>();

    public static void set(Application application) {
        CURRENT_APPLICATION.set(application);
    }

    public static Application get() {
        return CURRENT_APPLICATION.get();
    }

    public static void clear() {
        CURRENT_APPLICATION.remove();
    }
}
