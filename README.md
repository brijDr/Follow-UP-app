# Follow UP

Android app to track PostPilot customers and the money side of the business:
who is on the free demo, who has paid and how much, and which customer runs
which version on which PC.

Everything is entered by hand and stored on the phone. There is no server and
no Apps Script behind it.

## Download the APK

Latest build, always at the same link:

**https://github.com/brijDr/Follow-UP-app/releases/latest/download/FollowUP.apk**

Open that on the phone, allow installing from the browser once, and install.
Every push to `main` rebuilds it and replaces that release.

## Screens

| Screen | What it holds |
| --- | --- |
| Home | Counts of customers, demo users, paid and active, money received. Demo ending soon, expired, recent payments. |
| Customers | Search and filter by All / Demo / Paid / Expired. Each card shows expiry, days left, PCs, versions and total paid. |
| Customer | Phone, city, plan, every PC with Main or Add-on, version, expiry, price and its PostPilot About page picture. Payment history. Record payment, edit, delete. |
| Inquiry | People who asked about PostPilot but are not customers yet: name, reference, mobile (with contacts picker), place name, status Open / Demo accepted / Not interested, optional follow-up date. Marking Demo accepted asks for the PC machine ID and demo start date and creates the demo customer. Daily reminder notification at a time you choose. |
| My Account | Private page, behind the fingerprint lock. Received this month and this year, what one cycle of running licences is worth, pending renewals, every payment. |
| Backup | Backup to Google Drive, restore, automatic backup, lock settings, rates. |

## Themes

Three themes, chosen on the Backup page and remembered: **White**, **Midnight Teal** (dark, deep teal with a mint accent) and **Indigo Dusk** (dark navy with a soft violet accent). The choice also travels in the backup file.

## Phone and pictures

- The phone box has a contacts button: it opens the Contacts app and saves the number of the contact you tap. It needs no contacts permission, because Android lets the app read only the one row you picked. `+91` and spaces are removed, so `+91 98765 43210` is saved as `9876543210`.
- Every PC can carry a picture of its PostPilot About page. Pictures are shrunk to 1280 px and kept inside the app, and they travel inside the backup file, so a restore brings them back.

## Money

Rates are set on the Backup page and default to the current pricing:

- Main CAM PC: ₹1,500 per 6 months
- Shop floor add-on PC: ₹500 per 6 months
- Free demo: 7 days

"Record payment" can extend every PC of that customer by the plan length in one
step, and moves a demo customer to paid.

## Google Drive backup

The backup is a single readable JSON file. "Back up now" opens the Android file
picker; choose Google Drive there and the file lands in the Google account that
is signed in on the phone. After that, the app keeps writing to the same file,
so later backups are one tap, and they can also run automatically once a day or
after every change.

This route needs no Google sign-in inside the app and no OAuth client, which is
why the app asks for no internet permission at all.

## Lock

`My Account` is locked with fingerprint, face or the phone PIN, through
Android's own BiometricPrompt. The whole app can be locked instead, the lock can
come back after 1, 5 or 15 minutes away, and My Account can be kept out of
screenshots and the recent-apps preview.

## Signing

`app/followup-sideload.jks` is committed on purpose with the password
`followup`. It only exists so that every build carries the same signature and a
new APK installs over the old one. It is **not** a distribution key: it is not
used for PostPilot or anything sold. To use a private key instead, set
`SIDELOAD_STORE_FILE`, `SIDELOAD_STORE_PASSWORD`, `SIDELOAD_KEY_ALIAS` and
`SIDELOAD_KEY_PASSWORD` in the build environment.

## Build it yourself

```
./gradlew assembleRelease
```

The APK lands in `app/build/outputs/apk/release/`.

Made by Brijesh Bhanderi · Mo. 9408049509
