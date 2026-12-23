# Permission Onboarding — Manual Test Checklist

Verify each state on real devices or emulators once the Android SDK is configured.

## 1. Android 14+ (API 34+)
- [ ] **First launch (`NOT_REQUESTED`):** Shows explanation card with "Allow access" and "Not now"; no contacts/location/microphone/all-files prompt appears.
- [ ] **Full access (`GRANTED`):** Tap "Allow access" → choose **Allow all**. Card updates to **Full Access** badge and "Continue to Home" navigates to Home.
- [ ] **Limited access (`LIMITED`):** Tap "Allow access" → choose **Select photos and videos**. Card shows **Limited Access** badge, explains that unselected media will not appear, and offers **Manage access**, **Open settings**, and **Continue with limited access**.
- [ ] **Denied once (`DENIED`):** Deny the prompt. Card shows **Access Denied** badge and "Try again" re-opens the runtime prompt.
- [ ] **Permanently denied (`PERMANENTLY_DENIED`):** Deny twice so the dialog stops appearing. Card shows **Action Needed** badge and **Open settings** opens Android App Info.
- [ ] **Return from System Settings:** Grant full or limited access in Settings and switch back to ClutterX; `ON_RESUME` refreshes the card automatically.

## 2. Android 13 (API 33)
- [ ] Requests only `READ_MEDIA_IMAGES` and `READ_MEDIA_VIDEO`.
- [ ] Allowing both shows **Full Access** (`GRANTED`).
- [ ] Allowing only one shows **Limited Access** (`LIMITED`) naming photos-only or videos-only.
- [ ] Denying shows **Access Denied** or **Action Needed** with **Open settings**.

## 3. Android 8.0–12L (API 26–32)
- [ ] Requests only `READ_EXTERNAL_STORAGE` (scoped by `maxSdkVersion="32"`).
- [ ] Granted shows **Full Access**; denied/permanently denied show retry or **Open settings**.
- [ ] Confirm `MANAGE_EXTERNAL_STORAGE` is absent from the merged manifest.
