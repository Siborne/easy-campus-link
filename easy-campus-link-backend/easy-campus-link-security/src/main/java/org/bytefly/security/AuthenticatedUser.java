package org.bytefly.security;

import java.util.List;

public record AuthenticatedUser(Long id, String account, List<String> roles) {
}
