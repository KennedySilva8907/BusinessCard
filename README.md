# Business Card

My first native Android app, written in Kotlin with Jetpack Compose. It draws a personal business card: banner, photo, name, role, and the ways to reach me. There's no XML layout anywhere, only composable functions.

Each contact button opens whichever app handles it. A QR code carries the whole card as a vCard, so scanning it offers to save the contact right away, and that same vCard goes out as text through any messaging app. Tap the photo and it opens full size. The CV gets its own dialog. Colours follow whatever the system is set to.

It started as the practice project from Unit 1 of Google's [Android Basics with Compose](https://developer.android.com/courses/android-basics-compose/course) course. Then it kept growing.

## Screenshots

<p align="center">
  <img src="docs/screenshot-light.png" alt="The card in light theme" width="300">
  <img src="docs/screenshot-dark.png" alt="The card in dark theme" width="300">
</p>

## Stack

| | |
|---|---|
| Language | Kotlin |
| UI toolkit | Jetpack Compose |
| Design system | Material 3 |
| QR encoding | ZXing core 3.5.3 |
| Tests | JUnit 4 |
| Min SDK | 24 (Android 7.0) |
| Compile SDK | 37 |
| Build system | Gradle (Kotlin DSL) |

## What I built into it

The card is split into small composables rather than one large function, so each piece has a single job.

- `BannerWithProfilePhoto` is a `Box` where the photo hangs over the lower edge of the banner. I place the photo with padding instead of a negative offset, which lets the parent grow to contain it. An offset would have left a gap underneath.
- `ProfilePhoto` draws a circular crop with a ring in the background colour, plus the logo as a small badge in the corner. The initials sit on top of the vector, because the drawable only holds the frame.
- `NameRoleAndBio` is a plain `Column` for the text block under the photo.
- `SocialButton` gets called four times, once per channel. That's one circular icon button reused instead of four hand-written layouts.
- `ActionCard` is a full width row with the label on the left and the icon on the right. Both the CV and the portfolio use it.
- `SecondaryButton` wraps an outlined button so its two callers share one styling decision.
- Layout containers do the usual work. `Column` runs down the screen and `Row` across it, while `Box` stacks things on the z-axis.
- `Spacer` handles the gaps between sections, kept separate from each element's own padding.
- Dialog visibility lives in `remember { mutableStateOf(false) }`, so tapping a button recomposes only what depends on it.
- Every string sits in `strings.xml`. Nothing is hardcoded inside a composable.
- `safeDrawingPadding()` keeps content clear of the status bar and the camera cutout, since edge-to-edge became mandatory at API 35. The root column scrolls as well. Everything fits on screen today, but that stops being true as soon as someone turns up the display size or the font scale.

## Decisions I had to reason about

A few places where the obvious choice turned out to be the wrong one.

- **Dynamic colour is off.** Compose enables it by default, and from Android 12 onwards it builds the palette out of the user's wallpaper. That would have thrown the brand colours away completely. Following the system here means light or dark, and nothing else.
- **Composables read `MaterialTheme.colorScheme` instead of colour constants.** Moving the palette into `Color.kt` only did half the job. While the code still pointed at fixed values, switching themes changed nothing at all.
- Compose paints inside the window and no further, so the XML theme needs a `values-night` qualifier of its own. Without one, the status bar strip stayed light while the app was dark.
- **The brand icons are white in the XML and get tinted from the theme at runtime.** Material ships no LinkedIn or GitHub marks, so I drew both as vector drawables. Their real brand colours would have made the GitHub mark black, and black disappears on this background. One white file plus a tint covers both themes, while two coloured files would need keeping in sync.
- **The profile photo is cropped from the top.** The committed image is square, so `Crop` takes nothing off it. The code is set up for a portrait photo, which is the normal case once you drop your own in: a 428x547 image inside a 110dp circle ends up 140.6dp tall after `Crop`, and centring then drops 15.3dp off each end, which eats the top of the head. `TopCenter` sends the whole overflow downwards instead. Sliding the circle down doesn't help, because the crop is measured against the image rather than against where the circle sits.
- **The QR code is plain black on white, inside a light card that ignores the theme.** Tinting it with the brand cyan looked better and scanned worse. Readers expect dark modules on a light background. The brand shows up around the code instead.
- **Email goes through `ACTION_SENDTO` with a `mailto:` URI**, rather than `ACTION_SEND`. It resolves only to apps that genuinely send mail, so the chooser doesn't fill up with everything that accepts text.
- **`ActivityNotFoundException` gets caught and turned into a toast.** A device without an email app should see a message. Emulators frequently have none installed at all.
- One vCard feeds both paths. The QR code and the share button encode the same string from the same function, so they can't drift apart.
- **There's no phone number in the app.** A number in a public repository survives in the history even after a later commit deletes it, and published numbers get harvested. Handing someone the vCard covers the same need.
- **`clip` comes before `clickable`, which comes before `padding`.** Modifier order decides the touch target. Ordered this way, the ripple follows the rounded shape and the padding is part of what you can tap.
- Each icon's `contentDescription` names the action, not the picture. "Send an email to …" rather than "envelope", because that's what a screen reader user needs to hear.

Unit tests cover the encoding by decoding the generated matrix and comparing it against the original vCard.

## Project structure

```
app/src/
├── main/java/com/example/businesscard/
│   ├── MainActivity.kt          # composables and screen layout
│   ├── VCard.kt                 # builds the vCard 3.0 string
│   ├── QrCode.kt                # encodes that string into a bitmap
│   └── ui/theme/                # palette and the light/dark schemes
├── main/res/
│   ├── drawable/logo_ks.xml       # logo as a vector drawable
│   ├── drawable/ic_linkedin.xml   # brand marks, white and tinted at runtime
│   ├── drawable/ic_github.xml
│   ├── drawable/banner.png        # header image
│   ├── drawable/profile_photo.png
│   ├── drawable/cv_page_1.png     # CV placeholder, replaced locally
│   ├── values/                    # strings, colours, light theme
│   └── values-night/              # dark theme
└── test/java/com/example/businesscard/
    └── VCardQrCodeTest.kt       # decodes the QR back to prove it scans
```

## Running it

You need Android Studio (Ladybug or newer) with the Android SDK 37 platform installed.

```bash
git clone https://github.com/KennedySilva8907/BusinessCard.git
```

Open the folder in Android Studio, wait for the Gradle sync to finish, then run on an emulator or a physical device with USB debugging enabled.

If the build fails with an AAR metadata error about compiling against API 37, install that platform via **Tools → SDK Manager → SDK Platforms**.

## Setup

This repository is public, and anything committed stays in the git history permanently. Deleting a file in a later commit doesn't remove it from the ones before. So the CV is committed as a placeholder: `res/drawable/cv_page_1.png` is a blank page reading "CV available on request". The app carries no phone number anywhere.

It compiles and runs as it is, so a clone needs no extra setup. To run it with your own CV, replace that file and then tell git to ignore your change to it:

```bash
git update-index --skip-worktree app/src/main/res/drawable/cv_page_1.png
```

Your edit then stays on your machine and never shows up in `git status`, so you can't commit it by accident. To start tracking the file again:

```bash
git update-index --no-skip-worktree app/src/main/res/drawable/cv_page_1.png
```

One catch. `--skip-worktree` only hides changes you make after setting it. If you replaced the file first, the new content is already staged, and you need `git restore --staged` on it before the flag protects anything.

Source material that should never be committed, meaning the real CV and profile photo, lives in `private/`, which is listed in `.gitignore`.

## Notes

Coming from web development, the thing that took longest to click was that layout in Compose is composition. You nest containers instead of reaching for a positioning property.

Two moments stand out from building this.

The first was the QR code. I made it cyan so it would match the rest of the card, and it looked good on screen. My phone camera couldn't read it. Scanners want dark modules on a light background, and I had quietly inverted that. The version that ships is plain black on white.

The second was nearly publishing my real CV. I'd read that `git update-index --skip-worktree` keeps a local file out of commits, so I set the flag and swapped the placeholder for the real document. What I missed is that the flag only hides changes made after you set it. Mine was already in the index. One `git commit` and my address and phone number would have been in a public repository forever, and deleting them afterwards wouldn't have helped. A `git restore --staged` sorted it out. Now I read `git status` properly before every commit instead of trusting a flag I set once.

## Author

**Kennedy Silva**, fullstack developer based in Lisbon.

- Portfolio: [portfolio-kennedy-silva.vercel.app](https://portfolio-kennedy-silva.vercel.app)
- LinkedIn: [kennedy-silva-dev](https://www.linkedin.com/in/kennedy-silva-dev)
- GitHub: [@KennedySilva8907](https://github.com/KennedySilva8907)
