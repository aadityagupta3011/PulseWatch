package com.pulsewatch.api.security;

public final class Permission {

    public static final String MANAGE_APIS = "hasAnyRole('ADMIN','DEVELOPER')";
    public static final String VIEW_INCIDENTS = "hasAnyRole('ADMIN','DEVELOPER','VIEWER')";
    public static final String VIEW_DASHBOARDS = "hasAnyRole('ADMIN','DEVELOPER','VIEWER')";
    public static final String ADMIN_ONLY = "hasRole('ADMIN')";

    private Permission() {
    }
}
