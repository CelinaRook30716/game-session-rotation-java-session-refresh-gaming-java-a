package example.game;

import java.util.ArrayDeque;
import java.util.Deque;

final class GameDomain {
    record PlayerAsset(String assetId, String ownerId, String title) {}
    record LiveEvent(String eventId, String title, boolean open) {}

    static final class ModerationQueue {
        private final Deque<String> closedSessions = new ArrayDeque<>();

        void closeSession(String sessionId) {
            closedSessions.addLast(sessionId);
        }

        boolean shouldRevoke(String sessionId) {
            return closedSessions.removeFirstOccurrence(sessionId);
        }
    }

    private GameDomain() {}
}
