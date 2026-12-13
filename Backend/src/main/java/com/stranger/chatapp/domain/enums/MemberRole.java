package com.stranger.chatapp.domain.enums;

public enum MemberRole {
    ADMIN,
    MEMBER,
    OWNER;

    public boolean canManageMembers() {
        return this == OWNER || this == ADMIN;
    }
}
