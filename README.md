# 🌙 Noor — Islamic Spiritual Companion

> A serene Android application designed to support daily Islamic reflection, remembrance, duas, prayer awareness, and mindful spiritual wellness.

## 📱 About Noor

**Noor** is an AI-assisted Android application created as a personal Software Engineering project.

The app brings together several features intended to support a user's daily spiritual routine, including the **99 Names of Allah, duas, prayer times, digital Tasbih, journaling, favorites, and an AI-powered spiritual companion**.

The project was created with **Google AI Studio** and further organized and uploaded to GitHub as part of my learning journey in Android development, AI-assisted development, and software engineering.

> **Note:** Noor is an AI-assisted project. The application was developed with significant assistance from Google AI Studio, while the project structure, feature direction, testing, review, and learning process are part of my personal development journey.

---

# ✨ Features

### 🕋 99 Names of Allah
- Browse the 99 Names of Allah
- Arabic names
- Transliteration
- English meanings
- Detailed information and reflections

### 🤲 Dua Library
- Browse a collection of duas
- Search and filter duas
- Arabic text
- Transliteration
- English meaning
- Categories and contextual use

### 🤖 AI Spiritual Companion
- AI-assisted dua and reflection experience
- Contextual spiritual guidance
- Powered by the Gemini API
- Structured responses designed around Islamic reflection

### 📿 Digital Tasbih
- Digital Dhikr counter
- Multiple Dhikr presets
- Custom target counts
- Progress tracking
- Haptic feedback
- Session logging

### 🕌 Prayer Times
- Prayer time calculations
- Multiple supported locations
- Daily prayer overview
- Prayer logging

> Prayer calculations should be independently verified before being relied upon for religious practice.

### 📝 Journal
- Personal reflection journal
- Create and manage journal entries
- Local data persistence

### ❤️ Favorites
- Save favorite content
- Access saved items easily

### 🔊 Audio & Haptic Feedback
- Arabic text-to-speech support
- Haptic feedback for selected interactions

### 🎨 Modern UI
- Jetpack Compose interface
- Material 3 design
- Custom Islamic-inspired visual theme
- Light and dark themes
- Responsive navigation

---

# 🛠️ Technology Stack

Noor is built using modern Android technologies.

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | User interface |
| Material 3 | UI design system |
| Navigation Compose | Screen navigation |
| ViewModel | UI state management |
| Repository Pattern | Data organization |
| Room | Local database |
| SQLite | Local data storage through Room |
| Retrofit | API communication |
| OkHttp | Networking |
| Moshi | JSON serialization |
| Kotlin Coroutines | Asynchronous operations |
| Gemini API | AI-powered features |
| Android Text-to-Speech | Arabic audio |
| Android Haptics | Touch feedback |

---

# 🏗️ Project Architecture

The project follows a layered Android architecture with separation between the UI, state management, repository, database, and network layers.

```text
Noor
│
├── UI
│   ├── Screens
│   ├── Components
│   ├── Navigation
│   └── Theme
│
├── ViewModel
│   └── NoorViewModel
│
├── Repository
│   └── NoorRepository
│
├── Local Database
│   ├── Room
│   ├── DAOs
│   └── Entities
│
├── Network
│   └── GeminiDuaService
│
└── Utilities
    ├── Prayer Time Calculator
    ├── Audio Helper
    └── Haptic Helper
