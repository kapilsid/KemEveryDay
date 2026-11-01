# Google Play release guide

Everything Play Console asks for, with the answers that match version 1.0.1 (version code 2).

## 1. Create the upload key (once)

Play App Signing holds the real app-signing key; you only keep an upload key. Create it and keep a backup somewhere safe — if it is lost you must ask Google to reset it.

```bash
mkdir -p keystore
keytool -genkeypair -v -keystore keystore/kemistri-everyday.jks -alias kemistri-everyday -keyalg RSA -keysize 2048 -validity 10000
```

Then copy `keystore.properties.example` to `keystore.properties` and fill in the passwords. Both the keystore and `keystore.properties` are git-ignored.

## 2. Build the bundle

```bash
./gradlew testDebugUnitTest bundleRelease
```

Upload `app/build/outputs/bundle/release/app-release.aab`. `bundleRelease` refuses to run until `keystore.properties` is valid. For every later upload, raise `versionCode` (and usually `versionName`) in `app/build.gradle.kts`.

The release build uses R8 code shrinking and resource shrinking. Play Console also asks for the deobfuscation file: upload `app/build/outputs/mapping/release/mapping.txt` with the same release.

## 3. Privacy policy URL

Use the EdBetter mobile privacy page: https://www.edbetter.uk/mobile-privacy/

That page must name Kemistri Everyday and disclose Firebase, Google AdMob and mediated ad partners. `docs/privacy-policy.html` has app-specific wording you can copy.

## 4. Store listing

| Field | Source |
| --- | --- |
| App name (30 chars) | `app/src/main/playstore/listing/en-GB/title.txt` |
| Short description (80 chars) | `app/src/main/playstore/listing/en-GB/short-description.txt` |
| Full description (4000 chars) | `app/src/main/playstore/listing/en-GB/full-description.txt` |
| App icon 512×512 | `app/src/main/playstore/listing-assets/icon_512.png` |
| Feature graphic 1024×500 | `app/src/main/playstore/listing-assets/feature_graphic_1024x500.png` |
| Phone screenshots (2–8) | `app/src/main/playstore/screenshots/1_home.png` … `5_streak_calendar.png` |
| Release notes | `app/src/main/playstore/release-notes/1.0.1.txt` |

Suggested category: **Education** (or Games › Educational). Default language: English (United Kingdom).

Tablet screenshots are only needed if you want the app featured on tablets; the app is portrait-only and phone-first.

## 5. App content answers

**Data safety** (the app shows Google AdMob ads)

- Does your app collect or share any of the required user data types? **Yes.**
- Is all user data encrypted in transit? **Yes.**
- Deletion request: optional; no accounts exist.
- Data types: **Approximate location**, **Device or other IDs**, **App interactions** (purposes: Advertising or marketing, Analytics, Fraud prevention) and **Crash logs**, **Diagnostics** (purposes: Analytics, Fraud prevention). Each is collected and shared, not ephemeral, and required.
- Advertising ID: **Yes**, for Analytics, Advertising or marketing, and Fraud prevention, security and compliance.

**Ads:** Yes, the app contains ads.

**App access:** All functionality is available without special access or login.

**Content rating (IARC questionnaire):** Category "Game" or "Reference/Education". No violence, sexual content, profanity, controlled substances, gambling, user interaction, location sharing or purchases. The Everyday Chemistry cards mention ordinary household chemistry with safety notes; answer "No" to drugs/alcohol/tobacco questions. Expected rating: PEGI 3 / Everyone.

**Target audience:** see the decision below.

**News app:** No. **COVID-19 contact tracing:** No. **Government app:** No. **Financial features:** None. **Health:** No.

## 6. Decision: target age groups

- **13 and over (chosen):** keeps the app outside Google Play's Families policy requirements while the content review is finished.
- **Including under-13s:** do not select this without first changing the ad configuration and completing the Families policy review.

## 7. Testing track

New personal developer accounts must run a **closed test with at least 12 testers for 14 consecutive days** before production access is granted. Organisation accounts skip this. Start with Internal testing to check the upload, then a Closed test.

## Pre-launch notes

- Target SDK is 36, above Play's current minimum.
- The README production gates (Room schema, expert content review, mission reachability simulation) are product-quality items, not Play requirements.

## AdMob IDs

Debug builds use Google's test IDs and release builds use the Kemistri Everyday production IDs. `bundleRelease` refuses to build if the release values are changed back to test IDs. Make sure https://www.edbetter.uk/app-ads.txt lists the AdMob, Unity, InMobi and Pangle authorized-seller lines shown by their dashboards.

## Mediation launch checklist

The app bundles Google Mobile Ads 25.5.0 plus the current compatible Unity, InMobi and Pangle adapters. Code integration alone does not turn on network demand. Before rollout:

1. Create or select Kemistri Everyday in each provider dashboard and create an Android **interstitial bidding** placement.
2. In AdMob, use the existing Kemistri Everyday interstitial mediation group and add these bidding mappings:
   - Unity Ads: **Game ID + Placement ID**
   - InMobi (SDK): **Account ID + Placement ID**
   - Pangle US, KR and ROW: **App ID + Ad Placement ID** for every region you want to serve
3. Add Unity Ads, InMobi and Pangle DSP to both the European regulations and US state regulations ad-partner lists in AdMob Privacy & messaging.
4. Add every provider's personalized authorized-seller lines to `https://www.edbetter.uk/app-ads.txt`.
5. Use Ad Inspector single-source testing for all three bidding sources, then disable provider test modes before production.

Record the dashboard identifiers here before mapping them in AdMob (do not put API secrets in the repository):

| Provider | Kemistri Everyday identifiers |
| --- | --- |
| Unity | Game ID: `800416898` · Interstitial Placement ID: `BP_Interstitial_Android` |
| InMobi | Account ID: `911d552e2d904eaea89b0e63346b926c` · App Key: `10000249412` · Interstitial Placement ID: `10000860020` |
| Pangle | App ID: `8923107` · Interstitial Ad Placement ID: `983810864` (`KE_Interstitial`) |

Do not map Pangle placement `983785341` (`kemistri_interstitial_main`): it belongs to the main Kemistri app. Unity's Organization core ID `5774146496717` and Stats API Key are not required for the bidding mapping.
