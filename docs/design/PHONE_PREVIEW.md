# Nagisumi Phone: keypad preview

The first goal is small: enter an ordinary number, then open the currently designated
Android dialer. Keep the black Nagisumi canvas, accessible controls, safe system insets,
and no hidden actions. The handoff is `ACTION_DIAL`, not `ACTION_CALL` or
`TelecomManager.placeCall`. Android only receives a `tel:` URI assembled from validated ASCII
digits and an optional leading plus, assigned to the package reported by Telecom. Incoming
external Intents are not consumed and the launch activity has no dialer filters.

Do not save numbers in app preferences, databases, logs, Compose saved state or Recents
thumbnails. Nothing is stored after a successful handoff. There is no permission declaration,
system role prompt, SMS access, contacts, call history, or telemetry.

## Verification

- Pure unit tests use the fictional NANP 555-0100 example, plus format and keypad edge cases.
- Before release, inspect the merged manifest and make an A54 debug build. Open it by its
  launcher icon; test English and Persian, display/text scaling, Back, delete, clear, and
  empty/invalid input. Use the fictional number only. **Do not press Call**. Confirm the
  actual device's current dialer opens with the number, never a chooser or a call in progress,
  then return and verify the keypad is clear. Test missing-dialer behavior on a disposable
  emulator, not the user's normal phone.
- No reliance on any short code convention. Ordinary number validation is syntactic,
  not carrier/region verification and not an emergency routing decision.

## Future default-dialer milestone

A separate design/test pass is required before requesting Android's dialer role.
Follow the public [Android default Phone requirements](https://developer.android.com/develop/connectivity/telecom/dialer-app)
and [common dialer Intent guidance](https://developer.android.com/guide/components/intents-common#Phone).
Implement reliable incoming and ongoing call UI using Telecom / `InCallService`,
audio-device switching, notification/focus, multi-SIM behavior, role loss/recovery, and verified
system fallback including emergency routing. Do not test by making a real emergency call.
Add contacts or call history only if their features need them and the permission and
data-handling gates are complete. This preview is independent from that milestone.
