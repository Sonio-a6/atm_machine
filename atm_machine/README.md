# Virtual ATM - Web Bridge architecture

A fully decoupled, containerized Virtual ATM application. This project uses a native **Java** core for banking logic seamlessly bridged to a sleek **Socket.io** frontend UI for a completely realistic hardware ATM experience.

## ✨ Features
- **Authentic ATM Experience:** The terminal wipes and cleanly transitions between tasks, acting exactly like an original hardware ATM machine.
- **Microservice Design:** Strict codebase separation between the frontend UI assets and the Java/Node backend.
- **Glassmorphism UI:** Stunning, reactive modern UI with customizable ambient animated backgrounds.
- **Cloud-Ready:** Completely prep-configured to deploy seamlessly onto standard Serverless platforms (Vercel) and Containerized architectures (Render).

---

## 📁 Project Structure

```bash
atm_machine/
├── backend/
│   ├── AtmMachine.java      # The core Java banking logic
│   ├── server.js            # Node.js gateway mapping logic to WebSockets
│   ├── Dockerfile           # Unified Node+Java deployment configuration
│   └── package.json         # Backend dependencies (express, socket.io)
│
└── frontend/
    ├── index.html           # Structure of the web application
    ├── style.css            # Custom CSS for the dynamic ATM layout
    └── script.js            # Keypad IO controller mapping UI actions to backend
```

---

## 🚀 Deployment Guide
This project is engineered to work across **Render** (API Backend) and **Vercel** (Static Frontend).

### 1. Backend (Render)
1. Fork or pull this repository.
2. In your Render Dashboard, map a new Web Service to the `atm_machine/backend` root directory.
3. Choose the **Docker** environment setting.
4. Render will utilize the included `Dockerfile` to independently compile the Java application alongside the Node container.

### 2. Frontend (Vercel)
1. Once Render exposes your live URL (e.g., `https://my-atm.onrender.com`), open `frontend/script.js`.
2. Update the absolute `BACKEND_URL` variable at the top of the file to point explicitly to your live Render backend.
3. Push that code update to GitHub.
4. On your Vercel Dashboard, import the repo and strictly define `atm_machine/frontend` as the Vercel Root Directory.
5. Deploy safely.

---

## 💻 Local Development

1. Open your terminal and build your updated Java files manually:
   ```bash
   cd atm_machine/backend
   javac AtmMachine.java
   ```
2. Run your Node wrapper API locally:
   ```bash
   npm install
   npm start
   ```
3. To test visually, run `index.html` exclusively using the *Live Server* IDE extension.
