package example.game;

public final class RefreshRotationExample {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        if (args.length != 1 || args[0].isBlank()) throw new IllegalArgumentException("user_id argument is required");
        SessionBoundaryClient client = new SessionBoundaryClient(java.net.http.HttpClient.newHttpClient(), key);
        String created = client.createSession(args[0]);
        String sessionId = SessionBoundaryClient.value(created, "session_id");
        String refreshToken = SessionBoundaryClient.value(created, "refresh_token");
        GameDomain.ModerationQueue queue = new GameDomain.ModerationQueue();
        queue.closeSession(sessionId);
        GameSessionService service = new GameSessionService(new GameSessionService.Sessions() {
            public String refresh(String token) throws Exception { return client.refreshSession(token); }
            public void revoke(String id) throws Exception { client.revokeSession(id); }
        }, queue);
        String rotated = service.rotateForLiveEvent(sessionId, refreshToken);
        System.out.println("rotated session=" + SessionBoundaryClient.value(rotated, "session_id"));
    }
}
