package net.fz.security;

import java.util.Set;

public record User(String name, Set<Role> roles) { }
