package com.zorvyn.ledgercore.entity;

public enum Role {
    VIEWER, // Read-only access to records and summaries
    ANALYST, // Can view all records, insights; no user/record management
    ADMIN // Full access to users, records, and analytics
}