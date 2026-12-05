package com.careflow.authentication_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class CareFlowProperties {

    private final Jwt jwt = new Jwt();
    private final Admin admin = new Admin();
    private final Mail mail = new Mail();

    public Jwt getJwt() {
        return jwt;
    }

    public Admin getAdmin() {
        return admin;
    }

    public Mail getMail() {
        return mail;
    }

    public static class Jwt {

        private String secret;
        private long expiration;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpiration() {
            return expiration;
        }

        public void setExpiration(long expiration) {
            this.expiration = expiration;
        }
    }

    public static class Admin {

        private final Bootstrap bootstrap = new Bootstrap();

        public Bootstrap getBootstrap() {
            return bootstrap;
        }

        public static class Bootstrap {

            private boolean enabled;
            private String fullName;
            private String email;
            private String password;

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

            public String getFullName() {
                return fullName;
            }

            public void setFullName(String fullName) {
                this.fullName = fullName;
            }

            public String getEmail() {
                return email;
            }

            public void setEmail(String email) {
                this.email = email;
            }

            public String getPassword() {
                return password;
            }

            public void setPassword(String password) {
                this.password = password;
            }
        }
    }

    public static class Mail {

        private String from;
        private int resetTokenExpirationMinutes = 15;
        private String resetFrontendUrl;

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public int getResetTokenExpirationMinutes() {
            return resetTokenExpirationMinutes;
        }

        public void setResetTokenExpirationMinutes(int resetTokenExpirationMinutes) {
            this.resetTokenExpirationMinutes = resetTokenExpirationMinutes;
        }

        public String getResetFrontendUrl() {
            return resetFrontendUrl;
        }

        public void setResetFrontendUrl(String resetFrontendUrl) {
            this.resetFrontendUrl = resetFrontendUrl;
        }
    }
}