# 💻 Distributed Linux Media Orchestration System

### Project Overview
This project is a high-performance, distributed system designed for real-time remote control of a Linux media host (Arch Linux) from an Android application. It demonstrates expertise in network programming, concurrency, and low-level operating system process management.

---

### I. System Architecture & Core Technology

| Component | Technology | Role in System |
| :--- | :--- | :--- |
| **Android Client** | Java Native, Android SDK | UI, Command Protocol Sender, Playback State Management. |
| **Linux Server** | Java, TCP Sockets | Bi-directional communication broker, **Process Control Engine**. |
| **Linux Host** | Arch Linux, `mpv`, `yt-dlp` | Audio output, YouTube search/download, Execution Environment. |

---

### II. Advanced Engineering Highlights

* **Low-Latency Custom Protocol (LCP):** Engineered a stateful, bi-directional protocol over raw TCP Sockets for real-time control and queue updates.
* **Zero-Latency Playback Optimization:** Implemented a multi-threaded **predictive caching** algorithm on the server to pre-fetch the next song and eliminate network buffering time between tracks.
* **OS Process Management:** Utilized Java's `ProcessBuilder` to manage critical native Linux processes, handling process lifecycle and I/O streams for reliable, direct system control.
* **Modern UI/UX:** Developed a responsive Android interface using a "Glassmorphism" design paradigm.

---

### III. Screenshots

| UI State | Description | Image |
| :---: | :--- | :---: |
| **Main Player View** | The sleek "Glassmorphism" design, showing album art and controls. | (![Screenshot_20251213_012955](https://github.com/user-attachments/assets/0e5b471d-6e8e-47af-830b-26b7c85bcf12)) |
| **Connection State** | The clean, pre-connection IP entry screen. | (![Screenshot_20251213_013030](https://github.com/user-attachments/assets/a1ab8426-f460-4321-9177-3b32e9bbaae7)) |
| **Playback Flow** | Example of song and album art loading post-search. | (<img width="1125" height="630" alt="image" src="https://github.com/user-attachments/assets/f6328173-0852-4894-a942-d74d15dd95f9" />) |
| **Playback Video** | An Example of the working of the application at every stage. | ![Play Back Video](https://github.com/user-attachments/assets/3a938a96-7a5b-4a91-9bb4-c2ec0357db25)|


---

### IV. Code Structure

| Folder | Contents & Focus |
| :--- | :--- |
| `MusicSyncClient/` | Android App source. Focuses on UI state, network threading, and request formatting. |
| `MusicSyncServer/` | Core Java Server code. Focuses on **Concurrency**, `Socket` handling, and the **`playbackLoop`** logic. |
