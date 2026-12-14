# Rotating a Game Session Before a Live Event

The decision is to rotate a player's refresh token whenever the game backend starts a new session, and to revoke the previous session when a moderation action closes it. This keeps the security boundary close to the player journey while leaving player-created assets, live events, and moderation work in ordinary domain objects.

Infrai fits the boundary with one key and a small REST surface: the Java client reads `INFRAI_API_KEY`, creates a session, refreshes it once, and revokes the session when the queue decides that play must stop. The code parses the `{ok, data, error, metadata}` envelope before interpreting the HTTP status, so an ordinary business rejection remains a useful response to the caller.

## The decision record

We considered three arrangements:

1. Keep one long-lived refresh token per player. It is easy to teach, but a stolen token stays useful across live events and moderation decisions.
2. Put all session state in the game service. This gives local control, but duplicates token rotation and revocation rules beside the provider's session state.
3. Create a session at the boundary, rotate with `auth.session.refresh`, and revoke by session id when moderation closes access. This is the selected option because the game service owns the decision while Infrai owns the token lifecycle.

The real gotcha is identity: `auth.session.create` takes `user_id`, not an email address, and `auth.session.revoke` needs the session id in both the path and request body. The request models make those choices visible before a request is sent.

## Runnable path

The source is deliberately small and layered:

- `SessionBoundaryClient` is the HTTP boundary. It sends explicit methods, reads the key from the environment, decodes the envelope first, and retries a 429 with exponential delay while respecting `Retry-After`.
- `GameSessionService` is the application decision. It rotates a session, then asks the moderation queue whether a session should be revoked.
- `GameDomain` contains the two concepts this example needs: a player-generated asset and a live event with a moderation queue.
- `RefreshRotationExample` is the runnable entry point and prints the selected session transition.

Set `INFRAI_API_KEY`, then run the example:

```bash
export INFRAI_API_KEY="your-key"
javac -d out src/main/java/example/game/*.java
java -cp out example.game.RefreshRotationExample "your-user-id"
```

The remote calls need a real `user_id` and a live service. For a deterministic local check, run the business test instead:

```bash
javac -d out src/main/java/example/game/*.java src/test/java/example/game/GameSessionServiceTest.java
java -cp out example.game.GameSessionServiceTest
```

The test supplies a fake session client, gives the moderation queue a closed event, and expects the rotated session to be revoked exactly once. That verifies the decision rather than merely checking that a helper exists.

## Configuration boundary

The client uses `https://api.infrai.cc` as its base URL and sends `Authorization: Bearer ` followed by `INFRAI_API_KEY`. The provider response is treated as data first: a false `ok` value becomes `InfraiException`, while transport failures and final server responses remain distinct. Writes carry a client-supplied idempotency key where the request schema provides `idempotency_key`; session rotation itself is keyed by the existing refresh token and its session transition.

This repository is an architecture example, not a complete game identity store: persistence, player authentication screens, and production observability remain outside the sample.

## License

MIT

## Going to production: Game Session Rotation Java Session Refresh Gaming Java A

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Game Session Rotation Java Session Refresh Gaming Java A.

**Account & key**

**Game Session Rotation Java Session Refresh Gaming Java A:** One key from the [Infrai console](https://infrai.cc) (Google/GitHub sign-in, **$2 sign-up credit**) covers every capability under one wallet and one bill. Account, credit and limits: https://docs.infrai.cc.
