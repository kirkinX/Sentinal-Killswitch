# Sentinel Killswitch (Android)

Open-source Android utility for **rapid device wiping and personal data protection** (Android 8.0 / API 26 and above). Built by **KirkinX** exclusively for protecting private local data in the event of theft, loss, or unauthorized physical access, leveraging Android's native `DevicePolicyManager` framework.

The repository compiles **two independent variants** from a single unified codebase using Android *Product Flavors*:

1. **Sentinel Killswitch (Direct Mode):** Minimalist dark-mode interface featuring an emergency trigger button and two-step PIN verification.
2. **Calculator (Stealth Mode):** Fully functional dark-mode calculator that conceals the emergency protocol behind a secret mathematical trigger (`PIN + PIN =`).

---

## Technical Architecture & Features

* **Native Cryptographic Erasure:** Invokes `DevicePolicyManager.wipeData(WIPE_EXTERNAL_STORAGE)` to destroy hardware-backed encryption keys for internal storage and trigger formatting of external MicroSD cards.
* **Zero Plaintext Credentials:** The emergency PIN is stored strictly as a local **SHA-256** hash within private app storage.
* **Anti-Accidental Triggering:** Enforces explicit double confirmation before executing the wipe protocol.
* **100% Offline & Zero Telemetry:** Requests no internet permissions, includes no analytics or trackers, and never transmits data to external servers.

---

## Installation & Usage

### 1. Download
Download the latest production `.apk` directly from the [v1.0.0 Release](https://github.com/kirkinX/Sentinel-Killswitch/releases/tag/v1.0.0):

* **[Download Sentinel Direct (v1.0.0)](https://github.com/kirkinX/Sentinel-Killswitch/releases/download/v1.0.0/Sentinel-Direct-v1.0.apk)** — Minimalist emergency trigger UI.
* **[Download Sentinel Calculator (v1.0.0)](https://github.com/kirkinX/Sentinel-Killswitch/releases/download/v1.0.0/Sentinel-Calculator-v1.0.apk)** — Stealth dark-mode calculator (`PIN+PIN=`).

*(Enable installation from unknown sources on your Android device if prompted).*

### 2. Initial Setup
Upon first launch:
1. **Device Administrator Permission:** Grant *Device Admin* privileges when prompted (required by Android to invoke system-level cryptographic erasure).
2. **Secret PIN:** Configure a numeric PIN of at least 4 digits.

### 3. Executing the Protocol
* **Sentinel (Direct Mode):** Tap the circular **EMERGENCIA** button and enter your PIN twice consecutively.
* **Calculator (Stealth Mode):** Use the app normally for everyday calculations. To trigger the wipe protocol, enter `YOUR_PIN+YOUR_PIN` and press `=` (e.g., `4821+4821=`), then confirm in the security dialog.

### 4. Uninstallation
Due to Android security policies, you must revoke admin privileges before uninstalling:
**Settings → Security / Privacy → Device Admin Apps → Sentinel Admin (Deactivate)**.

---

## Privacy & Security Policy

* **Zero Data Collection:** This application does not collect, store in the cloud, or transmit any personal data, location, device identifiers, or usage logs.
* **Internal Storage vs. MicroSD:** On Android 8.0+ devices with File-Based Encryption (FBE), the wipe destroys the hardware encryption keys for internal storage, rendering local data mathematically unrecoverable even against physical forensic extraction. For **unencrypted** external MicroSD cards, Android performs a standard format; as a security best practice, sensitive files should not be stored on unencrypted removable media.
* **Cloud Backups:** Sentinel erases only local data stored on the physical device. It does not delete backups previously synchronized to third-party cloud services (e.g., Google Drive, WhatsApp Cloud, cloud photo libraries).

---

## Legal Disclaimer

**PLEASE READ CAREFULLY BEFORE DOWNLOADING, INSTALLING, OR USING THIS SOFTWARE:**

1. **Intended Purpose (Privacy & Rapid Formatting):** This software is developed strictly as an open-source technical utility for rapid device formatting and the protection of personal data on user-owned devices (e.g., mitigating risks from theft, loss, or unauthorized physical access).
2. **Prohibition of Unlawful Use & Destruction of Evidence:** This application is **NOT** designed, promoted, or authorized for unlawful activities, concealing crimes, obstructing justice, or destroying digital evidence required by law enforcement or judicial authorities. Any such use directly contradicts the intended purpose of this project.
3. **Developer Neutrality & Sole User Liability:** The author and contributors strictly develop and publish the source code as a general-purpose software tool. They exercise no control, supervision, knowledge, or involvement over how third parties download, configure, or operate the application. Each user bears **sole and exclusive civil and criminal responsibility** for their use of this software and for complying with all applicable laws in their jurisdiction.
4. **Irreversible Data Loss & "AS IS" Provision:** The explicit technical effect of this software is the permanent, unrecoverable deletion of all local device data. It is provided **"AS IS"**, without warranty of any kind, express or implied. The author and contributors disclaim all liability for any accidental or intentional data loss, device damage, or direct/indirect damages arising from its installation, configuration, or execution.
