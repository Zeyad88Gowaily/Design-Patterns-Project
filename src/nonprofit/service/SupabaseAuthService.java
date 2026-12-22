package nonprofit.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import nonprofit.repository.SupabaseException;
import nonprofit.repository.SupabaseRestClient;

public class SupabaseAuthService {
    private final SupabaseRestClient client;

    public SupabaseAuthService(SupabaseRestClient client) {
        this.client = client;
    }

    public AuthSession signIn(String email, String password) {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        return sessionFrom(client.authPost("token?grant_type=password", body));
    }

    public AuthSession signUp(String email, String password) {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        JsonObject response = client.authPost("signup", body);
        if (!response.has("access_token") || response.get("access_token").isJsonNull()) {
            return null;
        }
        return sessionFrom(response);
    }

    public void signOut() {
        try {
            if (client.hasAccessToken()) {
                client.authLogout();
            }
        } finally {
            client.clearAccessToken();
        }
    }

    private AuthSession sessionFrom(JsonObject response) {
        if (!response.has("access_token") || response.get("access_token").isJsonNull()) {
            throw new SupabaseException("Supabase authentication response did not contain an access token.");
        }
        String token = response.get("access_token").getAsString();
        String refreshToken = null;
        if (response.has("refresh_token") && !response.get("refresh_token").isJsonNull()) {
            refreshToken = response.get("refresh_token").getAsString();
        }
        client.setSession(token, refreshToken);
        JsonElement user = response.get("user");
        JsonElement metadata = null;
        if (user != null && user.isJsonObject()) {
            metadata = user.getAsJsonObject().get("app_metadata");
        }
        boolean admin = metadata != null && metadata.isJsonObject()
                && new JsonPrimitive("admin").equals(metadata.getAsJsonObject().get("role"));
        return new AuthSession(token, refreshToken, admin);
    }

    public static class AuthSession {
        private final String accessToken;
        private final String refreshToken;
        private final boolean admin;

        private AuthSession(String accessToken, String refreshToken, boolean admin) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.admin = admin;
        }

        public boolean isAdmin() {
            return admin;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public String getRefreshToken() {
            return refreshToken;
        }
    }
}
