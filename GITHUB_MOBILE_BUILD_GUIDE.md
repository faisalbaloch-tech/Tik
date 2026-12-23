# Mobile Chrome se GitHub par upload aur APK build — Roman Urdu guide

Repository: `TikTokTurbo-RedmiA3x` (Private)
ZIP ka naam change mat karna: `TikTokTurbo-RedmiA3x-Phase2-Complete.zip`

Ye tareeqa is liye asaan hai: phone par ZIP extract karke darjanon files aur
hidden `.github` folder alag alag upload nahi karna padta. Pehle sirf ek ZIP
upload hota hai, phir ek workflow file banti hai. Workflow khud ZIP extract
karke tamam source files repo root par arrange kar deta hai, commit kar deta
hai, aur phir debug APK build kar deta hai.

## Step 1 — ZIP phone mein download karo

1. Chat se `TikTokTurbo-RedmiA3x-Phase2-Complete.zip` download karo.
2. ZIP ka naam bilkul change mat karo.
3. ZIP ko extract mat karo. Jaisa hai waisa hi upload karna hai.

## Step 2 — Chrome mein repo kholo

1. Mobile Chrome mein github.com kholo aur apne account se login karo.
2. Apni private repository `TikTokTurbo-RedmiA3x` kholo.
3. Agar buttons chhote ya chhupe hue lagain to Chrome ke three-dot menu se
   **Desktop site** ON kar lo. GitHub ke buttons asaan nazar aayenge.

## Step 3 — Pehle sirf ZIP upload karo

1. Repo page par **Add file** dabao.
2. **Upload files** select karo.
3. **choose your files** par tap karke Downloads se
   `TikTokTurbo-RedmiA3x-Phase2-Complete.zip` select karo.
4. Neeche **Commit changes** dabao.
5. Confirm karo ke branch `main` hai.

Abhi koi build start nahi hoga, kyun ke workflow file abhi repo mein nahi hai.
Ye normal hai.

## Step 4 — Workflow file banao

1. Repo page par dobara **Add file** dabao.
2. **Create new file** select karo.
3. File name wali jagah bilkul ye likho:

   `.github/workflows/android-build.yml`

   Slash `/` likhte hi GitHub khud folder bana dega. Naam ke start mein dot
   `.github` lazmi hai.
4. Neeche editor mein `android-build.yml` file ka pura content paste karo.
   Chat mein alag se di gayi `android-build.yml` file khol kar pura text copy
   kar sakte ho.
5. **Commit changes** dabao aur `main` branch par commit karo.

## Step 5 — Build khud start hoga

1. Workflow file commit hote hi `main` branch par push ki wajah se
   **Build TikTok Turbo APK** workflow khud start ho jayega.
2. Repo ke **Actions** tab mein jao.
3. Sab se upar wali run kholo.
4. Agar Actions pehli dafa enable karne ka message aaye to enable kar do,
   phir **Build TikTok Turbo APK** select karke **Run workflow** dabao.
5. Build mein kuch minutes lag sakte hain. Page refresh karke status dekho.

Workflow pehle ZIP extract karke source files repo mein commit karega, phir
Java 17 aur Android SDK 35 set karke `./gradlew assembleDebug` chalayega.

## Step 6 — APK download aur install karo

1. Jab run par green check aa jaye, us run ko kholo.
2. Neeche **Artifacts** mein `TikTokTurbo-RedmiA3x-debug-apk` download karo.
3. Download hui file ek ZIP hogi. Use extract karo, andar `app-debug.apk`
   milega.
4. `app-debug.apk` par tap karke install karo.
5. Agar Android permission maange to Chrome ya Files ko
   **Install unknown apps** ki ijazat de do, phir install mukammal karo.

## Agar build fail ho jaye

1. Red cross wali run kholo.
2. Jo step fail hua hai use kholo, error ki aakhri lines ka screenshot lo.
3. Screenshot chat mein bhej do. Error dekh kar fix bataya jayega.
4. Fail build ka APK install karne ki koshish mat karo, artifact bane ga hi
   nahi.

## Zaroori baatein

- Repo **Private** hi rakho.
- GitHub password ya token kisi ko chat mein mat bhejo.
- Ye **debug APK** hai, sirf apne phone par test karne ke liye hai.
  Play Store release ke liye signed release build alag se bane ga.
- Build success ka matlab sirf ye hai ke GitHub Actions run green check ke
  sath mukammal hua. Us se pehle success ka daawa nahi karna.
- Source files repo mein arrange ho jane ke baad ZIP repo se khud delete ho
  jayega, kyun ke asal source files commit ho chuki hongi. Ghabrana mat.
