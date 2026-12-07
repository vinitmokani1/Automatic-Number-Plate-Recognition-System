# ANPR — Automatic Number Plate Recognition System
### Minor Project | HTML + CSS + JavaScript + Java

---

## Project Overview

A full-stack Number Plate Recognition system with:

- **Frontend**: HTML5, CSS3, Vanilla JavaScript (no frameworks)
- **Backend**: Pure Java (JDK 11+) with built-in HttpServer — no Maven/Spring needed
- **Features**: OCR simulation, plate validation, status lookup, activity log, CSV/JSON export

---

## Project Structure

```
anpr-project/
├── frontend/
│   ├── index.html          ← Main UI
│   ├── css/
│   │   └── style.css       ← Dark industrial theme
│   └── js/
│       ├── data.js         ← State codes, flagged plates database
│       ├── recognition.js  ← OCR + recognition engine
│       ├── ui.js           ← UI rendering & animations
│       ├── log.js          ← Activity log manager
│       └── main.js         ← App controller
│
├── backend/
│   └── src/main/java/com/anpr/
│       ├── ANPRApplication.java          ← Main entry point
│       ├── controller/
│       │   └── ANPRController.java       ← HTTP server & routing
│       ├── service/
│       │   └── RecognitionService.java   ← Core business logic
│       ├── model/
│       │   └── PlateRecord.java          ← Data model
│       └── repository/
│           └── PlateRepository.java      ← In-memory data store
│
├── run.sh          ← Linux/Mac build & run script
├── run.bat         ← Windows build & run script
└── README.md
```

---

## How to Run

### Option A — Frontend Only (no Java required)

Just open `frontend/index.html` directly in your browser.
All recognition logic runs in JavaScript — no server needed.

### Option B — Full Stack (Java backend)

**Requirements**: JDK 11 or higher

**Linux / Mac:**
```bash
chmod +x run.sh
./run.sh
```

**Windows:**
```
Double-click run.bat
```

Then open: **http://localhost:8080**

### Manual Compile (if scripts don't work):
```bash
# From project root:
mkdir out
find backend/src -name "*.java" | xargs javac -d out
cd out
java com.anpr.ANPRApplication
```

---

## Features

### Frontend (JavaScript)
| Feature | Description |
|---|---|
| Image Upload | Drag & drop or browse — auto-suggests plate via mock OCR |
| Plate Input | Auto-formats as Indian plate (MH 12 AB 1234), live validation |
| Confidence Score | Animated ring chart (0–100%) |
| Status Detection | Clear / Flagged / Expired / Stolen |
| Activity Log | Timestamped log with status indicators |
| Export | Download log as CSV or JSON |
| Print | Print-friendly result view |
| Stats Panel | Live counts by status |

### Backend (Java)
| Endpoint | Method | Description |
|---|---|---|
| `/api/recognise` | POST | Recognise a plate, returns JSON |
| `/api/log` | GET | Get all scanned records |
| `/api/log/csv` | GET | Download records as CSV |
| `/api/stats` | GET | Summary statistics |
| `/api/log` | DELETE | Clear all records |
| `/` | GET | Serves the frontend |

---

## Plate Format (Indian Registration)

```
[State Code][District][Series][Number]
    MH          12       CD      3456
```

- **State code**: 2 letters (MH = Maharashtra, DL = Delhi, etc.)
- **District code**: 2 digits
- **Series**: 1–3 alphanumeric characters
- **Number**: 4 digits

---

## Demo Plates to Try

| Plate | Status |
|---|---|
| MH 12 CD 3456 | ✅ Clear |
| KA 03 MG 7654 | ✅ Clear |
| MH 01 AB 1234 | ⚠ Flagged |
| DL 3C AF 1111 | 🚨 Stolen |
| UP 16 BT 9999 | ⏰ Expired |

---

## Technologies Used

| Layer | Technology |
|---|---|
| Markup | HTML5 (semantic, accessible) |
| Styling | CSS3 (variables, grid, animations, dark theme) |
| Logic | Vanilla JavaScript ES6+ (modules pattern) |
| Backend | Java 11 (built-in HttpServer, no frameworks) |
| Fonts | Google Fonts — Exo 2, Rajdhani, Share Tech Mono |

---

## Academic Notes (for Minor Project Report)

### Modules
1. **Image Acquisition Module** — accepts image input via file upload or drag-drop
2. **Pre-processing Module** — simulates edge detection & plate localisation
3. **OCR Module** — character recognition (simulated; connects to real OCR API in production)
4. **Database Module** — cross-references against flagged/stolen/expired records
5. **Reporting Module** — generates log entries, CSV/JSON exports

### Future Enhancements
- Integrate Tesseract OCR (Java Tess4J library) for real image OCR
- Replace in-memory store with MySQL/PostgreSQL via JDBC
- Add Spring Boot for production-grade REST API
- Add user authentication and role-based access
- Real-time WebSocket alerts for flagged plates
- Camera stream integration (WebRTC)

---

*ANPR Minor Project — Built with HTML, CSS, JavaScript & Java*
