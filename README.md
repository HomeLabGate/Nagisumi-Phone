# Nagisumi Phone

A quiet, permission-free phone keypad for Android 13 and later. An optional app from
the Nagisumi family. This is a **source preview**, not a replacement for your Phone app.

Enter a number and tap **Open in Phone app**. Nagisumi sends only that number to your
current Android dialer, which decides what to display. You have to press Call there.
If no current dialer can handle the request, Nagisumi shows an error instead of choosing
another app. No account, network, contacts, SMS, microphone or call-log access is used.
The keypad holds a number only in memory and clears it after handing it off.

English and Persian labels are included. The keypad shape stays familiar in RTL and
digits follow the display locale. Local and international formats use up to 15 digits;
MMI/USSD service codes, pauses, extensions and URI parameters are not accepted.

## Build

Use Java 17+ and Android SDK 37.2 with the checked-in Gradle wrapper:

```sh
./gradlew :apps:phone:testDebugUnitTest :apps:phone:lintDebug :apps:phone:assembleDebug
```

This builds the separate `app.nagisumi.phone.debug` package. The production package ID is
`app.nagisumi.phone`. This repository contains no signing material or built binaries.

## What this is not

No default dialer role, incoming or in-call UI, emergency call routing, contacts,
favorites, recents, or direct calls. Use Android's Phone app or its emergency interface
for emergency calls. The system dialer can save phone data according to its own settings;
Nagisumi does not access that data.

See [validation and roadmap](docs/design/PHONE_PREVIEW.md). Source is GPL-3.0-or-later;
see [LICENSE](LICENSE), [NOTICE](NOTICE), and [third-party notices](THIRD_PARTY_NOTICES.md).
