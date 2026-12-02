# Kudoz PWA (iPhone, iPad & Desktop — 100% Free)

A Progressive Web App copy of **Kudoz** that runs on Windows, Mac, Android, and **iPhone/iPad Safari** without needing a Mac, Xcode, or an Apple Developer account.

## 1. Test on Your Windows PC Right Now
Run a simple local server from the project root (`Kids tracker`):
```powershell
npx serve Kudoz-PWA
```
Or using Python / Node:
```powershell
node -e "import('http').then(async ({createServer})=>{const fs=await import('fs');const path=await import('path');const m={'.html':'text/html','.css':'text/css','.js':'application/javascript','.webmanifest':'application/manifest+json','.png':'image/png'};createServer((req,res)=>{let u=req.url.split('?')[0];if(u==='/')u='/index.html';const p=path.join('Kudoz-PWA',u);if(!fs.existsSync(p)){res.writeHead(404);return res.end('Not found');}res.writeHead(200,{'Content-Type':m[path.extname(p)]||'application/octet-stream'});fs.createReadStream(p).pipe(res);}).listen(4173,()=>console.log('Open http://localhost:4173'))})"
```
Then open **`http://localhost:4173`** in Chrome or Edge:
1. Press **F12** (DevTools).
2. Click the **Toggle Device Toolbar** icon (phone/tablet icon, or **Ctrl+Shift+M**).
3. Pick **iPhone 15 / 16 Pro** from the top dropdown to preview and test the exact phone layout.

---

## 2. Put It on Your iPhone for Free (Firebase Hosting)
Your project already uses Firebase (`kudoz-kids-20261118`) and `firebase.json` is now configured for Hosting!

1. Sign in to Firebase once from your Windows terminal:
   ```powershell
   npx -y firebase-tools@latest login
   ```
2. Deploy the PWA for free:
   ```powershell
   npx -y firebase-tools@latest deploy --only hosting
   ```
3. Firebase gives you a free HTTPS URL (`https://kudoz-kids-20261118.web.app`).
4. Open that URL in **Safari on your iPhone**:
   - Tap the **Share** button (square with up arrow).
   - Tap **Add to Home Screen**.
   - Launch **Kudoz** from your iPhone Home Screen — it opens full-screen like a native app and works offline!

---

## 3. Optional: Enable Cloud Sync Between Android & iPhone
1. Open the [Firebase Console](https://console.firebase.google.com/project/kudoz-kids-20261118/settings/general).
2. Under **Your apps**, click **Add app → Web (`</>`)** and register `Kudoz Web`.
3. Copy the `apiKey` and `appId` values shown.
4. In Kudoz on iPhone, go to **Profiles → Link Email / Sign In** and paste those two values once.
5. Sign in with the same email/password you use on Android — your Stars, Zaps, profiles, and presets sync automatically!
