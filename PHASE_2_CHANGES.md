# Phase 2 — Live monitoring aur Smart Assistant diagnostics

Version: versionCode 2, versionName 2.0-phase2
Package: `com.turbotiktok.redmia3x` (Phase 1 wala hi, project dobara nahi banaya)

## Kya add / change hua

- **Real-time monitoring tez:** dashboard ab har 2 second baad refresh hota
  hai (Phase 1 mein 5 second tha) aur "Updated HH:mm:ss" time bhi nazar
  aata hai. Tamam values asal Android APIs se aati hain, koi fabricated
  number nahi hai.
- **RAM:** total, available, used % aur Android ka asal `lowMemory` flag.
  Low memory par progress bar red ho jati hai.
- **Storage:** free, total aur free % (`StatFs` se).
- **Battery:** percentage ke sath asal status — charging, full,
  discharging ya not charging (`BatteryManager` se).
- **Battery temperature:** sensor value °C mein, na mile to "N/A".
- **Network:** Wi-Fi / mobile data / Ethernet / offline, internet validated
  hai ya nahi, metered connection hai ya nahi, aur Android ki link
  bandwidth estimate (ye speed test nahi hai, sirf link estimate hai).
- **Run Smart Check functional hai:** button dabane par fresh readings lekar
  5 checks chalte hain — RAM, storage, battery, temperature, network.
- **Smart Assistant recommendations:** har check ke liye green (theek),
  peela (dhyaan do) ya red (action lo) recommendation, aur 0–100 score.
  Score sirf inhi readings par mabni hai, koi fake booster daawa nahi.
- **Open TikTok button:** pehle ki tarah asal TikTok package kholta hai,
  na mile to wazeh message deta hai.
- **UI bug fix:** dark background ab force hota hai, is liye "TIKTOK" aur
  "OPEN TIKTOK" text safed background par ghayab nahi hoga. Gaming Neon
  design (black + neon cyan + dark navy) barqarar hai.
- **Workflow update:** `.github/workflows/android-build.yml` ab kisi bhi
  phase ki `TikTokTurbo-RedmiA3x-Phase*-Complete.zip` extract kar sakta
  hai. Android SDK setup wala purana failing step pehle hi hata diya gaya
  tha; runner ke apne `sdkmanager` se SDK packages install hote hain.

## Hadood (sachai)

- Ye monitoring aur diagnostic assistant hai, RAM cleaner ya CPU booster
  nahi. Bina root ke koi app zabardasti RAM free ya FPS guarantee nahi
  kar sakti, aur ye app aisa daawa nahi karti.
- Recommendations sirf mashwara hain; app khud koi process kill ya setting
  change nahi karti.
- Storage `StatFs` se app-accessible volume ki hai.
- Network bandwidth Android ki link estimate hai, asal speed test nahi.

## Validation status — sachai

- Source files check ki gayi hain, koi file empty ya stub nahi hai.
- Is machine par Java/Android SDK nahi hai, is liye local Gradle build
  NAHI chalaya gaya. Phase 2 build success ka koi daawa nahi hai.
- Asal confirmation GitHub Actions ki **Build TikTok Turbo APK V2** run
  hai: green check aaye to build success, red cross aaye to fail step ka
  error dekh kar fix hoga.
- Phase 1 APK Redmi A3x par chal chuka hai; Phase 2 APK ka on-device test
  baaki hai.
- Naya debug APK install karte waqt signature error aaye to pehle purani
  app uninstall karni pad sakti hai, kyun ke har Actions run ki debug
  signing key alag hoti hai.

## Testing instructions (phone par)

1. APK install karke app kholo. Background dark hona chahiye aur
   "TIKTOK" aur "OPEN TIKTOK" dono saaf nazar aane chahiyein.
2. "Updated" time har 2 second baad badalna chahiye.
3. RAM, storage, battery, temperature aur network values apni phone
   Settings se mila kar dekho.
4. **RUN SMART CHECK** dabao. Score aur 5 recommendations nazar aani
   chahiyein.
5. Wi-Fi band karke dobara Smart Check chalao, network recommendation
   badalni chahiye.
6. **OPEN TIKTOK** dabao, TikTok khulna chahiye.

**Phase 3 user ki ijazat ke baghair start nahi hoga.**
