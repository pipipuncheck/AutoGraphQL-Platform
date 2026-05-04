package org.example.auth.util;

import org.springframework.stereotype.Service;

@Service
public class PathManager {

    public String getKeyCloakAddress(String URL) {
        return "http://keycloak:8080" + URL;
    }
}
