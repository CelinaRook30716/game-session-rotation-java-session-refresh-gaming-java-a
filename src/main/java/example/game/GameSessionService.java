package example.game;

import java.io.IOException;

final class GameSessionService {
    interface Sessions {
        String refresh(String refreshToken) throws Exception;
        void revoke(String sessionId) throws Exception;
    }

    private final Sessions sessions;
    private final GameDomain.ModerationQueue moderation;

    GameSessionService(Sessions sessions, GameDomain.ModerationQueue moderation) {
        this.sessions = sessions;
        this.moderation = moderation;
    }

    String rotateForLiveEvent(String sessionId, String refreshToken) throws Exception {
        String rotatedSession = sessions.refresh(refreshToken);
        if (moderation.shouldRevoke(sessionId)) sessions.revoke(sessionId);
        return rotatedSession;
    }
}
