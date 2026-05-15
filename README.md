# 🏺 Shilpa-Kala — Android App
### MindMatrix VTU Internship Program — Project Title 10
**Android App Development using GenAI: Shilpa-Kala (Self-Employment)**

---

## 📌 Problem Statement
Wood carvers and "Gombe" makers in places like Channapatna and Kinnala have great skills but struggle with "Product Photography." Their photos on WhatsApp look dull, which makes their high-quality work look "Cheap" to city buyers.

## 🎯 Solution: Shilpa-Kala
A Digital Portfolio Assistant app that helps artisans "Professionalize" their work through:
- **Guided Camera** — on-screen outline/tips to take better product photos
- **Brand Overlay** — automatically adds "Handmade in Karnataka" logo
- **Price Tag** — adds product name, wood type, and price to the photo
- **Gallery & Share** — share the Professional Photo to WhatsApp or Facebook

---

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Java |
| Camera | CameraX (androidx.camera) |
| Image Processing | Android Bitmap (Canvas, Paint) |
| Storage | External Files + FileProvider |
| UI | Material Components, ConstraintLayout, CardView |
| Image Loading | Glide |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 34 (Android 14) |

---

## 📱 App Screens

### 1. Splash Screen
- Animated logo with Kannada text
- Auto-navigates to Home in 2.5 seconds

### 2. Home Screen (MainActivity)
- Welcome message with artisan name (if set)
- 3 main cards: Capture, Gallery, Profile

### 3. Camera Screen (CameraActivity)
- **CameraX** live preview with **guided overlay frame** (gold dashed border)
- 5 rotating photography tips for artisans
- One-tap capture → auto-navigates to Branding

### 4. Branding Screen (BrandingActivity) ⭐ Core Feature
- Preview of captured photo
- Inputs: Product Name, Price (₹), Wood Type (spinner), Background Style
- **Bitmap manipulation** using Canvas + Paint:
  - Heritage banner with artisan name
  - Price tag with product info & wood type
  - "🇮🇳 Handmade in Karnataka" label
  - 4 background styles: Heritage Cream, Royal Dark, Nature Green, Earthy Brown
- Save to `Pictures/ShilpaKala/` folder
- Direct share to WhatsApp/Facebook

### 5. Gallery Screen (GalleryActivity)
- Grid of all saved branded photos (RecyclerView, 2 columns)
- Tap to share, long-press for filename
- Empty state message if no photos yet

### 6. Profile Screen (ProfileActivity)
- Artisan name (appears in all photos)
- Phone, Village, Craft type, District
- Persisted via SharedPreferences

---

## 🚀 How to Open & Run

### Prerequisites
- **Android Studio** Hedgehog (2023.1.1) or newer
- JDK 11+
- Android device or emulator with API 24+

### Steps
1. **Unzip** `ShilpaKala.zip`
2. Open **Android Studio** → `Open` → select the `ShilpaKala/` folder
3. Wait for Gradle sync to complete (first time may take 3–5 minutes downloading dependencies)
4. Connect an Android phone (enable USB Debugging) or use an AVD emulator
5. Click **▶ Run** (Shift+F10)
6. Grant **Camera** and **Storage** permissions when prompted

### Grant Permissions on Device
- Camera: Required for photo capture
- Storage (Android 12 and below): Required to save photos

---

## 📁 Project Structure

```
ShilpaKala/
├── app/
│   ├── build.gradle               ← Dependencies (CameraX, Glide, Material)
│   └── src/main/
│       ├── AndroidManifest.xml    ← Permissions + Activity declarations
│       ├── java/com/shilpakala/app/
│       │   ├── ui/
│       │   │   ├── SplashActivity.java
│       │   │   ├── MainActivity.java
│       │   │   ├── CameraActivity.java   ← CameraX integration
│       │   │   ├── BrandingActivity.java ← Bitmap overlay (CORE)
│       │   │   ├── GalleryActivity.java
│       │   │   └── ProfileActivity.java
│       │   └── utils/
│       │       └── SharedPrefManager.java
│       └── res/
│           ├── layout/            ← All XML screen layouts
│           ├── drawable/          ← Vector icons + shape backgrounds
│           ├── values/            ← Colors, strings, themes
│           └── xml/file_paths.xml ← FileProvider paths
├── build.gradle
└── settings.gradle
```

---

## ✅ Success Criteria Met

| Criteria | Status |
|---------|--------|
| Overlay (Logo/Text) correctly positioned | ✅ Canvas-drawn heritage banner + price tag |
| Artisan can input their name for Branding | ✅ Profile screen → name appears on all photos |
| UI is clean and focused on camera | ✅ Full-screen CameraX preview, minimal controls |
| Brand Overlay: "Handmade in Karnataka" logo | ✅ Rendered on every branded photo |
| Price Tag with name, wood type, price | ✅ Complete price tag section |
| Gallery Share to WhatsApp/Facebook | ✅ Intent.ACTION_SEND with image URI |
| Guided Camera with Outline | ✅ Gold dashed border + 5 rotating tips |

---

## 🌟 Impact Goals
- **Brand India**: Enhances "Perceived Value" of Karnataka handicrafts
- **Digital Literacy**: Teaches artisans power of "Visual Branding"
- **Economic Empowerment**: Helps artisans charge Premium Prices

---

*Developed for MindMatrix VTU Internship Program*
*🇮🇳 Empowering Karnataka Artisans through Technology*
