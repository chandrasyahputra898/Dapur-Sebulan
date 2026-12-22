# Panduan membuat dan menyimpan kunci penanda tangan rilis

Tugas 94 (PS-2, PS-3). Langkah ini dikerjakan pemilik sendiri karena kunci adalah identitas pemilik dan
sandinya hanya diketik pemilik. Claude tidak pernah melihat atau menyimpan sandi ini.

**Penting:** semua versi Dapur Sebulan harus ditandatangani dengan kunci yang sama. Kalau kunci atau
sandinya hilang, aplikasi yang sudah terpasang di HP ibu-ibu tidak bisa diperbarui lagi, dan Google tidak
bisa memulihkannya. Karena itu kunci disimpan minimal di dua tempat yang berbeda.

## 1. Buat folder rahasia di luar repositori

Folder ini tidak berada di dalam folder proyek, jadi tidak mungkin ikut ter-commit ke GitHub.

```powershell
New-Item -ItemType Directory -Force "$HOME\DapurSebulan-rahasia"
```

## 2. Buat kunci

Ganti `NAMA PEMILIK` dengan nama yang akan didaftarkan ke verifikasi pengembang Android. Perintah ini
menanyakan sandi dua kali (sandi penyimpanan kunci, lalu sandi kunci; boleh sama). Pakai sandi panjang
yang belum pernah dipakai di tempat lain, dan langsung simpan di pengelola sandi.

```powershell
& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v -keystore "$HOME\DapurSebulan-rahasia\dapur-sebulan-rilis.jks" -alias dapur-sebulan -keyalg RSA -keysize 4096 -validity 10950 -dname "CN=NAMA PEMILIK, O=Dapur Sebulan, C=ID"
```

Masa berlakunya 30 tahun, sesuai saran Android (paling sedikit 25 tahun).

## 3. Tulis berkas pengaturan tanda tangan

Buat berkas `$HOME\DapurSebulan-rahasia\keystore.properties` dengan Notepad, isinya seperti ini (ganti
kedua sandi):

```properties
storeFile=dapur-sebulan-rilis.jks
storePassword=SANDI PENYIMPANAN KUNCI
keyAlias=dapur-sebulan
keyPassword=SANDI KUNCI
```

`storeFile` boleh nama berkas saja kalau `.jks` ada di folder yang sama. Build rilis (tugas 95) membaca
berkas ini dari `$HOME\DapurSebulan-rahasia\keystore.properties`. Kalau disimpan di tempat lain, sebutkan
jalurnya dengan `-PkunciRilis=<jalur>` atau variabel lingkungan `DAPUR_KUNCI_RILIS`.

## 4. Simpan dua salinan di tempat berbeda

Salin `dapur-sebulan-rilis.jks` ke minimal dua tempat, misalnya:

1. flashdisk atau harddisk luar yang disimpan di rumah, dan
2. folder pribadi di penyimpanan awan yang tidak dibagikan ke siapa pun.

Sandi disimpan terpisah dari berkas kunci, misalnya di pengelola sandi dan di kertas yang disimpan di
tempat aman. Jangan mengirim kunci atau sandi lewat WhatsApp atau email, dan jangan menaruhnya di folder
proyek atau Google Drive proyek.

## 5. Catat sidik sertifikat

Sidik sertifikat SHA-256 dipakai untuk verifikasi pengembang Android (PS-3) dan pemeriksaan T-PS-3. Sidik
ini bukan rahasia.

```powershell
& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -list -v -keystore "$HOME\DapurSebulan-rahasia\dapur-sebulan-rilis.jks" -alias dapur-sebulan
```

Salin baris `SHA256:` dari hasilnya ke catatan tugas 94 di spreadsheet.

## 6. Periksa bahwa kunci tidak ada di repositori

Jalankan dari folder proyek. Keduanya tidak boleh mencetak apa pun.

```powershell
git status --short --ignored | Select-String -Pattern "\.jks|\.keystore|keystore\.properties"
```

```powershell
git ls-files | Select-String -Pattern "\.jks$|\.keystore$|keystore\.properties"
```

`.gitignore` sudah mengabaikan `*.jks`, `*.keystore`, `keystore.properties`, dan folder `rahasia/`, tetapi
kunci tetap lebih aman disimpan di luar folder proyek.

## Tugas 94 selesai kalau

- berkas `.jks` ada di dua tempat yang berbeda, dan sandinya tersimpan terpisah,
- `keystore.properties` ada di `$HOME\DapurSebulan-rahasia`, dan
- kedua perintah di langkah 6 tidak mencetak apa pun.
