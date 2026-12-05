# Setup Notifikasi Push (FCM) - POH Order Admin

Dokumen ini menjelaskan cara mengaktifkan notifikasi push "pesanan baru" agar
tetap masuk walau aplikasi sedang tertutup. Ada 3 bagian: Firebase Console,
backend `order.mazpoh.site`, dan aplikasi Android (sudah selesai di kode).

## Cara kerjanya

1. Aplikasi mengambil FCM registration token dari perangkat dan mengirimnya ke
   backend lewat `PUT /api/admin/device-token` (otomatis setiap login dan setiap
   token berubah).
2. Backend menyimpan token per akun admin.
3. Saat ada pesanan baru (atau bukti pembayaran baru), backend mengirim push
   lewat Firebase Cloud Messaging HTTP v1 API ke semua token aktif.
4. Aplikasi menerima pesan di `PohFirebaseMessagingService` dan menampilkannya
   lewat channel notifikasi yang sama dengan alert polling.

Tanpa `google-services.json`, aplikasi tetap jalan normal - FCM otomatis
nonaktif dan alert polling saat aplikasi dibuka tetap berfungsi.

## 1. Firebase Console

1. Buka https://console.firebase.google.com dan buat project baru (nama bebas,
   misalnya `poh-order`). Google Analytics boleh dimatikan.
2. Di project itu, tambahkan **Android app** dengan package name:
   **`site.mazpoh.pohorder`** (wajib persis sama dengan `applicationId` di
   `app/build.gradle.kts`).
3. Download file **`google-services.json`**, taruh di `app/google-services.json`,
   lalu commit. File ini memang dirancang ikut ter-package di APK, jadi aman
   untuk repo private ini. SHA-1 certificate tidak wajib untuk FCM.
4. Setelah file itu ada, build aplikasi seperti biasa - plugin google-services
   otomatis mengaktifkan FCM.

## 2. Backend: endpoint token perangkat

Aplikasi memanggil endpoint ini dengan session cookie admin yang sama seperti
endpoint `/api/admin/` lainnya:

```
PUT /api/admin/device-token
Content-Type: application/json
Cookie: <session admin>

{
  "token": "<FCM registration token>",
  "platform": "android",
  "appVersion": "1.0"
}
```

Respons sukses: HTTP 200 dengan `{ "ok": true }`.

Contoh tabel penyimpanan:

```sql
CREATE TABLE admin_device_tokens (
  id SERIAL PRIMARY KEY,
  admin_id INTEGER NOT NULL,        -- akun admin pemilik sesi
  token TEXT NOT NULL UNIQUE,
  platform TEXT NOT NULL DEFAULT 'android',
  app_version TEXT,
  updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
```

Jika token sudah ada, cukup perbarui `updated_at` (upsert). Satu admin bisa
punya banyak perangkat; kirim push ke semua token milik admin toko tersebut.

## 3. Backend: kirim push saat pesanan baru

Di tempat backend memproses pesanan baru (dan bukti pembayaran baru), kirim
pesan FCM **data-only** (tanpa field `notification`) supaya callback aplikasi
selalu jalan dan formatnya konsisten:

```json
{
  "message": {
    "token": "<token perangkat>",
    "data": {
      "type": "new_order",
      "title": "Pesanan Baru Masuk",
      "body": "+1 pesanan baru hari ini"
    },
    "android": { "priority": "HIGH" }
  }
}
```

### Contoh Node.js (firebase-admin)

```bash
npm install firebase-admin
```

```js
const admin = require("firebase-admin");

// Download service account JSON dari Firebase Console:
// Project Settings -> Service accounts -> Generate new private key
// Simpan di server sebagai environment variable, JANGAN di-commit.
admin.initializeApp({
  credential: admin.credential.cert(JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT)),
});

async function sendNewOrderPush(tokens, title, body) {
  const res = await admin.messaging().sendEachForMulticast({
    tokens,
    data: { type: "new_order", title, body },
    android: { priority: "HIGH" },
  });

  // Bersihkan token yang sudah tidak valid
  res.responses.forEach((r, i) => {
    const code = r.error?.code;
    if (code === "messaging/registration-token-not-registered" ||
        code === "messaging/invalid-registration-token") {
      // hapus tokens[i] dari tabel admin_device_tokens
    }
  });
}
```

Kalau backend bukan Node.js, pakai FCM HTTP v1 API langsung
(`POST https://fcm.googleapis.com/v1/projects/<project-id>/messages:send`)
dengan OAuth2 access token dari service account yang sama, atau library
Firebase Admin untuk Python/Go/Java/PHP.

## 4. Uji coba

1. Build & install APK debug dengan `google-services.json` di `app/`.
2. Login sebagai admin. Di logcat, cari `FcmTokenManager` untuk memastikan
   token terkirim; pastikan baris token muncul di tabel backend.
3. Tutup aplikasi sepenuhnya (swipe dari recent apps).
4. Buat pesanan baru dari sisi pembeli, atau kirim pesan uji dari Firebase
   Console (Cloud Messaging -> Send test message) ke token perangkat.
5. Notifikasi harus muncul di status bar; mengetuknya membuka aplikasi.

Catatan: di Android 13+ aplikasi akan meminta izin notifikasi saat pertama
login. Kalau ditolak, push tetap diterima tapi tidak ditampilkan sistem.
