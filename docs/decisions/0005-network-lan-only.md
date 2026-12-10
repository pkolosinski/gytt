# 0005: Network — Personal Wi-Fi (LAN) Only for v1

## Context

GYST is a private, self-hosted app with strict constraints: zero third-party runtime dependencies, no personal data sent to third parties, and no exposure of the home server or home IP to the public internet.

Over the public internet, reaching a home server behind NAT requires either opening a port on the home router (exposing the home IP) or routing through a publicly reachable relay (a self-hosted VPS or a third-party service).

## Options

1. **Personal Wi-Fi (LAN) only for v1** — Zero open ports, zero relays, zero third-party services. Android works offline away from home via PowerSync SQLite and syncs automatically when back on home Wi-Fi.
2. **Outbound encrypted tunnel via own VPS (WireGuard / Headscale / reverse SSH)** — Hides home IP and keeps personal data end-to-end encrypted, but requires renting and maintaining a VPS (~€4/mo) and running a VPN client on Android.
3. **Hosted Tailscale** — End-to-end encrypted data, but introduces a third-party coordination plane and login provider.
4. **Direct home port (WireGuard / SSH / Caddy)** — Exposes home public IP and requires non-CGNAT ISP + router port forwarding.

## Decision

Operate GYST on **personal Wi-Fi (LAN) only for v1**—no remote access, no public internet exposure, no VPS, and no third-party network services.

- The Ktor server and PowerSync Service bind to the local network only.
- Android uses its local PowerSync SQLite database while away from home and syncs automatically upon reconnecting to personal Wi-Fi.
- The server URL in Android is configurable so transport changes later require no app rewrite.

## Consequences

- **Pros:** Strictly satisfies zero third-party runtime dependencies and zero public exposure; zero extra infrastructure or VPN client overhead for v1.
- **Cons:** Phones do not sync while on cellular or away from home Wi-Fi until back on home Wi-Fi.
- **Reversibility:** Because Ktor and PowerSync speak standard HTTP/WebSocket, adding remote access later (e.g., an outbound WireGuard/Caddy tunnel via a VPS when multi-user accounts are introduced) is an infrastructure addition rather than an app rewrite.
