package com.selfmade.nexus.auth.entity;

public enum Role {
    USER,      // Standard user — read/write own data
    ADMIN,     // Full platform access
    ANALYST,   // Read-only analytics access
    IOT_DEVICE // Machine-to-machine IoT sensor identity
}
