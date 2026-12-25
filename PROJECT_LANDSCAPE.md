# Project Landscape — CalmTask To-Do App

> **Common Rules:** Always follow `.agents/rules/PROJECT_COMMON_RULES.md` (auto-synced from `4. Apps/PROJECT_COMMON_RULES.md`). This file holds **only CalmTask–specific** rules, architecture map, and branding.

---

## 1. App Identity
| Field | Value |
| :--- | :--- |
| **App Name** | CalmTask To-Do App |
| **Application ID / Namespace** | `in.wizhy.calmtask` |
| **GitHub Repository** | `https://github.com/wizhy-apps/CalmTask-To-Do-App` |
| **Active Branch** | `main` |
| **Version / SDKs** | `1.0` • `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36` |
| **Status** | Claude Review Fixes Complete (dead code cleaned, logo leak fixed, low-RAM LRU, Material Light/Dark themes, Room backup rules) |

---

## 2. App-Specific Rules & Branding
- **Project Rules:** Also respect app-specific UX/task guidelines in `docs/PROJECT_RULES.md`.
- **Package Note:** Renamed from `com.aistudio.calmtask.lvqpxn` / `com.example` → `in.wizhy.calmtask` (2026-12-20).
- **Launcher Icon / Logo:** **Concept 4 (Soft Aurora Ribbon Check)** — follows the global WebP 12-asset rule (+ adaptive/monochrome XMLs, 18 total WebP assets = `83.3 KB`). Keep app-specific branding in `docs/DESIGN_SYSTEM.md`.
- **Database Schema:** Room `v3` (`MIGRATION_1_2` additive: `tasks.status`, `task_lists.{description,startDate,endDate,logoPath}`; `MIGRATION_2_3` additive: `tasks.deletedAt` for 21-day Trash bin).

---

## 3. Repository & Package Map
Source root: `app/src/main/java/in/wizhy/calmtask/`

| Package | Responsibility |
| :--- | :--- |
| `di/` | Dependency injection |
| `data/` | `local/`, `repository/` (tasks, persistence) |
| `domain/` | `model/`, `util/` (task models & helpers) |
| `ui/` | `components/`, `haptics/`, `navigation/`, `screens/`, `theme/` (aurora canvas, curved notched bar, onboarding, daily digest) |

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
