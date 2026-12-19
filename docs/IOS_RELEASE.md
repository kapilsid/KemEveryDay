# App Store release guide

The iPhone app lives in `iosApp/`. Almost everything it shows comes from `shared/`, the same Kotlin code the
Android app uses, so daily boards, scores and friend challenges are identical on both.

| Folder | What is in it |
| --- | --- |
| `shared/src/commonMain` | Game engine, content, screens, images and text for both apps |
| `shared/src/iosMain` | iPhone versions of saved data, sounds, vibration, voice, reminder and sharing |
| `iosApp/KemistriEveryday` | The Swift app: Firebase, ads, consent, tracking question, icon, Info.plist |
| `iosApp/Configuration` | Bundle ID, version, team and AdMob IDs |

## Run it in the simulator

1. Open `iosApp/KemistriEveryday.xcodeproj` in Xcode 26 or later.
2. Choose an iPhone simulator and press Run. The first build downloads Firebase and Google Mobile Ads and compiles
   the Kotlin code, so it takes several minutes.

Without `GoogleService-Info.plist` the game runs normally, but the online leaderboard and analytics are off.
Debug builds always show Google's test ads.

## Set up once

1. **Apple Developer Program** (paid membership). In Xcode, open *Signing & Capabilities* and choose the team, or put
   the team ID in `iosApp/Configuration/Shared.xcconfig`.
2. **App Store Connect**: create an app with bundle ID `uk.edbetter.kemdaily`.
3. **Firebase** (project `kemistri-everyday`): add an iOS app with the same bundle ID. Save the downloaded
   `GoogleService-Info.plist` in `iosApp/KemistriEveryday/`. Git ignores it.
4. **Firebase App Check**: register the iOS app with *App Attest* and enter the team ID. If App Check is enforced
   before this is done, the iPhone leaderboard will not load.
5. **AdMob**: add an iOS app and one interstitial unit, then put both IDs in `Release.xcconfig`. Archiving stops while
   Google's test IDs are there.
6. **AdMob > Privacy & messaging**: add the iOS app to the European regulations message. Do not also publish an IDFA
   message: the app already shows Apple's tracking question itself, straight after the consent form.
7. **Challenge links**: `https://www.edbetter.uk/.well-known/apple-app-site-association` already serves the Kemistri
   app. Replace it with the version below, which keeps Kemistri and adds this app. Until then the links open the web
   page as usual.

```json
{
  "applinks": {
    "details": [
      {
        "appIDs": ["ZQHNBDS5C7.uk.edbetter.kemistri"],
        "components": [
          { "/": "/kemistri/challenge/*", "comment": "Kemistri friend challenges" },
          { "/": "/kemistri/challenge", "comment": "Kemistri friend challenges" }
        ]
      },
      {
        "appIDs": ["ZQHNBDS5C7.uk.edbetter.kemdaily"],
        "components": [
          { "/": "/everyday/challenge/*", "comment": "Kemistri Everyday friend challenges" },
          { "/": "/everyday/challenge", "comment": "Kemistri Everyday friend challenges" }
        ]
      }
    ]
  }
}
```

## Upload a build

1. Raise `CURRENT_PROJECT_VERSION` (and usually `MARKETING_VERSION`) in `Shared.xcconfig`.
2. In Xcode choose *Any iOS Device*, then *Product > Archive*, then *Distribute App > App Store Connect*.
3. Test it through TestFlight on a real iPhone before submitting. The simulator cannot check vibration, App Attest
   or real ads.

From April 2027 Apple accepts only builds made with Xcode 27 or later.

## App Store Connect answers

**Privacy policy URL:** https://www.edbetter.uk/mobile-privacy/ (it must also mention the iPhone app).

**App privacy.** Data is collected: yes.

| Data type | Purposes | Linked to the user | Used for tracking |
| --- | --- | --- | --- |
| Coarse location (from IP address, by AdMob) | Third-party advertising, analytics | No | Yes |
| Device ID | Third-party advertising, analytics | No | Yes |
| Product interaction | Analytics, third-party advertising | No | Yes |
| Advertising data | Third-party advertising, analytics | No | Yes |
| User ID (anonymous leaderboard ID) | App functionality | Yes | No |
| Gameplay content (leaderboard scores and nickname) | App functionality | Yes | No |
| Crash data | App functionality, analytics | No | No |
| Performance data | Analytics, third-party advertising | No | No |

These are suggested answers. Compare them with Google's current AdMob and Firebase disclosure pages when you submit.

**Age rating:** no objectionable content, contains advertising. Do not choose the Kids category: it does not allow this
kind of advertising.

**Export compliance:** only standard HTTPS encryption, already declared in `Info.plist`.

**Category:** Games > Puzzle, or Education. **Devices:** iPhone only, portrait.

**Listing text and screenshots:** `iosApp/AppStore/`.
