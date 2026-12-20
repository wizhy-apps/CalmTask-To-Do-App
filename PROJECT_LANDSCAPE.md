# Project Landscape — CalmTask To-Do App

> **Common Rules:** Always follow `.agents/rules/PROJECT_COMMON_RULES.md` (auto-synced from `4. Apps/PROJECT_COMMON_RULES.md`). This file holds **only CalmTask–specific** rules, architecture map, and branding.

---

## 1. App Identity
| Field | Value |
| :--- | :--- |
| **App Name** | CalmTask To-Do App |
| **Application ID / Namespace** | `com.aistudio.calmtask.lvqpxn` (source namespace currently `com.example`) |
| **GitHub Repository** | `https://github.com/wizhy-apps/CalmTask-To-Do-App` |
| **Active Branch** | `main` |
| **Version / SDKs** | `1.0` • `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36` |
| **Status** | Cloned (Ready for Review / Build) |

---

## 2. App-Specific Rules & Branding
- **Project Rules:** Also respect app-specific UX/task guidelines in `docs/PROJECT_RULES.md`.
- **Package Note:** `applicationId` is still AI Studio placeholder (`com.aistudio.calmtask.lvqpxn`) — confirm final `in.wizhy.*` / `com.wizhy.*` ID before Play Store release.
- **Launcher Icon / Logo:** Follows the global WebP 12-asset rule in `PROJECT_COMMON_RULES.md`. Keep app-specific branding in `docs/DESIGN_SYSTEM.md`.

---

## 3. Repository & Package Map
Source root: `app/src/main/java/com/example/`

| Package | Responsibility |
| :--- | :--- |
| `di/` | Dependency injection |
| `data/` | `local/`, `repository/` (tasks, persistence) |
| `domain/` | `model/`, `util/` (task models & helpers) |
| `ui/` | `components/`, screens, theme |

---

## 4. Build & Test Commands
```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

---

## 5. Docs Pointer
- **Change History:** `CHANGELOG.md` (read top entries first)
- **Deep Docs (read only when needed):** `README.md`, `KNOWN_ISSUES.md`, `RELEASE_CHECKLIST.md`, `docs/DATA_MODEL.md`, `docs/DESIGN_SYSTEM.md`, `docs/PRODUCT_SPEC.md`, `docs/PROJECT_RULES.md`, `docs/UX_FLOW.md`
