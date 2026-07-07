package com.ahmed.devopsassistant.module.user.entity;

/**
 * Application roles. ADMIN has full access including user management;
 * DEVOPS_ENGINEER has incident and monitoring access.
 *
 * Kept as a simple enum (not a DB-driven permissions table) deliberately —
 * two fixed roles don't justify the complexity of a dynamic RBAC schema
 * for this project's scope.
 */
public enum Role {
    ADMIN,
    DEVOPS_ENGINEER
}
