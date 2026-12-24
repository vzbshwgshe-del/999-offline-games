# Ads and premium roadmap

## Current status

No ad SDK, billing SDK, in-app purchase flow, or network permission was found in the inspected Android app source. Monetization is therefore planned, not implemented.

## Product model

- Free tier: full access to the current offline game catalog, supported by optional ad placements.
- Premium tier: one-time purchase or subscription decision to be made before implementation; removes ads and may include cosmetic extras, but must not lock core gameplay.
- Gameplay remains available offline. Ads and purchase validation may require connectivity, but must never block launching locally available games.

## Placement rules

1. Never show an ad during active gameplay or over game controls.
2. Prefer a clearly labeled banner/native placement on non-gameplay screens and an optional interstitial only between sessions with conservative frequency caps.
3. Do not reward users with advantages that make core game outcomes unfair.
4. Premium entitlement must immediately hide all ad containers and persist across relaunches.
5. If ad loading fails or the device is offline, collapse the ad area cleanly; do not show a blocking error.

## Implementation sequence

1. Decide product type and pricing for premium (one-time unlock vs subscription).
2. Add a platform-neutral `EntitlementRepository` interface and a no-network default implementation for development.
3. Implement Google Play Billing on Android and StoreKit on iOS behind the entitlement interface.
4. Select an ad provider that supports both platforms; add SDKs and required privacy disclosures only after the provider and account setup are confirmed.
5. Add consent/privacy flows appropriate to the launch regions and the selected ad provider.
6. Add test mode IDs only in debug builds; never commit production secrets or private keys.
7. Test premium restore/purchase flows, ad frequency caps, offline behavior, and failure cases on both platforms.

## Release requirements

- Publish an accurate privacy policy and store privacy disclosures.
- Ensure ads are not requested for premium users.
- Respect applicable consent requirements and child-directed audience rules if relevant.
- Keep the core games playable without internet access.
- Verify purchases can be restored on each platform.
