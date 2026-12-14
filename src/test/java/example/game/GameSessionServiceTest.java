package example.game;

public final class GameSessionServiceTest {
    public static void main(String[] args) throws Exception {
        GameDomain.ModerationQueue queue = new GameDomain.ModerationQueue();
        queue.closeSession("session-old");
        int[] revocations = {0};
        GameSessionService service = new GameSessionService(new GameSessionService.Sessions() {
            public String refresh(String token) { if (!token.equals("refresh-old")) throw new AssertionError(); return "session-new"; }
            public void revoke(String id) { if (!id.equals("session-old")) throw new AssertionError(); revocations[0]++; }
        }, queue);
        String result = service.rotateForLiveEvent("session-old", "refresh-old");
        if (!result.equals("session-new") || revocations[0] != 1) throw new AssertionError("closed sessions must be revoked after rotation");
        System.out.println("PASS: closed session is rotated and revoked once");
    }
}
