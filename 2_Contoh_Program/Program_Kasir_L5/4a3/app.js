// region 0: HEADER & DOKUMENTASI VERSI 4a
/**
 * ============================================================================
 * PROGRAM KASIR TOKO RETAIL "WARUNG MAKMUR JAYA" — VERSI 4a (WEB OOP + FP)
 * ============================================================================
 * Nama Berkas   : app.js (bersama index.html & styles.css)
 * Versi Program : Versi 4a — Contoh Referensi Utuh (Full Working Demo)
 * Status Tugas  : 100% Contoh Referensi (TIDAK ada tugas wajib / Missing Code)
 * Pengembang    : Rakhmat Dedi G
 *
 * Evolusi dari Versi 3f20 (Konsol 9 Bahasa) ke Versi 4a (Aplikasi Web):
 * - Pada Versi 3f20, logika bisnis PBO berjalan di terminal dengan persistensi
 *   berkas CSV lokal.
 * - Pada Versi 4a, seluruh pilar PBO tersebut tetap dipertahankan sebagai
 *   MODEL di balik layar aplikasi web (tanpa server, tanpa build tool, tanpa
 *   library eksternal), lalu DIPADUKAN secara tegas dengan:
 *     1. OOP (ES6+ Class) untuk entitas yang punya identitas & state berubah
 *        (`Barang`, `Pelanggan`, `StrategiPromo`, `ItemBelanja`, `Transaksi`,
 *        `KasirError`, `StorageRepository`).
 *     2. Functional Programming (Pure Functions & Immutability) untuk proses
 *        pencarian, filter kategori/status, statistik dashboard, agregasi SKU,
 *        dan pengurutan riwayat (`.filter()`, `.map()`, `.reduce()`, `[...arr]`).
 *     3. Client-Side MVC:
 *        - Model      : region 1 s.d. region 8 (di berkas app.js ini)
 *        - View       : index.html + styles.css
 *        - Controller : region 9 (`KasirWebController`, di berkas app.js ini)
 *
 * Kenapa Model & Controller Disatukan di 1 File `app.js`?
 * - Jika memakai ES Modules (`import`/`export`), Chrome & Edge memblokir akses
 *   file lokal (`file://`) karena kebijakan keamanan CORS. Dengan 1 file
 *   `app.js` yang dibagi tegas memakai `// region`, aplikasi langsung jalan
 *   100% offline cukup dengan klik ganda `index.html`, sekaligus siap di-host
 *   gratis di GitHub Pages.
 *
 * Keterkaitan dengan Versi 4b1, 4b2, dan 4b3:
 * - Di Versi 4a, `StorageRepository` menyimpan data ke `localStorage` browser.
 * - Di Versi 4b1 (PHP + SQLite), 4b2 (Python Flask + SQLite), dan 4b3
 *   (Node.js + SQLite), Model OOP + Database dipindahkan ke server backend
 *   melalui kontrak REST API JSON yang sama.
 *
 * Standar Penamaan Internasional (Airbnb / MDN JavaScript Style):
 * - Class / Error     : PascalCase (`BarangKonsumsi`, `PembayaranKurangError`)
 * - Function / Method : camelCase (`hitungTotalPotensiHematFP`, `redeemPoin`)
 * - Field Privat      : `#namaField` (ES2022 Private Class Fields)
 * - Konstanta Global  : UPPER_SNAKE_CASE (`STORAGE_KEYS`, `KATALOG_MASTER_20_DATA`)
 *
 * Komparasi Singkat dengan C++ & Java (Aturan 13):
 * - Java memiliki keyword `abstract class` & `interface` yang dicek compiler,
 *   sedangkan JavaScript memeriksa instansiasi kelas abstrak saat runtime via
 *   guard `if (new.target === Barang)`.
 * - Java memiliki multi-catch bertipe (`catch (StokTidakCukupException e)`),
 *   sedangkan JavaScript memakai satu `catch (err)` lalu mengecek `instanceof`.
 * - C++/Java lazim mengolah koleksi dengan loop `for`; di JS modern operasi
 *   transformasi & agregasi sangat bersih memakai `.filter()`, `.map()`, dan
 *   `.reduce()` (serupa Java Stream API / C++ ranges).
 * ============================================================================
 */
// endregion

"use strict";

// ============================================================================
// [MVC: MODEL] — DATA KONFIGURASI, PURE FUNCTIONS FP, OOP CLASS, & REPOSITORY
// ============================================================================

// region 1: [MODEL - KONFIGURASI, IDENTITAS, & MASTER 20 BARANG (BRG01-BRG20)]

const APP_META = Object.freeze({
  namaToko: "WARUNG MAKMUR JAYA",
  alamatToko: "Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung",
  versiLabel: "Web Versi 4a3 (Tailwind CSS Statis + OOP Class + Functional Programming)",
  pengembang: "Rakhmat Dedi G",
  prefixTransaksi: "TRX261201-",
  tanggalReferensiShift: "01-12-2026",
  waktuTransaksiTetap: "01/12/2026 11:00 WIB",
});

const STORAGE_KEYS = Object.freeze({
  katalog: "wmj_v4a3_katalog_v1",
  pelanggan: "wmj_v4a3_pelanggan_v1",
  riwayat: "wmj_v4a3_riwayat_v1",
  counter: "wmj_v4a3_counter_v1",
  learningMode: "wmj_v4a3_learning_mode_v1",
});

const LEARNING_DISCLAIMER =
  "Catatan: Label ini & penjelasan kode hanya sarana pembelajaran — bukan bagian yang wajib dibuat pada aplikasi kasir sungguhan.";

const LEARN_HINTS = Object.freeze({
  "fp-ringkasan-katalog": Object.freeze({
    paradigma: "FP",
    title: "hitungRingkasanKatalogFP()",
    desc: "Menggunakan .reduce() untuk menghitung jumlah produk, total stok, serta jumlah barang layak, diskon, dan tidak layak dalam satu objek baru tanpa mengubah array katalog asli.",
    anchor: "fp-ringkasan-katalog",
  }),
  "oop-barang": Object.freeze({
    paradigma: "OOP",
    title: "Barang.isLayakJual() (Polimorfisme)",
    desc: "Setiap subclass meng-override aturan kelayakan sendiri: BarangKonsumsi mengecek tanggal kedaluwarsa, sedangkan BarangRumahTangga mengecek kondisi kemasan.",
    anchor: "oop-barang",
  }),
  "fp-potensi-hemat": Object.freeze({
    paradigma: "FP",
    title: "hitungTotalPotensiHematFP()",
    desc: "Pipeline .filter() + .reduce() murni yang menjumlahkan potongan harga 1 unit dari setiap produk yang masih layak jual dan sedang diskon.",
    anchor: "fp-potensi-hemat",
  }),
  "fp-omset-shift": Object.freeze({
    paradigma: "FP",
    title: "hitungOmsetShiftFP()",
    desc: "Menggunakan .reduce() untuk menjumlahkan totalAkhir dari seluruh nota yang tersimpan di riwayat transaksi.",
    anchor: "fp-omset-shift",
  }),
  "fp-filter-pipeline": Object.freeze({
    paradigma: "FP",
    title: "filterBarangTersediaFP()",
    desc: "Menggabungkan pencarian teks, filter kategori, dan filter status memakai .filter() berantai tanpa menghapus atau mengubah 20 barang asli di katalog.",
    anchor: "fp-filter-pipeline",
  }),
  "oop-pelanggan": Object.freeze({
    paradigma: "OOP",
    title: "Hierarki Pelanggan (Polimorfisme)",
    desc: "PelangganReguler tidak mendapat atau menukar poin, sedangkan PelangganMember memperoleh 1 poin per Rp 100 dan mendukung redeem minimal 1.000 poin.",
    anchor: "oop-pelanggan",
  }),
  "oop-promo": Object.freeze({
    paradigma: "OOP",
    title: "StrategiPromo (Strategy Pattern)",
    desc: "Memisahkan aturan tiap promo (Normal, Jumat Berkah, Hari Raya, Bundling) ke kelas terpisah agar mudah ditambah tanpa membongkar class Transaksi.",
    anchor: "oop-promo",
  }),
  "fp-format-parse": Object.freeze({
    paradigma: "FP",
    title: "parseAngkaBulatFP() & formatAngkaRibuan()",
    desc: "Pure function dua arah: mengubah ketikan angka menjadi tampilan bertitik ribuan (101.000) sekaligus mengembalikannya menjadi bilangan bulat murni (101000) saat checkout.",
    anchor: "fp-format-parse",
  }),
  "oop-transaksi": Object.freeze({
    paradigma: "OOP",
    title: "Transaksi.buildStrukTeks()",
    desc: "Menyusun teks nota resmi 82 kolom yang dipakai seragam oleh pratinjau layar, tombol Unduh Nota .txt, dan tombol Cetak Struk.",
    anchor: "oop-transaksi",
  }),
  "fp-urut-riwayat": Object.freeze({
    paradigma: "FP",
    title: "urutkanRiwayatTerbaruFP()",
    desc: "Menyalin array dengan [...riwayat] sebelum .sort() agar urutan array riwayat asli tidak ikut termutasi (aman di atas 999 transaksi).",
    anchor: "fp-urut-riwayat",
  }),
  "oop-storage": Object.freeze({
    paradigma: "OOP",
    title: "StorageRepository (localStorage)",
    desc: "Menyimpan katalog, saldo poin member, dan riwayat transaksi ke browser agar tetap bertahan saat refresh (F5). Pada Versi 4b1–4b3, lapisan ini diganti SQLite di server.",
    anchor: "oop-storage",
  }),
});

/**
 * Seluruh 20 produk resmi Master Warung Makmur Jaya (BRG01-BRG20) lintas
 * 7 kategori dan 2 subclass (`BarangKonsumsi` & `BarangRumahTangga`).
 * Tanggal referensi shift: 01-12-2026.
 * Status hasil evaluasi polimorfik:
 *   - 11 LAYAK
 *   - 7  DISKON (5x BarangKonsumsi <= 14 hari [20%], 2x RUSAK_RINGAN [15%])
 *   - 2  TIDAK LAYAK (BRG12 kedaluwarsa, BRG16 RUSAK_BERAT)
 * Item skenario uji utama (TS-PRIMARY): BRG05, BRG18, BRG09, BRG16.
 */
const KATALOG_MASTER_20_DATA = Object.freeze([
  Object.freeze({ kode: "BRG01", nama: "Beras Ramos Pandan Wangi 5 kg", kategori: "Sembako", jenis: "BarangKonsumsi", harga: 68000, stok: 25, satuan: "Karung", info: "20-08-2027" }),
  Object.freeze({ kode: "BRG02", nama: "Minyak Goreng Sawit 2 L", kategori: "Sembako", jenis: "BarangKonsumsi", harga: 34000, stok: 30, satuan: "Pouch", info: "15-09-2027" }),
  Object.freeze({ kode: "BRG03", nama: "Gula Pasir Kristal Putih 1 kg", kategori: "Sembako", jenis: "BarangKonsumsi", harga: 16500, stok: 40, satuan: "Bungkus", info: "30-11-2027" }),
  Object.freeze({ kode: "BRG04", nama: "Tepung Terigu Serbaguna 1 kg", kategori: "Sembako", jenis: "BarangKonsumsi", harga: 12000, stok: 35, satuan: "Bungkus", info: "12-12-2026" }),
  Object.freeze({ kode: "BRG05", nama: "Telur Ayam Broiler Negeri 1 kg", kategori: "Sembako", jenis: "BarangKonsumsi", harga: 28000, stok: 50, satuan: "Karpet", info: "10-12-2026" }),
  Object.freeze({ kode: "BRG06", nama: "Kopi Bubuk Robusta Lampung 250 g", kategori: "Minuman", jenis: "BarangKonsumsi", harga: 18000, stok: 30, satuan: "Bungkus", info: "08-12-2026" }),
  Object.freeze({ kode: "BRG07", nama: "Teh Celup Melati Kotak 25s", kategori: "Minuman", jenis: "BarangKonsumsi", harga: 7500, stok: 50, satuan: "Kotak", info: "15-06-2027" }),
  Object.freeze({ kode: "BRG08", nama: "Susu Kental Manis Putih 370 g", kategori: "Minuman", jenis: "BarangKonsumsi", harga: 12500, stok: 45, satuan: "Kaleng", info: "14-12-2026" }),
  Object.freeze({ kode: "BRG09", nama: "Air Mineral Galon 19 L", kategori: "Minuman", jenis: "BarangKonsumsi", harga: 20000, stok: 20, satuan: "Galon", info: "15-10-2027" }),
  Object.freeze({ kode: "BRG10", nama: "Sirup Marjan Boudoin Cocopandan 460 ml", kategori: "Minuman", jenis: "BarangKonsumsi", harga: 22000, stok: 25, satuan: "Botol", info: "20-05-2027" }),
  Object.freeze({ kode: "BRG11", nama: "Biskuit Kelapa Kaleng 450 g", kategori: "Makanan Ringan", jenis: "BarangKonsumsi", harga: 25000, stok: 20, satuan: "Kaleng", info: "01-03-2027" }),
  Object.freeze({ kode: "BRG12", nama: "Mie Instan Goreng Spesial 85 g", kategori: "Makanan Cepat Saji", jenis: "BarangKonsumsi", harga: 3500, stok: 100, satuan: "Bungkus", info: "20-11-2026" }),
  Object.freeze({ kode: "BRG13", nama: "Kecap Manis Botol 600 ml", kategori: "Bumbu Dapur", jenis: "BarangKonsumsi", harga: 21000, stok: 30, satuan: "Botol", info: "10-04-2027" }),
  Object.freeze({ kode: "BRG14", nama: "Saus Sambal Ekstra Pedas Botol 335 ml", kategori: "Bumbu Dapur", jenis: "BarangKonsumsi", harga: 15000, stok: 35, satuan: "Botol", info: "11-12-2026" }),
  Object.freeze({ kode: "BRG15", nama: "Sabun Mandi Batang 85 g", kategori: "Perlengkapan Mandi", jenis: "BarangRumahTangga", harga: 4500, stok: 70, satuan: "Batang", info: "RUSAK_RINGAN" }),
  Object.freeze({ kode: "BRG16", nama: "Sampo Rambut Anti Ketombe Botol 160 ml", kategori: "Perlengkapan Mandi", jenis: "BarangRumahTangga", harga: 24000, stok: 25, satuan: "Botol", info: "RUSAK_BERAT" }),
  Object.freeze({ kode: "BRG17", nama: "Pasta Gigi Perlindungan Enamel 120 g", kategori: "Perlengkapan Mandi", jenis: "BarangRumahTangga", harga: 13500, stok: 40, satuan: "Tube", info: "BAIK" }),
  Object.freeze({ kode: "BRG18", nama: "Deterjen Bubuk Konsentrat 800 g", kategori: "Perlengkapan Rumah", jenis: "BarangRumahTangga", harga: 19500, stok: 35, satuan: "Bungkus", info: "RUSAK_RINGAN" }),
  Object.freeze({ kode: "BRG19", nama: "Cairan Pencuci Piring Jeruk Nipis 750 ml", kategori: "Perlengkapan Rumah", jenis: "BarangRumahTangga", harga: 14000, stok: 45, satuan: "Pouch", info: "BAIK" }),
  Object.freeze({ kode: "BRG20", nama: "Pembersih Lantai Karbol Wangi Pouch 780 ml", kategori: "Perlengkapan Rumah", jenis: "BarangRumahTangga", harga: 13000, stok: 30, satuan: "Pouch", info: "BAIK" }),
]);

const PELANGGAN_SEED_DATA = Object.freeze([
  Object.freeze({ id: "PLG-05", nama: "Umum (Tanpa Nama)", tipe: "Reguler", noMember: "-", poin: 0 }),
  Object.freeze({ id: "PLG-01", nama: "Ibu Sari", tipe: "Reguler", noMember: "-", poin: 0 }),
  Object.freeze({ id: "PLG-02", nama: "Pak Andi", tipe: "Member", noMember: "MBR-2026-01", poin: 1200 }),
  Object.freeze({ id: "PLG-03", nama: "Mba Rina", tipe: "Member", noMember: "MBR-2026-02", poin: 0 }),
  Object.freeze({ id: "PLG-04", nama: "Bu Dewi", tipe: "Member", noMember: "MBR-2026-03", poin: 12500 }),
]);

// endregion

// region 2: [MODEL - FUNCTIONAL PROGRAMMING (PURE FUNCTIONS & IMMUTABILITY)]
/**
 * SELURUH fungsi di region ini adalah PURE FUNCTIONS:
 * 1. Input sama -> output selalu sama (deterministik).
 * 2. TIDAK mengubah (memutasi) array/objek parameter asli.
 * 3. TIDAK menyentuh DOM, localStorage, atau variabel global yang berubah.
 * Mengapa FP dipilih di sini? Karena operasi pencarian, filter, dan statistik
 * jauh lebih ringkas, aman dari bug efek samping, dan mudah diuji terpisah.
 */

/** Pure formatter angka menjadi format Rupiah bertitik ribuan (mis. 22400 -> "22.400"). */
const formatAngkaRibuan = (nominal) => {
  const num = Number(nominal);
  if (!Number.isFinite(num)) return "0";
  const n = Math.trunc(num);
  if (n === 0) return "0";
  const negatif = n < 0;
  const digit = String(negatif ? -n : n).split("");
  const hasil = digit.reduceRight((acc, ch, idx) => {
    const jarakDariKanan = digit.length - 1 - idx;
    const perluTitik = jarakDariKanan > 0 && jarakDariKanan % 3 === 0;
    return perluTitik ? ch + "." + acc : ch + acc;
  }, "");
  return negatif ? "-" + hasil : hasil;
};

/** Pure formatter lengkap dengan awalan "Rp ". */
const formatRupiah = (nominal) => `Rp ${formatAngkaRibuan(nominal)}`;

/** Pure parser input angka bertitik ribuan (mis. "101.000" -> 101000, "-500" -> -500, "" -> 0). */
const parseAngkaBulatFP = (teks) => {
  const s = String(teks ?? "").trim();
  if (s === "") return 0;
  const negatif = s.startsWith("-");
  const digits = s.replace(/\D/g, "");
  if (digits === "") return 0;
  const num = Number(digits);
  if (!Number.isFinite(num)) return 0;
  return negatif ? -Math.trunc(num) : Math.trunc(num);
};

/** FP (.map + Set + spread): mengekstrak daftar kategori unik tanpa hardcode manual. */
const daftarKategoriUnikFP = (daftarBarang) =>
  [...new Set(daftarBarang.map((barang) => barang.getKategori()))];

/** FP (.filter): menyaring barang berdasarkan kategori tanpa mengubah array asli. */
const filterBerdasarkanKategoriFP = (daftarBarang, kategori) => {
  if (!kategori || kategori === "SEMUA") return [...daftarBarang];
  const target = kategori.toLowerCase();
  return daftarBarang.filter((barang) => barang.getKategori().toLowerCase() === target);
};

/** FP (Pipeline .filter berantai): gabungkan pencarian teks + filter kategori + filter status. */
const filterBarangTersediaFP = (daftarBarang, kataKunci = "", kategori = "SEMUA", filterStatus = "SEMUA") => {
  const kw = String(kataKunci || "").trim().toLowerCase();
  const hasilKategori = filterBerdasarkanKategoriFP(daftarBarang, kategori);

  const hasilCari = kw === ""
    ? hasilKategori
    : hasilKategori.filter(
        (barang) =>
          barang.getKode().toLowerCase().includes(kw) ||
          barang.getNama().toLowerCase().includes(kw) ||
          barang.getKategori().toLowerCase().includes(kw)
      );

  if (filterStatus === "LAYAK") {
    return hasilCari.filter((barang) => barang.getLabelStatusJual() === "LAYAK");
  }
  if (filterStatus === "DISKON") {
    return hasilCari.filter((barang) => barang.getLabelStatusJual().startsWith("DISKON"));
  }
  if (filterStatus === "TIDAK_LAYAK") {
    return hasilCari.filter((barang) => !barang.isLayakJual());
  }
  return hasilCari;
};

/** FP (.filter + .reduce): total potensi hemat (selisih harga normal - harga jual) khusus barang layak jual. */
const hitungTotalPotensiHematFP = (daftarBarang) =>
  daftarBarang
    .filter((barang) => barang.isLayakJual())
    .reduce((total, barang) => total + barang.hitungNominalDiskon(), 0);

/** FP (.reduce): merangkum statistik katalog menjadi satu objek baru (immutable accumulator). */
const hitungRingkasanKatalogFP = (daftarBarang) =>
  daftarBarang.reduce(
    (acc, barang) => {
      const status = barang.getLabelStatusJual();
      return {
        totalProduk: acc.totalProduk + 1,
        totalStok: acc.totalStok + barang.getStok(),
        jumlahLayak: acc.jumlahLayak + (status === "LAYAK" ? 1 : 0),
        jumlahDiskon: acc.jumlahDiskon + (status.startsWith("DISKON") ? 1 : 0),
        jumlahTidakLayak: acc.jumlahTidakLayak + (!barang.isLayakJual() ? 1 : 0),
      };
    },
    { totalProduk: 0, totalStok: 0, jumlahLayak: 0, jumlahDiskon: 0, jumlahTidakLayak: 0 }
  );

/** FP (.map + .reduce): menghitung total tagihan keranjang dari array objek ItemBelanja. */
const hitungTotalBelanjaFP = (daftarItem) =>
  daftarItem
    .map((item) => item.hitungSubtotal())
    .reduce((total, subtotal) => total + subtotal, 0);

/** FP (.reduce immutable): menggabungkan total kuantitas per SKU agar multi-baris tetap terhitung PromoBundling. */
const agregasiQtyPerSkuFP = (daftarItem) =>
  daftarItem.reduce((acc, item) => {
    const barang = item && item.getBarang();
    if (!barang) return acc;
    const kode = barang.getKode().toUpperCase();
    return {
      ...acc,
      [kode]: (acc[kode] || 0) + item.getKuantitas(),
    };
  }, {});

/** FP (.map): menghasilkan daftar opsi dropdown promo dari array objek StrategiPromo. */
const buatDaftarLabelPromoFP = (daftarPromo) =>
  daftarPromo.map((promo, index) => ({
    index,
    kode: promo.getKodePromo(),
    nama: promo.getNamaPromo(),
    deskripsi: promo.getDeskripsiPromo(),
  }));

/** FP (non-mutating copy + sort): mengurutkan riwayat dari nomor nota terbaru (aman > 999) tanpa mutasi. */
const extractNomorUrutNota = (noTrx) => {
  const m = /-(\d+)$/.exec(String(noTrx || ""));
  return m ? Number(m[1]) : 0;
};

const urutkanRiwayatTerbaruFP = (riwayat) =>
  [...riwayat].sort((a, b) => {
    const diff = extractNomorUrutNota(b.noTransaksi) - extractNomorUrutNota(a.noTransaksi);
    return diff !== 0 ? diff : String(b.noTransaksi).localeCompare(String(a.noTransaksi));
  });

/** Pure helper pemformat tanggal lokal `YYYY-MM-DD` dan stempel waktu lengkap `DD/MM/YYYY HH:mm:ss WIB`. */
const toIsoDateLocalFP = (dateObj) => {
  const y = dateObj.getFullYear();
  const m = String(dateObj.getMonth() + 1).padStart(2, "0");
  const d = String(dateObj.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
};

const formatWaktuSekarangWIB = (nowDate = new Date()) => {
  const parts = new Intl.DateTimeFormat("en-GB", {
    timeZone: "Asia/Jakarta",
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
    hour12: false,
  })
    .formatToParts(nowDate)
    .reduce((acc, part) => (part.type === "literal" ? acc : { ...acc, [part.type]: part.value }), {});
  const dd = parts.day;
  const mm = parts.month;
  const yyyy = parts.year;
  const hh = parts.hour === "24" ? "00" : parts.hour;
  const min = parts.minute;
  const ss = parts.second;
  return {
    display: `${dd}/${mm}/${yyyy} ${hh}:${min}:${ss} WIB`,
    iso: `${yyyy}-${mm}-${dd}`,
  };
};

/** Pure FP parser tanggal transaksi (mendukung `waktuIso` baru maupun teks lama `DD/MM/YYYY HH:mm WIB`). */
const parseTanggalTrxFP = (trx) => {
  if (!trx || typeof trx !== "object") return "";
  if (typeof trx.waktuIso === "string" && /^\d{4}-\d{2}-\d{2}$/.test(trx.waktuIso)) {
    return trx.waktuIso;
  }
  const m = /(\d{2})\/(\d{2})\/(\d{4})/.exec(String(trx.waktu || ""));
  if (m) {
    return `${m[3]}-${m[2]}-${m[1]}`;
  }
  return "";
};

/** FP (.filter): menyaring riwayat transaksi berdasarkan mode waktu tanpa memutasi array asli. */
const filterRiwayatByWaktuFP = (riwayat, mode, tglAwal = "", tglAkhir = "", refDate = new Date()) => {
  if (!Array.isArray(riwayat) || mode === "SEMUA" || !mode) {
    return Array.isArray(riwayat) ? [...riwayat] : [];
  }
  const todayIso = formatWaktuSekarangWIB(refDate).iso;
  const [yy, mm, dd] = todayIso.split("-").map(Number);
  const startOfWeek = new Date(Date.UTC(yy, mm - 1, dd));
  const dayOffsetMon = (startOfWeek.getUTCDay() + 6) % 7; // Senin = 0, Minggu = 6
  startOfWeek.setUTCDate(startOfWeek.getUTCDate() - dayOffsetMon);
  const endOfWeek = new Date(Date.UTC(startOfWeek.getUTCFullYear(), startOfWeek.getUTCMonth(), startOfWeek.getUTCDate() + 6));
  const weekStartIso = startOfWeek.toISOString().slice(0, 10);
  const weekEndIso = endOfWeek.toISOString().slice(0, 10);
  const monthPrefix = todayIso.slice(0, 7);

  if (mode === "PERIODE" && tglAwal && tglAkhir && tglAwal > tglAkhir) {
    return [];
  }

  return riwayat.filter((trx) => {
    const trxIso = parseTanggalTrxFP(trx);
    if (!trxIso) return false;
    if (mode === "HARI_INI") return trxIso === todayIso;
    if (mode === "MINGGU_INI") return trxIso >= weekStartIso && trxIso <= weekEndIso;
    if (mode === "BULAN_INI") return trxIso.startsWith(monthPrefix);
    if (mode === "PERIODE") {
      if (tglAwal && trxIso < tglAwal) return false;
      if (tglAkhir && trxIso > tglAkhir) return false;
      return true;
    }
    return true;
  });
};

/** FP (.reduce): menghitung total omset shift dari seluruh nota tersimpan. */
const hitungOmsetShiftFP = (riwayat) =>
  riwayat.reduce((total, trx) => total + (Number(trx.totalAkhir) || 0), 0);

/** Pure helper pembuat nomor nota 3 digit (`TRX261201-001`). */
const formatNomorTransaksi = (nomorUrut) =>
  `${APP_META.prefixTransaksi}${String(nomorUrut).padStart(3, "0")}`;

// endregion

// region 3: [MODEL - OOP: HIERARKI CUSTOM ERROR (KasirError)]
/**
 * Mengapa OOP untuk error? Agar tiap pelanggaran aturan bisnis membawa tipe
 * kelas dan konteks angka spesifik (stok, saldo poin, kekurangan bayar), bukan
 * sekadar string error generik.
 */

class KasirError extends Error {
  constructor(pesan) {
    super(pesan);
    this.name = this.constructor.name;
  }
}

class StokTidakCukupError extends KasirError {
  #kodeBarang;
  #diminta;
  #stokTersedia;

  constructor(kodeBarang, diminta, stokTersedia, pesan) {
    super(pesan);
    this.#kodeBarang = kodeBarang;
    this.#diminta = diminta;
    this.#stokTersedia = stokTersedia;
  }

  getKodeBarang() { return this.#kodeBarang; }
  getDiminta() { return this.#diminta; }
  getStokTersedia() { return this.#stokTersedia; }
}

class BarangTidakLayakJualError extends KasirError {
  #kodeBarang;
  #statusKelayakan;

  constructor(kodeBarang, statusKelayakan, pesan) {
    super(pesan);
    this.#kodeBarang = kodeBarang;
    this.#statusKelayakan = statusKelayakan;
  }

  getKodeBarang() { return this.#kodeBarang; }
  getStatusKelayakan() { return this.#statusKelayakan; }
}

class PoinTidakCukupError extends KasirError {
  #poinDiminta;
  #saldoTersedia;

  constructor(poinDiminta, saldoTersedia, pesan) {
    super(pesan);
    this.#poinDiminta = poinDiminta;
    this.#saldoTersedia = saldoTersedia;
  }

  getPoinDiminta() { return this.#poinDiminta; }
  getSaldoTersedia() { return this.#saldoTersedia; }
}

class PembayaranKurangError extends KasirError {
  #tagihanAkhir;
  #uangDibayar;

  constructor(tagihanAkhir, uangDibayar, pesan) {
    super(pesan);
    this.#tagihanAkhir = tagihanAkhir;
    this.#uangDibayar = uangDibayar;
  }

  getTagihanAkhir() { return this.#tagihanAkhir; }
  getUangDibayar() { return this.#uangDibayar; }
  getKekurangan() { return Math.max(0, this.#tagihanAkhir - this.#uangDibayar); }
}

// endregion

// region 4: [MODEL - OOP: KONTRAK ABSTRAK & STRATEGY PATTERN PROMO]
/**
 * Kolaborasi OOP + FP di sini:
 * - OOP `StrategiPromo` memungkinkan pemilihan algoritma promo secara polimorfik
 *   (tanpa rantai `if-else` raksasa di `Transaksi`).
 * - Di dalam method `hitungPotonganPromo()`, kita memakai pure functions FP
 *   (`.filter().reduce()` & `agregasiQtyPerSkuFP`) agar kalkulasi bersih.
 */

class Diskonable {
  constructor() {
    if (new.target === Diskonable) {
      throw new TypeError("Kontrak Diskonable tidak dapat diinstansiasi langsung!");
    }
  }
  hitungNominalDiskon() { throw new Error("Wajib diimplementasikan!"); }
  hitungHargaSetelahDiskon() { throw new Error("Wajib diimplementasikan!"); }
  getLabelDiskon() { throw new Error("Wajib diimplementasikan!"); }
}

class Cetakable {
  constructor() {
    if (new.target === Cetakable) {
      throw new TypeError("Kontrak Cetakable tidak dapat diinstansiasi langsung!");
    }
  }
  formatTeksCetak() { throw new Error("Wajib diimplementasikan!"); }
}

class StrategiPromo {
  constructor() {
    if (new.target === StrategiPromo) {
      throw new TypeError("Kelas abstrak StrategiPromo tidak dapat diinstansiasi langsung!");
    }
  }
  getKodePromo() { throw new Error("Wajib di-override!"); }
  getNamaPromo() { throw new Error("Wajib di-override!"); }
  getDeskripsiPromo() { throw new Error("Wajib di-override!"); }
  hitungPotonganPromo(_daftarItem, _totalTagihan) { throw new Error("Wajib di-override!"); }
}

class PromoNormal extends StrategiPromo {
  getKodePromo() { return "NORMAL"; }
  getNamaPromo() { return "Tanpa Promo"; }
  getDeskripsiPromo() { return "Harga normal setelah diskon kondisi produk"; }
  hitungPotonganPromo(_daftarItem, _totalTagihan) { return 0; }
}

class PromoJumatBerkah extends StrategiPromo {
  getKodePromo() { return "JUMAT"; }
  getNamaPromo() { return "Promo Jumat Berkah"; }
  getDeskripsiPromo() { return "Diskon ekstra 10% kategori Sembako/Minuman (min. Rp 30.000)"; }

  hitungPotonganPromo(daftarItem, totalTagihan) {
    if (!Array.isArray(daftarItem) || totalTagihan < 30000) return 0;
    // Kombinasi OOP + FP: filter item eligible lalu reduce subtotalnya
    const subtotalEligible = daftarItem
      .filter((item) => {
        const kategori = item && item.getBarang() ? item.getBarang().getKategori().toLowerCase() : "";
        return kategori === "sembako" || kategori === "minuman";
      })
      .reduce((sum, item) => sum + item.hitungSubtotal(), 0);
    return Math.min(totalTagihan, Math.trunc((subtotalEligible * 10) / 100));
  }
}

class PromoHariRaya extends StrategiPromo {
  getKodePromo() { return "RAYA"; }
  getNamaPromo() { return "Promo Hari Raya"; }
  getDeskripsiPromo() { return "Potongan langsung Rp 10.000 (min. belanja Rp 75.000)"; }

  hitungPotonganPromo(_daftarItem, totalTagihan) {
    return totalTagihan >= 75000 ? Math.min(totalTagihan, 10000) : 0;
  }
}

class PromoBundling extends StrategiPromo {
  getKodePromo() { return "BUNDLING"; }
  getNamaPromo() { return "Promo Bundling"; }
  getDeskripsiPromo() { return "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama"; }

  hitungPotonganPromo(daftarItem, totalTagihan) {
    if (!Array.isArray(daftarItem) || totalTagihan <= 0) return 0;
    // Kombinasi OOP + FP: gunakan agregasiQtyPerSkuFP (reduce immutable)
    const qtyPerSku = agregasiQtyPerSkuFP(daftarItem);
    const totalPotongan = Object.values(qtyPerSku).reduce(
      (sum, qty) => sum + (qty >= 3 ? Math.trunc(qty / 3) * 2500 : 0),
      0
    );
    return Math.min(totalTagihan, totalPotongan);
  }
}

const buatDaftarPromo = () => [
  new PromoNormal(),
  new PromoJumatBerkah(),
  new PromoHariRaya(),
  new PromoBundling(),
];

// endregion

// region 5: [MODEL - OOP: HIERARKI ABSTRACT BARANG (+ satuan)]
/**
 * Penerapan Empat Pilar PBO:
 * - Abstraksi    : `Barang` tidak boleh diinstansiasi langsung (`new.target`).
 * - Enkapsulasi  : atribut sensitif dilindungi & stok hanya berubah lewat method.
 * - Pewarisan    : `BarangKonsumsi` & `BarangRumahTangga` memperluas `Barang`.
 * - Polimorfisme : `@override` `isLayakJual()`, `hitungHargaJual()`, `getInfoKhusus()`.
 */

class Barang {
  constructor(kode, nama, kategori, harga, stok, satuan = "unit") {
    if (new.target === Barang) {
      throw new TypeError("Kelas abstrak Barang tidak dapat diinstansiasi langsung!");
    }
    this._kode = kode;
    this._nama = nama;
    this._kategori = kategori;
    this._harga = Math.max(0, Math.trunc(Number(harga) || 0));
    this._stok = Math.max(0, Math.trunc(Number(stok) || 0));
    this._satuan = String(satuan || "unit");
  }

  getKode() { return this._kode; }
  getNama() { return this._nama; }
  getKategori() { return this._kategori; }
  getHarga() { return this._harga; }
  getStok() { return this._stok; }
  getSatuan() { return this._satuan; }
  getGambarUrl() { return `./assets/products/${this._kode}.svg`; }

  setStok(stokBaru) {
    const raw = Number(stokBaru);
    if (!Number.isFinite(raw)) return;
    const nilai = Math.trunc(raw);
    if (nilai >= 0) {
      this._stok = nilai;
    }
  }

  isStokCukup(kuantitas) {
    return Number.isInteger(kuantitas) && kuantitas > 0 && kuantitas <= this._stok;
  }

  kurangiStok(kuantitas) {
    if (this.isStokCukup(kuantitas)) {
      this._stok -= kuantitas;
    }
  }

  // Kontrak abstrak yang wajib di-override oleh subclass
  isLayakJual() { throw new Error("Method abstrak isLayakJual() wajib di-override!"); }
  hitungHargaJual() { throw new Error("Method abstrak hitungHargaJual() wajib di-override!"); }
  getLabelStatusJual() { throw new Error("Method abstrak getLabelStatusJual() wajib di-override!"); }
  getJenisSubclass() { throw new Error("Method abstrak getJenisSubclass() wajib di-override!"); }
  getInfoKhusus() { throw new Error("Method abstrak getInfoKhusus() wajib di-override!"); }
  getInfoRingkasUI() { throw new Error("Method abstrak getInfoRingkasUI() wajib di-override!"); }
  getNilaiInfoMentah() { throw new Error("Method abstrak getNilaiInfoMentah() wajib di-override!"); }

  // Kontrak Diskonable
  hitungNominalDiskon() { return Math.max(0, this._harga - this.hitungHargaJual()); }
  hitungHargaSetelahDiskon() { return this.hitungHargaJual(); }
  getLabelDiskon() { return this.getLabelStatusJual(); }

  // Serialisasi JSON untuk localStorage (jembatan menuju REST JSON di Versi 4b!)
  toJSONObject() {
    return {
      kode: this._kode,
      nama: this._nama,
      kategori: this._kategori,
      jenis: this.getJenisSubclass(),
      harga: this._harga,
      stok: this._stok,
      satuan: this._satuan,
      info: this.getNilaiInfoMentah(),
    };
  }
}

class BarangKonsumsi extends Barang {
  static TANGGAL_REFERENSI_MS = Date.UTC(2026, 11, 1); // 01-12-2026
  #tanggalKadaluarsa;

  constructor(kode, nama, kategori, harga, stok, satuan, tanggalKadaluarsa) {
    super(kode, nama, kategori, harga, stok, satuan);
    this.#tanggalKadaluarsa = String(tanggalKadaluarsa || "");
  }

  getTanggalKadaluarsa() { return this.#tanggalKadaluarsa; }

  hitungSisaHari() {
    const match = /^(\d{2})-(\d{2})-(\d{4})$/.exec(this.#tanggalKadaluarsa);
    if (!match) return Number.MAX_SAFE_INTEGER;
    const day = Number(match[1]);
    const month = Number(match[2]);
    const year = Number(match[3]);
    const expMs = Date.UTC(year, month - 1, day);
    const check = new Date(expMs);
    if (
      Number.isNaN(expMs) ||
      check.getUTCFullYear() !== year ||
      check.getUTCMonth() !== month - 1 ||
      check.getUTCDate() !== day
    ) {
      return Number.MAX_SAFE_INTEGER;
    }
    return Math.trunc((expMs - BarangKonsumsi.TANGGAL_REFERENSI_MS) / 86400000);
  }

  isMendekatiKadaluarsa(ambangHari = 14) {
    const sisa = this.hitungSisaHari();
    return sisa >= 0 && sisa <= ambangHari;
  }

  isLayakJual() {
    return this._stok > 0 && this.hitungSisaHari() >= 0;
  }

  hitungHargaJual() {
    if (this.isLayakJual() && this.hitungSisaHari() <= 14) {
      return Math.trunc((this._harga * 80) / 100);
    }
    return this._harga;
  }

  getLabelStatusJual() {
    if (!this.isLayakJual()) return "TIDAK LAYAK";
    if (this.hitungSisaHari() <= 14) return "DISKON 20%";
    return "LAYAK";
  }

  getJenisSubclass() { return "BarangKonsumsi"; }
  getInfoKhusus() { return `[Info Konsumsi | Exp: ${this.#tanggalKadaluarsa}]`; }
  getInfoRingkasUI() {
    const sisa = this.hitungSisaHari();
    if (sisa < 0) return `Exp: ${this.#tanggalKadaluarsa} (Lewat!)`;
    if (sisa <= 14) return `Exp: ${this.#tanggalKadaluarsa} (${sisa} hr)`;
    return `Exp: ${this.#tanggalKadaluarsa}`;
  }
  getNilaiInfoMentah() { return this.#tanggalKadaluarsa; }
}

class BarangRumahTangga extends Barang {
  #kondisiKemasan;

  static #isKondisiValid(kondisi) {
    return kondisi === "BAIK" || kondisi === "RUSAK_RINGAN" || kondisi === "RUSAK_BERAT";
  }

  constructor(kode, nama, kategori, harga, stok, satuan, kondisiKemasan = "BAIK") {
    super(kode, nama, kategori, harga, stok, satuan);
    this.#kondisiKemasan = BarangRumahTangga.#isKondisiValid(kondisiKemasan) ? kondisiKemasan : "BAIK";
  }

  getKondisiKemasan() { return this.#kondisiKemasan; }
  setKondisiKemasan(kondisi) {
    if (BarangRumahTangga.#isKondisiValid(kondisi)) {
      this.#kondisiKemasan = kondisi;
    }
  }

  isLayakJual() {
    return this._stok > 0 && this.#kondisiKemasan !== "RUSAK_BERAT";
  }

  hitungHargaJual() {
    if (this.#kondisiKemasan === "RUSAK_RINGAN") {
      return Math.trunc((this._harga * 85) / 100);
    }
    return this._harga;
  }

  getLabelStatusJual() {
    if (!this.isLayakJual()) return "TIDAK LAYAK";
    if (this.#kondisiKemasan === "RUSAK_RINGAN") return "DISKON 15%";
    return "LAYAK";
  }

  getJenisSubclass() { return "BarangRumahTangga"; }
  getInfoKhusus() { return `[Info Rumah Tangga | Kemasan: ${this.#kondisiKemasan}]`; }
  getInfoRingkasUI() { return `Kemasan: ${this.#kondisiKemasan}`; }
  getNilaiInfoMentah() { return this.#kondisiKemasan; }
}

/** Factory function untuk merehidrasi objek JSON kembali menjadi instance subclass OOP. */
const buatObjekBarang = (row) => {
  if (row.jenis === "BarangRumahTangga") {
    return new BarangRumahTangga(row.kode, row.nama, row.kategori, row.harga, row.stok, row.satuan, row.info);
  }
  return new BarangKonsumsi(row.kode, row.nama, row.kategori, row.harga, row.stok, row.satuan, row.info);
};

// endregion

// region 6: [MODEL - OOP: HIERARKI ABSTRACT PELANGGAN]

class Pelanggan extends Cetakable {
  constructor(idPelanggan, namaPelanggan) {
    super();
    if (new.target === Pelanggan) {
      throw new TypeError("Kelas abstrak Pelanggan tidak dapat diinstansiasi langsung!");
    }
    this._idPelanggan = idPelanggan;
    this._namaPelanggan = namaPelanggan;
  }

  getIdPelanggan() { return this._idPelanggan; }
  getNamaPelanggan() { return this._namaPelanggan; }

  getJenisPelanggan() { throw new Error("Wajib di-override!"); }
  hitungPoinBaru(_totalBelanja) { throw new Error("Wajib di-override!"); }
  prosesPoinBelanja(_totalBelanja) { throw new Error("Wajib di-override!"); }
  getRingkasanStatus() { return `${this._namaPelanggan} [${this.getJenisPelanggan()}]`; }
  formatTeksCetak() { return this.getRingkasanStatus(); }
  toJSONObject() { throw new Error("Wajib di-override!"); }
}

class PelangganReguler extends Pelanggan {
  getJenisPelanggan() { return "Reguler"; }
  hitungPoinBaru(_totalBelanja) { return 0; }
  prosesPoinBelanja(_totalBelanja) { return 0; }

  toJSONObject() {
    return { id: this._idPelanggan, nama: this._namaPelanggan, tipe: "Reguler", noMember: "-", poin: 0 };
  }
}

class PelangganMember extends Pelanggan {
  static RUPIAH_PER_POIN = 100;
  static MIN_REDEEM_POIN = 1000;
  #noMember;
  #poin;

  constructor(idPelanggan, namaPelanggan, noMember, poinAwal = 0) {
    super(idPelanggan, namaPelanggan);
    this.#noMember = noMember;
    this.#poin = Math.max(0, Math.trunc(Number(poinAwal) || 0));
  }

  getNoMember() { return this.#noMember; }
  getPoin() { return this.#poin; }

  redeemPoin(jumlahPoin) {
    const req = Math.trunc(Number(jumlahPoin) || 0);
    if (req < PelangganMember.MIN_REDEEM_POIN) {
      throw new PoinTidakCukupError(
        req,
        this.#poin,
        `Penukaran minimal ${formatAngkaRibuan(PelangganMember.MIN_REDEEM_POIN)} poin ` +
        `(diminta: ${formatAngkaRibuan(req)} poin, saldo: ${formatAngkaRibuan(this.#poin)} poin).`
      );
    }
    if (req > this.#poin) {
      throw new PoinTidakCukupError(
        req,
        this.#poin,
        `Saldo poin tidak mencukupi (diminta: ${formatAngkaRibuan(req)} poin, ` +
        `saldo: ${formatAngkaRibuan(this.#poin)} poin).`
      );
    }
    this.#poin -= req;
    return req;
  }

  getJenisPelanggan() { return "Member"; }

  hitungPoinBaru(totalBelanja) {
    return Math.trunc(Math.max(0, totalBelanja) / PelangganMember.RUPIAH_PER_POIN);
  }

  prosesPoinBelanja(totalBelanja) {
    const poinBaru = this.hitungPoinBaru(totalBelanja);
    this.#poin += poinBaru;
    return poinBaru;
  }

  getRingkasanStatus() {
    return `${this._namaPelanggan} [Member: ${this.#noMember} | Saldo Poin: ${formatAngkaRibuan(this.#poin)} poin]`;
  }

  toJSONObject() {
    return {
      id: this._idPelanggan,
      nama: this._namaPelanggan,
      tipe: "Member",
      noMember: this.#noMember,
      poin: this.#poin,
    };
  }
}

const buatObjekPelanggan = (row) => {
  if (row.tipe === "Member") {
    return new PelangganMember(row.id, row.nama, row.noMember, row.poin);
  }
  return new PelangganReguler(row.id, row.nama);
};

// endregion

// region 7: [MODEL - OOP: ITEMBELANJA, TRANSAKSI, & FORMATTER NOTA .TXT]

class ItemBelanja extends Cetakable {
  #barang;
  #kuantitas;

  constructor(barang, kuantitas) {
    super();
    this.#barang = barang;
    this.#kuantitas = Math.max(0, Math.trunc(Number(kuantitas) || 0));
  }

  getBarang() { return this.#barang; }
  getKuantitas() { return this.#kuantitas; }
  setKuantitas(qtyBaru) {
    this.#kuantitas = Math.max(0, Math.trunc(Number(qtyBaru) || 0));
  }

  hitungSubtotal() {
    return this.#barang.hitungHargaJual() * this.#kuantitas;
  }

  formatTeksCetak() {
    return (
      `${this.#barang.getNama().padEnd(43, " ")} | ` +
      `${String(this.#kuantitas).padStart(3, " ")} | ` +
      `Rp ${formatAngkaRibuan(this.#barang.hitungHargaJual()).padStart(9, " ")} | ` +
      `Rp ${formatAngkaRibuan(this.hitungSubtotal()).padStart(10, " ")}`
    );
  }
}

class Transaksi {
  #noTransaksi;
  #pelanggan;
  #daftarItem;
  #strategiPromo;
  #poinDiredeem;
  #potonganRedeem;
  #uangBayar;
  #poinDidapat;
  #sudahLunas;

  constructor(noTransaksi, pelanggan = new PelangganReguler("PLG-01", "Ibu Sari")) {
    this.#noTransaksi = noTransaksi;
    this.#pelanggan = pelanggan;
    this.#daftarItem = [];
    this.#strategiPromo = new PromoNormal();
    this.#poinDiredeem = 0;
    this.#potonganRedeem = 0;
    this.#uangBayar = 0;
    this.#poinDidapat = 0;
    this.#sudahLunas = false;
  }

  getNoTransaksi() { return this.#noTransaksi; }
  getPelanggan() { return this.#pelanggan; }
  getDaftarItem() { return [...this.#daftarItem]; } // salinan agar list internal aman
  getStrategiPromo() { return this.#strategiPromo; }
  getPoinDiredeem() { return this.#poinDiredeem; }
  getPotonganRedeem() { return this.#potonganRedeem; }
  getUangBayar() { return this.#uangBayar; }
  getPoinDidapat() { return this.#poinDidapat; }
  isSudahLunas() { return this.#sudahLunas; }

  #ensureBelumLunas() {
    if (this.#sudahLunas) {
      throw new KasirError(`Transaksi ${this.#noTransaksi} sudah lunas dan tidak dapat diubah lagi.`);
    }
  }

  setPelanggan(pelanggan) {
    this.#ensureBelumLunas();
    this.#pelanggan = pelanggan;
  }

  setStrategiPromo(strategi) {
    this.#ensureBelumLunas();
    if (strategi instanceof StrategiPromo) {
      this.#strategiPromo = strategi;
    }
  }

  /** Validasi OOP domain: melempar BarangTidakLayakJualError atau StokTidakCukupError bila melanggar. */
  tambahItem(barang, kuantitas) {
    this.#ensureBelumLunas();
    if (!barang) {
      throw new KasirError("Produk tidak ditemukan di katalog.");
    }
    if (!barang.isLayakJual()) {
      throw new BarangTidakLayakJualError(
        barang.getKode(),
        barang.getLabelStatusJual(),
        `[${barang.getKode()}] ${barang.getNama()} tidak layak jual (${barang.getInfoRingkasUI()}).`
      );
    }
    const qty = Math.trunc(Number(kuantitas) || 0);
    if (qty <= 0) {
      throw new KasirError("Kuantitas belanja minimal 1 unit.");
    }
    const qtyDiKeranjang = this.#daftarItem
      .filter((it) => it.getBarang().getKode() === barang.getKode())
      .reduce((sum, it) => sum + it.getKuantitas(), 0);
    if (qtyDiKeranjang + qty > barang.getStok()) {
      throw new StokTidakCukupError(
        barang.getKode(),
        qtyDiKeranjang + qty,
        barang.getStok(),
        `Stok ${barang.getKode()} tidak cukup (diminta: ${qtyDiKeranjang + qty} ${barang.getSatuan()}, tersedia: ${barang.getStok()}).`
      );
    }
    this.#daftarItem.push(new ItemBelanja(barang, qty));
    return true;
  }

  ubahKuantitasItem(index, qtyBaru) {
    this.#ensureBelumLunas();
    const item = this.#daftarItem[index];
    if (!item) return;
    const qty = Math.trunc(Number(qtyBaru) || 0);
    if (qty <= 0) {
      this.#daftarItem.splice(index, 1);
      return;
    }
    const lain = this.#daftarItem
      .filter((it, idx) => idx !== index && it.getBarang().getKode() === item.getBarang().getKode())
      .reduce((sum, it) => sum + it.getKuantitas(), 0);
    if (lain + qty > item.getBarang().getStok()) {
      throw new StokTidakCukupError(
        item.getBarang().getKode(),
        lain + qty,
        item.getBarang().getStok(),
        `Stok ${item.getBarang().getKode()} tersisa ${item.getBarang().getStok()} ${item.getBarang().getSatuan()}.`
      );
    }
    item.setKuantitas(qty);
  }

  hapusItem(index) {
    this.#ensureBelumLunas();
    if (index >= 0 && index < this.#daftarItem.length) {
      this.#daftarItem.splice(index, 1);
    }
  }

  // Menghitung subtotal memakai pure function FP (tidak memodifikasi state)
  hitungTotalTagihan() {
    return hitungTotalBelanjaFP(this.#daftarItem);
  }

  hitungPotonganPromo() {
    return this.#strategiPromo.hitungPotonganPromo(this.#daftarItem, this.hitungTotalTagihan());
  }

  hitungTotalSetelahPromo() {
    return Math.max(0, this.hitungTotalTagihan() - this.hitungPotonganPromo());
  }

  /**
   * Simulasi validasi redeem (tanpa memotong saldo sebelum pembayaran sah).
   * Memastikan error `PoinTidakCukupError` dilempar sebelum checkout selesai.
   */
  validasiRedeemPreview(jumlahPoin) {
    const raw = Number(jumlahPoin);
    if (!Number.isFinite(raw)) {
      throw new PoinTidakCukupError(0, 0, "Jumlah redeem poin tidak valid.");
    }
    const req = Math.trunc(raw);
    if (req === 0) return 0;
    if (!(this.#pelanggan instanceof PelangganMember)) {
      throw new PoinTidakCukupError(req, 0, "Redeem poin hanya berlaku untuk Pelanggan Member.");
    }
    if (req < PelangganMember.MIN_REDEEM_POIN) {
      throw new PoinTidakCukupError(
        req,
        this.#pelanggan.getPoin(),
        `Penukaran minimal ${formatAngkaRibuan(PelangganMember.MIN_REDEEM_POIN)} poin ` +
        `(diminta: ${formatAngkaRibuan(req)}, saldo: ${formatAngkaRibuan(this.#pelanggan.getPoin())}).`
      );
    }
    if (req > this.#pelanggan.getPoin()) {
      throw new PoinTidakCukupError(
        req,
        this.#pelanggan.getPoin(),
        `Saldo poin tidak mencukupi (diminta: ${formatAngkaRibuan(req)}, saldo: ${formatAngkaRibuan(this.#pelanggan.getPoin())}).`
      );
    }
    const maksTagihan = this.hitungTotalSetelahPromo();
    if (req > maksTagihan) {
      throw new PoinTidakCukupError(
        req,
        this.#pelanggan.getPoin(),
        `Redeem ${formatAngkaRibuan(req)} poin melebihi tagihan setelah promo (${formatRupiah(maksTagihan)}). Kurangi poin yang ditukar agar poin tidak hangus.`
      );
    }
    return req;
  }

  /**
   * Finalisasi transaksi secara atomik (validasi seluruh syarat DULU, baru mutasi stok & poin).
   * Melempar error jika transaksi sudah lunas, keranjang kosong, poin tidak valid, atau uang bayar kurang.
   */
  prosesPelunasan(uangDibayar, poinDiminta = 0, waktuOverride = null) {
    this.#ensureBelumLunas();
    if (this.#daftarItem.length === 0) {
      throw new KasirError("Keranjang masih kosong. Tambahkan minimal 1 produk.");
    }
    // 1. Validasi ulang stok per SKU memakai FP `agregasiQtyPerSkuFP`
    const qtyPerSku = agregasiQtyPerSkuFP(this.#daftarItem);
    for (const item of this.#daftarItem) {
      const b = item.getBarang();
      const totalDiminta = qtyPerSku[b.getKode().toUpperCase()] || 0;
      if (!b.isLayakJual()) {
        throw new BarangTidakLayakJualError(b.getKode(), b.getLabelStatusJual(), `${b.getNama()} tidak layak jual.`);
      }
      if (totalDiminta > b.getStok()) {
        throw new StokTidakCukupError(
          b.getKode(),
          totalDiminta,
          b.getStok(),
          `Stok ${b.getKode()} tidak mencukupi (diminta: ${totalDiminta}, tersedia: ${b.getStok()}).`
        );
      }
    }

    // 2. Validasi redeem poin SEBELUM memutasi saldo Member
    const reqPoin = Math.trunc(Number(poinDiminta) || 0);
    const potonganRedeemRencana = this.validasiRedeemPreview(reqPoin);
    const totalSetelahPromo = this.hitungTotalSetelahPromo();
    const totalAkhir = Math.max(0, totalSetelahPromo - potonganRedeemRencana);

    // 3. Validasi uang pembayaran (finite check)
    const rawBayar = Number(uangDibayar);
    if (!Number.isFinite(rawBayar) || rawBayar < 0) {
      throw new PembayaranKurangError(totalAkhir, 0, "Nominal uang tunai tidak valid.");
    }
    const bayar = Math.trunc(rawBayar);
    if (bayar < totalAkhir) {
      throw new PembayaranKurangError(
        totalAkhir,
        bayar,
        `Uang tunai kurang ${formatRupiah(totalAkhir - bayar)} ` +
        `(tagihan: ${formatRupiah(totalAkhir)}, dibayar: ${formatRupiah(bayar)}).`
      );
    }

    // 4. Semua validasi lulus -> lakukan mutasi state (OOP encapsulation)
    for (const item of this.#daftarItem) {
      item.getBarang().kurangiStok(item.getKuantitas());
    }
    if (reqPoin > 0 && this.#pelanggan instanceof PelangganMember) {
      this.#pelanggan.redeemPoin(reqPoin);
      this.#poinDiredeem = reqPoin;
      this.#potonganRedeem = potonganRedeemRencana;
    }
    this.#uangBayar = bayar;
    this.#poinDidapat = this.#pelanggan.prosesPoinBelanja(totalAkhir);
    this.#sudahLunas = true;

    const waktuDisplay =
      waktuOverride && typeof waktuOverride.display === "string"
        ? waktuOverride.display
        : APP_META.waktuTransaksiTetap;
    const waktuIso =
      waktuOverride && typeof waktuOverride.iso === "string"
        ? waktuOverride.iso
        : parseTanggalTrxFP({ waktu: waktuDisplay });

    return {
      noTransaksi: this.#noTransaksi,
      waktu: waktuDisplay,
      waktuIso,
      pelangganNama: this.#pelanggan.getNamaPelanggan(),
      pelangganTipe: this.#pelanggan.getJenisPelanggan(),
      pelangganNoMember: this.#pelanggan instanceof PelangganMember ? this.#pelanggan.getNoMember() : "-",
      pelangganSaldoAkhir: this.#pelanggan instanceof PelangganMember ? this.#pelanggan.getPoin() : 0,
      promoKode: this.#strategiPromo.getKodePromo(),
      promoNama: this.#strategiPromo.getNamaPromo(),
      totalTagihan: this.hitungTotalTagihan(),
      potonganPromo: this.hitungPotonganPromo(),
      totalSetelahPromo,
      poinDiredeem: this.#poinDiredeem,
      potonganRedeem: this.#potonganRedeem,
      totalAkhir,
      uangBayar: this.#uangBayar,
      kembalian: this.#uangBayar - totalAkhir,
      poinDidapat: this.#poinDidapat,
      items: this.#daftarItem.map((it) => ({
        kode: it.getBarang().getKode(),
        nama: it.getBarang().getNama(),
        satuan: it.getBarang().getSatuan(),
        qty: it.getKuantitas(),
        hargaJual: it.getBarang().hitungHargaJual(),
        subtotal: it.hitungSubtotal(),
        infoKhusus: it.getBarang().getInfoKhusus(),
      })),
      strukTeks: this.buildStrukTeks(totalAkhir, this.#uangBayar - totalAkhir, waktuDisplay),
    };
  }

  /** Membangun nota teks siap tampil di `<pre>` dan siap diunduh sebagai berkas `.txt`. */
  buildStrukTeks(totalAkhirParam, kembalianParam, waktuTeksOverride = null) {
    const totalTagihan = this.hitungTotalTagihan();
    const potonganPromo = this.hitungPotonganPromo();
    const totalDiskonGabungan = potonganPromo + this.#potonganRedeem;
    const totalAkhir =
      typeof totalAkhirParam === "number"
        ? totalAkhirParam
        : Math.max(0, totalTagihan - totalDiskonGabungan);
    const kembalian =
      typeof kembalianParam === "number" ? kembalianParam : this.#uangBayar - totalAkhir;

    const garisEq = "=".repeat(82);
    const garisMin = "-".repeat(82);
    const lines = [
      garisEq,
      "                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN",
      `       ${APP_META.alamatToko}`,
      garisEq,
      `No. Transaksi         : ${this.#noTransaksi}`,
      `Waktu Transaksi       : ${waktuTeksOverride || APP_META.waktuTransaksiTetap}`,
      `Kasir / Engine        : ${APP_META.versiLabel}`,
      `Pengembang Referensi  : ${APP_META.pengembang}`,
      `Pelanggan             : ${this.#pelanggan.getRingkasanStatus()}`,
      garisMin,
      "Nama Barang                                 | Qty | Harga        | Subtotal",
      garisMin,
    ];

    for (const item of this.#daftarItem) {
      const b = item.getBarang();
      lines.push(item.formatTeksCetak());
      lines.push(`   ${b.getInfoKhusus()} | Satuan: ${b.getSatuan()}`);
    }

    lines.push(garisMin);
    lines.push(`Total Sebelum Promo   : ${formatRupiah(totalTagihan).padStart(16, " ")}`);
    lines.push(`Strategi Promo        : ${this.#strategiPromo.getNamaPromo()}`);
    lines.push(`Potongan Promo        : ${("-" + formatRupiah(potonganPromo)).padStart(16, " ")}`);
    if (this.#potonganRedeem > 0) {
      const labelRedeem = `Redeem Poin (${formatAngkaRibuan(this.#poinDiredeem)})`.padEnd(22, " ");
      lines.push(`${labelRedeem}: ${("-" + formatRupiah(this.#potonganRedeem)).padStart(16, " ")}`);
    }
    lines.push(`Total Diskon Trx      : ${("-" + formatRupiah(totalDiskonGabungan)).padStart(16, " ")}`);
    lines.push(`TOTAL TAGIHAN AKHIR   : ${formatRupiah(totalAkhir).padStart(16, " ")}`);
    lines.push(`Uang Tunai Dibayar    : ${formatRupiah(this.#uangBayar).padStart(16, " ")}`);
    lines.push(`Kembalian             : ${formatRupiah(kembalian).padStart(16, " ")}`);
    if (this.#pelanggan instanceof PelangganMember) {
      lines.push(
        `Poin Didapat / Saldo  : +${formatAngkaRibuan(this.#poinDidapat)} poin / ${formatAngkaRibuan(this.#pelanggan.getPoin())} poin`
      );
    }
    lines.push(garisEq);
    lines.push("         Terima kasih telah berbelanja di Warung Makmur Jaya!");
    lines.push("    (Referensi PBO 2026 Versi 4a3 — Tailwind CSS Statis • OOP + FP)");
    lines.push(garisEq);
    return lines.join("\n");
  }
}

// endregion

// region 8: [MODEL - OOP: STORAGE REPOSITORY BERBASIS localStorage]
/**
 * Menggantikan CSV Repository pada Versi 3e/3f dengan `localStorage` browser.
 * Dilengkapi `try-catch-finally`, validasi integritas JSON, auto-seed 20 barang,
 * dan fallback in-memory (berguna saat browser private mode / pengujian Node.js).
 */

const getSafeLocalStorage = () => {
  try {
    return typeof window !== "undefined" ? window.localStorage : null;
  } catch (_err) {
    return null;
  }
};

const isValidBarangRow = (r) =>
  r &&
  typeof r === "object" &&
  typeof r.kode === "string" &&
  typeof r.nama === "string" &&
  typeof r.kategori === "string" &&
  Number.isFinite(Number(r.harga)) &&
  Number.isFinite(Number(r.stok));

const isValidPelangganRow = (r) =>
  r && typeof r === "object" && typeof r.id === "string" && typeof r.nama === "string";

const isValidRiwayatRow = (r) =>
  r &&
  typeof r === "object" &&
  typeof r.noTransaksi === "string" &&
  typeof r.strukTeks === "string" &&
  Number.isFinite(Number(r.totalAkhir));

class StorageRepository {
  #storage;
  #memoryFallback;

  constructor(storageObj) {
    this.#storage = storageObj === undefined ? getSafeLocalStorage() : storageObj;
    this.#memoryFallback = new Map();
  }

  #readRaw(key) {
    try {
      if (this.#storage) return this.#storage.getItem(key);
    } catch (_err) {
      // Abaikan jika browser membatasi akses localStorage
    }
    return this.#memoryFallback.has(key) ? this.#memoryFallback.get(key) : null;
  }

  #writeRaw(key, value) {
    try {
      if (this.#storage) {
        this.#storage.setItem(key, value);
        return true;
      }
    } catch (_err) {
      // Fallback ke memory map
    }
    this.#memoryFallback.set(key, value);
    return false;
  }

  #removeRaw(key) {
    try {
      if (this.#storage) this.#storage.removeItem(key);
    } catch (_err) {
      // Abaikan
    }
    this.#memoryFallback.delete(key);
  }

  muatState() {
    let recovered = false;
    let katalog = [];
    let pelanggan = [];
    let riwayat = [];
    let counter = 1;

    try {
      const rawKatalog = this.#readRaw(STORAGE_KEYS.katalog);
      const parsedKatalog = rawKatalog ? JSON.parse(rawKatalog) : null;
      if (Array.isArray(parsedKatalog) && parsedKatalog.length > 0 && parsedKatalog.every(isValidBarangRow)) {
        katalog = parsedKatalog.map(buatObjekBarang);
      } else {
        katalog = KATALOG_MASTER_20_DATA.map(buatObjekBarang);
        recovered = rawKatalog !== null;
      }

      const rawPelanggan = this.#readRaw(STORAGE_KEYS.pelanggan);
      const parsedPelanggan = rawPelanggan ? JSON.parse(rawPelanggan) : null;
      if (Array.isArray(parsedPelanggan) && parsedPelanggan.length > 0 && parsedPelanggan.every(isValidPelangganRow)) {
        pelanggan = parsedPelanggan.map(buatObjekPelanggan);
        // Migrasi halus: tambahkan sample pelanggan baru (PLG-04 Bu Dewi, PLG-05 Umum) & tempatkan PLG-05 di urutan teratas tanpa menimpa saldo lama
        const existingIds = new Set(pelanggan.map((p) => p.getIdPelanggan()));
        for (const seedRow of PELANGGAN_SEED_DATA) {
          if (!existingIds.has(seedRow.id)) {
            pelanggan.push(buatObjekPelanggan(seedRow));
          }
        }
        const idxUmum = pelanggan.findIndex((p) => p.getIdPelanggan() === "PLG-05");
        if (idxUmum > 0) {
          const [umumObj] = pelanggan.splice(idxUmum, 1);
          pelanggan.unshift(umumObj);
        }
      } else {
        pelanggan = PELANGGAN_SEED_DATA.map(buatObjekPelanggan);
        recovered = recovered || rawPelanggan !== null;
      }

      const rawRiwayat = this.#readRaw(STORAGE_KEYS.riwayat);
      const parsedRiwayat = rawRiwayat ? JSON.parse(rawRiwayat) : null;
      if (Array.isArray(parsedRiwayat) && parsedRiwayat.every(isValidRiwayatRow)) {
        riwayat = parsedRiwayat;
      } else {
        riwayat = [];
        recovered = recovered || rawRiwayat !== null;
      }

      const maxSuffix = riwayat.reduce((mx, r) => Math.max(mx, extractNomorUrutNota(r.noTransaksi)), 0);
      const rawCounter = Number(this.#readRaw(STORAGE_KEYS.counter));
      counter = Number.isInteger(rawCounter) && rawCounter > maxSuffix ? rawCounter : maxSuffix + 1;
    } catch (_err) {
      // Recovery otomatis jika JSON localStorage korup
      katalog = KATALOG_MASTER_20_DATA.map(buatObjekBarang);
      pelanggan = PELANGGAN_SEED_DATA.map(buatObjekPelanggan);
      riwayat = [];
      counter = 1;
      recovered = true;
    } finally {
      this.simpanState({ katalog, pelanggan, riwayat, counter });
    }

    return { katalog, pelanggan, riwayat, counter, recovered };
  }

  simpanState({ katalog, pelanggan, riwayat, counter }) {
    this.#writeRaw(STORAGE_KEYS.katalog, JSON.stringify(katalog.map((b) => b.toJSONObject())));
    this.#writeRaw(STORAGE_KEYS.pelanggan, JSON.stringify(pelanggan.map((p) => p.toJSONObject())));
    this.#writeRaw(STORAGE_KEYS.riwayat, JSON.stringify(riwayat));
    this.#writeRaw(STORAGE_KEYS.counter, String(counter));
  }

  resetState() {
    this.#removeRaw(STORAGE_KEYS.katalog);
    this.#removeRaw(STORAGE_KEYS.pelanggan);
    this.#removeRaw(STORAGE_KEYS.riwayat);
    this.#removeRaw(STORAGE_KEYS.counter);
    return this.muatState();
  }
}

// endregion

// ============================================================================
// [MVC: CONTROLLER] — PENGHUBUNG VIEW (DOM) DENGAN MODEL (OOP + PURE FP)
// ============================================================================

// region 9: [CONTROLLER - DOM EVENTS, ANTI-XSS, TOAST, & UNDUH NOTA .TXT]

const escapeHtml = (teks) =>
  String(teks ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");

class KasirWebController {
  #repo;
  #promoList;
  #katalog;
  #pelangganList;
  #riwayat;
  #counter;
  #transaksiAktif;
  #lastReceiptObj;
  #dom;
  #popoverHideTimer;
  #activePopoverTrigger;
  #popoverOpenedAt;
  #learningMode;
  #paradigmaMatches;
  #paradigmaMatchIdx;

  constructor(repo) {
    this.#repo = repo;
    this.#promoList = buatDaftarPromo();
    const state = this.#repo.muatState();
    this.#katalog = state.katalog;
    this.#pelangganList = state.pelanggan;
    this.#riwayat = state.riwayat;
    this.#counter = state.counter;
    this.#lastReceiptObj = null; // Nota kosong di awal; tampil setelah bayar atau klik "Lihat" di Riwayat Transaksi
    this.#transaksiAktif = new Transaksi(formatNomorTransaksi(this.#counter), this.#pelangganList[0]);
    this.#dom = {};
    this.#popoverHideTimer = null;
    this.#activePopoverTrigger = null;
    this.#popoverOpenedAt = 0;
    this.#learningMode = this.#loadLearningModePreference();
    this.#paradigmaMatches = [];
    this.#paradigmaMatchIdx = -1;

    if (typeof document !== "undefined") {
      this.#cacheDom();
      this.#bindEvents();
      this.#renderKategoriOptions();
      this.#renderPromoOptions();
      this.#renderAll();
      if (state.recovered) {
        this.showToast("warn", "Recovery localStorage", "Data lokal korup terdeteksi dan dipulihkan ke seed 20 barang.");
      }
    }
  }

  #cacheDom() {
    const get = (id) => document.getElementById(id);
    this.#dom = {
      shiftDateLabel: get("shiftDateLabel"),
      devIdentityLabel: get("devIdentityLabel"),
      btnResetDemo: get("btnResetDemo"),
      resetConfirmBar: get("resetConfirmBar"),
      btnConfirmReset: get("btnConfirmReset"),
      btnCancelReset: get("btnCancelReset"),
      statTotalProduk: get("statTotalProduk"),
      statTotalStok: get("statTotalStok"),
      statLayakCount: get("statLayakCount"),
      statStatusRincian: get("statStatusRincian"),
      statPotensiHemat: get("statPotensiHemat"),
      statPotensiNote: get("statPotensiNote"),
      statOmsetShift: get("statOmsetShift"),
      statJumlahTrx: get("statJumlahTrx"),
      btnToggleLearning: get("btnToggleLearning"),
      navParadigmaLink: get("navParadigmaLink"),
      btnToggleParadigma: get("btnToggleParadigma"),
      paradigmaBody: get("paradigmaBody"),
      paradigmaSearchInput: get("paradigmaSearchInput"),
      paradigmaCountBadge: get("paradigmaCountBadge"),
      btnResetParadigmaSearch: get("btnResetParadigmaSearch"),
      paradigmaSearchNavBar: get("paradigmaSearchNavBar"),
      paradigmaMatchText: get("paradigmaMatchText"),
      btnPrevParadigmaMatch: get("btnPrevParadigmaMatch"),
      btnNextParadigmaMatch: get("btnNextParadigmaMatch"),
      paradigmaGrid: get("paradigmaGrid"),
      paradigmaEmpty: get("paradigmaEmpty"),
      infoPopover: get("infoPopover"),
      popoverBadge: get("popoverBadge"),
      popoverTitle: get("popoverTitle"),
      popoverBody: get("popoverBody"),
      popoverFooter: get("popoverFooter"),
      btnClosePopover: get("btnClosePopover"),
      resultCountBadge: get("resultCountBadge"),
      searchInput: get("searchInput"),
      kategoriSelect: get("kategoriSelect"),
      statusSelect: get("statusSelect"),
      btnResetFilter: get("btnResetFilter"),
      etalaseGrid: get("etalaseGrid"),
      etalaseEmpty: get("etalaseEmpty"),
      nextTrxNo: get("nextTrxNo"),
      btnClearCart: get("btnClearCart"),
      pelangganSelect: get("pelangganSelect"),
      pelangganInfoHint: get("pelangganInfoHint"),
      cartItemSummary: get("cartItemSummary"),
      cartList: get("cartList"),
      promoSelect: get("promoSelect"),
      promoDescHint: get("promoDescHint"),
      redeemInput: get("redeemInput"),
      btnMaxRedeem: get("btnMaxRedeem"),
      redeemHint: get("redeemHint"),
      sumSubtotal: get("sumSubtotal"),
      sumPromo: get("sumPromo"),
      sumRedeem: get("sumRedeem"),
      sumAkhir: get("sumAkhir"),
      sumEstimasiPoin: get("sumEstimasiPoin"),
      rowEstimasiKembalian: get("rowEstimasiKembalian"),
      lblKembalian: get("lblKembalian"),
      sumKembalian: get("sumKembalian"),
      bayarInput: get("bayarInput"),
      btnCheckout: get("btnCheckout"),
      receiptPreview: get("receiptPreview"),
      btnDownloadTxt: get("btnDownloadTxt"),
      btnPrintStruk: get("btnPrintStruk"),
      historyCountBadge: get("historyCountBadge"),
      histTimeFilter: get("histTimeFilter"),
      histDateRangeRow: get("histDateRangeRow"),
      histDateStart: get("histDateStart"),
      histDateEnd: get("histDateEnd"),
      btnResetHistFilter: get("btnResetHistFilter"),
      historyBody: get("historyBody"),
      toastContainer: get("toastContainer"),
      btnBackToTop: get("btnBackToTop"),
    };
  }

  #bindEvents() {
    this.#dom.shiftDateLabel.textContent = APP_META.tanggalReferensiShift;
    this.#dom.devIdentityLabel.textContent = APP_META.pengembang;

    // Filter & pencarian real-time (Pure FP non-mutasi)
    const triggerFilter = () => this.#renderEtalase();
    this.#dom.searchInput.addEventListener("input", triggerFilter);
    this.#dom.kategoriSelect.addEventListener("change", triggerFilter);
    this.#dom.statusSelect.addEventListener("change", triggerFilter);
    this.#dom.btnResetFilter.addEventListener("click", () => {
      this.#dom.searchInput.value = "";
      this.#dom.kategoriSelect.value = "SEMUA";
      this.#dom.statusSelect.value = "SEMUA";
      this.#renderEtalase();
    });

    // Delegasi klik kartu etalase
    this.#dom.etalaseGrid.addEventListener("click", (evt) => {
      const btn = evt.target.closest("[data-add-kode]");
      if (!btn) return;
      const kode = btn.getAttribute("data-add-kode");
      const card = btn.closest(".product-card");
      const qtyInput = card ? card.querySelector(".qty-mini") : null;
      const qtyRaw = qtyInput ? qtyInput.value.trim() : "1";
      const qty = qtyRaw === "" ? 1 : Math.trunc(Number(qtyRaw));
      this.#handleAddItem(kode, qty);
    });

    // Pelanggan & Promo
    this.#dom.pelangganSelect.addEventListener("change", () => {
      const idx = Number(this.#dom.pelangganSelect.value) || 0;
      this.#transaksiAktif.setPelanggan(this.#pelangganList[idx]);
      this.#dom.redeemInput.value = "";
      this.#renderKasirSummary();
    });

    this.#dom.promoSelect.addEventListener("change", () => {
      const idx = Number(this.#dom.promoSelect.value) || 0;
      this.#transaksiAktif.setStrategiPromo(this.#promoList[idx]);
      this.#renderKasirSummary();
    });

    // Helper pemformat pemisah 3 digit (titik ribuan) langsung saat pengguna mengetik
    const bindFormattedNumericInput = (inputEl, onAfterFormat) => {
      inputEl.addEventListener("input", () => {
        const raw = inputEl.value;
        const isNeg = raw.trim().startsWith("-");
        const digits = raw.replace(/\D/g, "");
        if (digits === "") {
          inputEl.value = isNeg ? "-" : "";
        } else {
          const caret = inputEl.selectionStart ?? raw.length;
          const digitsBeforeCaret = raw.slice(0, caret).replace(/\D/g, "").length;
          const formatted = (isNeg ? "-" : "") + formatAngkaRibuan(Number(digits));
          inputEl.value = formatted;
          if (typeof inputEl.setSelectionRange === "function") {
            let newPos = isNeg ? 1 : 0;
            let seenDigits = 0;
            while (newPos < formatted.length && seenDigits < digitsBeforeCaret) {
              if (/\d/.test(formatted[newPos])) seenDigits++;
              newPos++;
            }
            inputEl.setSelectionRange(newPos, newPos);
          }
        }
        if (typeof onAfterFormat === "function") onAfterFormat();
      });
    };

    // Redeem & Uang Bayar (auto format pemisah ribuan 101.000; pilih semua bila masih "0" agar tak jadi "10.000")
    this.#dom.redeemInput.addEventListener("focus", () => {
      if (this.#dom.redeemInput.value === "0") {
        this.#dom.redeemInput.select();
      }
    });
    bindFormattedNumericInput(this.#dom.redeemInput, () => this.#renderKasirSummary());
    bindFormattedNumericInput(this.#dom.bayarInput, () => this.#renderKasirSummary());

    this.#dom.btnMaxRedeem.addEventListener("click", () => {
      const pel = this.#transaksiAktif.getPelanggan();
      if (!(pel instanceof PelangganMember)) {
        this.showToast("warn", "Khusus Member", "Pilih pelanggan tipe Member (mis. Pak Andi atau Bu Dewi) untuk menukar poin.");
        return;
      }
      if (pel.getPoin() < PelangganMember.MIN_REDEEM_POIN) {
        this.showToast(
          "warn",
          "Poin Belum Memenuhi",
          `Minimal saldo ${formatAngkaRibuan(PelangganMember.MIN_REDEEM_POIN)} poin (saldo ${pel.getNamaPelanggan()}: ${formatAngkaRibuan(pel.getPoin())} poin).`
        );
        return;
      }
      const tagihan = this.#transaksiAktif.hitungTotalSetelahPromo();
      if (tagihan < PelangganMember.MIN_REDEEM_POIN) {
        this.showToast(
          "warn",
          "Tagihan Terlalu Kecil",
          `Tambahkan barang hingga tagihan minimal ${formatRupiah(PelangganMember.MIN_REDEEM_POIN)} (saat ini: ${formatRupiah(tagihan)}).`
        );
        return;
      }
      const maks = Math.min(pel.getPoin(), tagihan);
      this.#dom.redeemInput.value = formatAngkaRibuan(maks);
      this.#renderKasirSummary();
      this.showToast("success", "Redeem Poin Diterapkan", `Potongan ${formatAngkaRibuan(maks)} poin (-${formatRupiah(maks)}) aktif pada ringkasan.`);
    });

    // Delegasi tombol +/-/hapus di keranjang
    this.#dom.cartList.addEventListener("click", (evt) => {
      const btn = evt.target.closest("[data-cart-action]");
      if (!btn) return;
      const action = btn.getAttribute("data-cart-action");
      const idx = Number(btn.getAttribute("data-cart-idx"));
      const item = this.#transaksiAktif.getDaftarItem()[idx];
      if (!item) return;
      try {
        if (action === "inc") {
          this.#transaksiAktif.ubahKuantitasItem(idx, item.getKuantitas() + 1);
        } else if (action === "dec") {
          this.#transaksiAktif.ubahKuantitasItem(idx, item.getKuantitas() - 1);
        } else if (action === "del") {
          this.#transaksiAktif.hapusItem(idx);
        }
        this.#renderCart();
        this.#renderKasirSummary();
      } catch (err) {
        this.#handleDomainError(err);
      }
    });

    this.#dom.btnClearCart.addEventListener("click", () => {
      const pelAktif = this.#transaksiAktif.getPelanggan();
      const promoAktif = this.#transaksiAktif.getStrategiPromo();
      this.#transaksiAktif = new Transaksi(formatNomorTransaksi(this.#counter), pelAktif);
      this.#transaksiAktif.setStrategiPromo(promoAktif);
      this.#dom.redeemInput.value = "";
      this.#dom.bayarInput.value = "";
      this.#renderCart();
      this.#renderKasirSummary();
    });

    // Nominal cepat pembayaran (ikut terformat pemisah ribuan)
    document.querySelectorAll("[data-pay]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const mode = btn.getAttribute("data-pay");
        const nominal = mode === "EXACT" ? this.#hitungEstimasiTotalAkhir().totalAkhir : Number(mode);
        this.#dom.bayarInput.value = formatAngkaRibuan(nominal);
        this.#renderKasirSummary();
      });
    });

    // Checkout
    this.#dom.btnCheckout.addEventListener("click", () => this.#handleCheckout());

    // Unduh & cetak struk
    this.#dom.btnDownloadTxt.addEventListener("click", () => {
      if (this.#lastReceiptObj) this.#downloadReceiptTxt(this.#lastReceiptObj);
    });
    this.#dom.btnPrintStruk.addEventListener("click", () => {
      if (this.#lastReceiptObj && typeof window !== "undefined") window.print();
    });

    // Riwayat filter waktu (Hari Ini, Minggu Ini, Bulan Ini, Periode tanggal awal-akhir)
    if (this.#dom.histTimeFilter) {
      this.#dom.histTimeFilter.addEventListener("change", () => {
        const isPeriode = this.#dom.histTimeFilter.value === "PERIODE";
        if (this.#dom.histDateRangeRow) {
          this.#dom.histDateRangeRow.classList.toggle("hidden", !isPeriode);
        }
        this.#renderHistory();
      });
    }
    if (this.#dom.histDateStart) {
      this.#dom.histDateStart.addEventListener("change", () => this.#renderHistory());
    }
    if (this.#dom.histDateEnd) {
      this.#dom.histDateEnd.addEventListener("change", () => this.#renderHistory());
    }
    if (this.#dom.btnResetHistFilter) {
      this.#dom.btnResetHistFilter.addEventListener("click", () => {
        if (this.#dom.histTimeFilter) this.#dom.histTimeFilter.value = "SEMUA";
        if (this.#dom.histDateStart) this.#dom.histDateStart.value = "";
        if (this.#dom.histDateEnd) this.#dom.histDateEnd.value = "";
        if (this.#dom.histDateRangeRow) this.#dom.histDateRangeRow.classList.add("hidden");
        this.#renderHistory();
      });
    }

    // Scroll roda mouse otomatis aktif saat pointer berada di area panel (tanpa perlu klik dulu)
    this.#bindHoverWheelScroll(".product-grid, .cart-list, .receipt-paper, .table-wrap");

    // Riwayat lihat nota (unduh .txt dipusatkan di panel Pratinjau Nota Resmi)
    this.#dom.historyBody.addEventListener("click", (evt) => {
      const btn = evt.target.closest("[data-hist-no]");
      if (!btn) return;
      const no = btn.getAttribute("data-hist-no");
      const found = this.#riwayat.find((r) => r.noTransaksi === no);
      if (!found) return;
      this.#lastReceiptObj = found;
      this.#renderReceipt();
      this.#dom.receiptPreview.scrollIntoView({ behavior: "smooth", block: "center" });
    });

    // Reset data demo (konfirmasi bar inline, bebas alert()/confirm())
    this.#dom.btnResetDemo.addEventListener("click", () => {
      this.#dom.resetConfirmBar.classList.remove("hidden");
    });
    this.#dom.btnCancelReset.addEventListener("click", () => {
      this.#dom.resetConfirmBar.classList.add("hidden");
    });
    this.#dom.btnConfirmReset.addEventListener("click", () => {
      this.#dom.resetConfirmBar.classList.add("hidden");
      const fresh = this.#repo.resetState();
      this.#katalog = fresh.katalog;
      this.#pelangganList = fresh.pelanggan;
      this.#riwayat = fresh.riwayat;
      this.#counter = fresh.counter;
      this.#lastReceiptObj = null;
      this.#transaksiAktif = new Transaksi(formatNomorTransaksi(this.#counter), this.#pelangganList[0]);
      this.#dom.searchInput.value = "";
      this.#dom.kategoriSelect.value = "SEMUA";
      this.#dom.statusSelect.value = "SEMUA";
      this.#dom.redeemInput.value = "";
      this.#dom.bayarInput.value = "";
      this.#dom.promoSelect.value = "0";
      this.#renderAll();
      this.showToast("success", "Data Demo Direset", "20 barang master, poin member, dan riwayat dikembalikan ke awal.");
    });

    // Tombol melayang Back-to-Top (muncul saat scroll > 160px)
    const toggleBackToTop = () => {
      if (window.scrollY > 160) {
        this.#dom.btnBackToTop.classList.add("is-visible");
      } else {
        this.#dom.btnBackToTop.classList.remove("is-visible");
      }
    };
    window.addEventListener("scroll", toggleBackToTop, { passive: true });
    this.#dom.btnBackToTop.addEventListener("click", () => {
      window.scrollTo({ top: 0, behavior: "smooth" });
    });
    toggleBackToTop();

    // Mode Belajar: ON (default) / OFF
    this.#applyLearningMode(this.#learningMode);
    if (this.#dom.btnToggleLearning) {
      this.#dom.btnToggleLearning.addEventListener("click", () => {
        this.#learningMode = !this.#learningMode;
        this.#saveLearningModePreference(this.#learningMode);
        this.#applyLearningMode(this.#learningMode);
        this.#hidePopover();
        this.showToast(
          "success",
          this.#learningMode ? "Mode Belajar: ON" : "Mode Belajar: OFF",
          this.#learningMode
            ? "Chip nama fungsi & Peta Paradigma ditampilkan kembali sebagai alat bantu belajar."
            : "Tampilan dibersihkan menyerupai aplikasi kasir sungguhan."
        );
      });
    }

    // Link header Peta OOP vs FP otomatis membuka panel jika sedang minimized
    if (this.#dom.navParadigmaLink) {
      this.#dom.navParadigmaLink.addEventListener("click", () => {
        if (!this.#learningMode) {
          this.#learningMode = true;
          this.#saveLearningModePreference(true);
          this.#applyLearningMode(true);
        }
        this.#setParadigmaExpanded(true);
      });
    }

    // Minimize / Expand panel Peta Paradigma Kode (default minimized)
    if (this.#dom.btnToggleParadigma) {
      this.#dom.btnToggleParadigma.addEventListener("click", () => {
        const isExpanded = this.#dom.btnToggleParadigma.getAttribute("aria-expanded") === "true";
        this.#setParadigmaExpanded(!isExpanded);
      });
    }

    // Pencarian + Highlight + Navigasi di dalam panel Peta Paradigma Kode
    if (this.#dom.paradigmaSearchInput) {
      this.#dom.paradigmaSearchInput.addEventListener("input", () => this.#filterParadigmaList());
      this.#dom.paradigmaSearchInput.addEventListener("keydown", (evt) => {
        if (evt.key === "Enter" && this.#paradigmaMatches.length > 0) {
          evt.preventDefault();
          this.#focusParadigmaMatch(evt.shiftKey ? this.#paradigmaMatchIdx - 1 : this.#paradigmaMatchIdx + 1, true);
        }
      });
    }
    if (this.#dom.btnPrevParadigmaMatch) {
      this.#dom.btnPrevParadigmaMatch.addEventListener("click", () =>
        this.#focusParadigmaMatch(this.#paradigmaMatchIdx - 1, true)
      );
    }
    if (this.#dom.btnNextParadigmaMatch) {
      this.#dom.btnNextParadigmaMatch.addEventListener("click", () =>
        this.#focusParadigmaMatch(this.#paradigmaMatchIdx + 1, true)
      );
    }
    if (this.#dom.btnResetParadigmaSearch) {
      this.#dom.btnResetParadigmaSearch.addEventListener("click", () => {
        this.#dom.paradigmaSearchInput.value = "";
        this.#filterParadigmaList();
        this.#dom.paradigmaSearchInput.focus();
      });
    }
    this.#filterParadigmaList();

    // Popover hint kustom (hover mouse, fokus keyboard, dan tap/klik HP)
    this.#bindHintPopovers();
  }

  #loadLearningModePreference() {
    const ls = getSafeLocalStorage();
    try {
      if (!ls) return true;
      const saved = ls.getItem(STORAGE_KEYS.learningMode);
      return saved === "off" ? false : true;
    } catch (_err) {
      return true;
    }
  }

  #saveLearningModePreference(isOn) {
    const ls = getSafeLocalStorage();
    try {
      if (ls) ls.setItem(STORAGE_KEYS.learningMode, isOn ? "on" : "off");
    } catch (_err) {
      // Abaikan jika browser membatasi localStorage
    }
  }

  #applyLearningMode(isOn) {
    if (typeof document === "undefined") return;
    document.body.classList.toggle("learning-mode-off", !isOn);
    if (this.#dom.btnToggleLearning) {
      this.#dom.btnToggleLearning.setAttribute("aria-pressed", String(isOn));
      this.#dom.btnToggleLearning.textContent = isOn ? "Mode Belajar: ON" : "Mode Belajar: OFF";
    }
  }

  #setParadigmaExpanded(expanded) {
    if (!this.#dom.paradigmaBody || !this.#dom.btnToggleParadigma) return;
    this.#dom.paradigmaBody.classList.toggle("hidden", !expanded);
    this.#dom.btnToggleParadigma.setAttribute("aria-expanded", String(expanded));
    this.#dom.btnToggleParadigma.innerHTML = expanded
      ? "Tutup Peta Paradigma &#9650;"
      : "Buka Peta Paradigma &#9660;";
  }

  #clearParadigmaHighlights() {
    if (!this.#dom.paradigmaGrid) return;
    this.#dom.paradigmaGrid.querySelectorAll("mark.search-hit").forEach((mark) => {
      const parent = mark.parentNode;
      if (!parent) return;
      parent.replaceChild(document.createTextNode(mark.textContent || ""), mark);
      parent.normalize();
    });
    this.#paradigmaMatches = [];
    this.#paradigmaMatchIdx = -1;
  }

  #highlightTextInNode(rootEl, kwLower) {
    if (typeof document === "undefined" || !rootEl || !kwLower) return;
    const walker = document.createTreeWalker(rootEl, NodeFilter.SHOW_TEXT, null);
    const textNodes = [];
    let node;
    while ((node = walker.nextNode())) {
      if (node.nodeValue && node.nodeValue.toLowerCase().includes(kwLower)) {
        textNodes.push(node);
      }
    }
    textNodes.forEach((tn) => {
      const text = tn.nodeValue;
      const lower = text.toLowerCase();
      let pos = 0;
      let idx = lower.indexOf(kwLower, pos);
      if (idx === -1) return;
      const frag = document.createDocumentFragment();
      while (idx !== -1) {
        if (idx > pos) frag.appendChild(document.createTextNode(text.slice(pos, idx)));
        const mark = document.createElement("mark");
        mark.className = "search-hit";
        mark.textContent = text.slice(idx, idx + kwLower.length);
        frag.appendChild(mark);
        this.#paradigmaMatches.push(mark);
        pos = idx + kwLower.length;
        idx = lower.indexOf(kwLower, pos);
      }
      if (pos < text.length) frag.appendChild(document.createTextNode(text.slice(pos)));
      tn.parentNode.replaceChild(frag, tn);
    });
  }

  #focusParadigmaMatch(index, shouldScroll) {
    const list = this.#paradigmaMatches;
    if (list.length === 0) {
      this.#paradigmaMatchIdx = -1;
      if (this.#dom.paradigmaMatchText) {
        this.#dom.paradigmaMatchText.innerHTML = "<strong>0 kecocokan</strong>";
      }
      if (this.#dom.btnPrevParadigmaMatch) this.#dom.btnPrevParadigmaMatch.disabled = true;
      if (this.#dom.btnNextParadigmaMatch) this.#dom.btnNextParadigmaMatch.disabled = true;
      return;
    }
    if (this.#paradigmaMatchIdx >= 0 && list[this.#paradigmaMatchIdx]) {
      list[this.#paradigmaMatchIdx].classList.remove("is-current");
    }
    this.#paradigmaMatchIdx = (index + list.length) % list.length;
    const active = list[this.#paradigmaMatchIdx];
    active.classList.add("is-current");
    if (this.#dom.paradigmaMatchText) {
      this.#dom.paradigmaMatchText.innerHTML =
        `<strong>${this.#paradigmaMatchIdx + 1} / ${list.length} kecocokan</strong>`;
    }
    if (this.#dom.btnPrevParadigmaMatch) this.#dom.btnPrevParadigmaMatch.disabled = list.length <= 1;
    if (this.#dom.btnNextParadigmaMatch) this.#dom.btnNextParadigmaMatch.disabled = list.length <= 1;
    if (shouldScroll) {
      active.scrollIntoView({ behavior: "smooth", block: "center" });
    }
  }

  #filterParadigmaList() {
    if (!this.#dom.paradigmaGrid) return;
    this.#clearParadigmaHighlights();
    const kw = this.#dom.paradigmaSearchInput
      ? this.#dom.paradigmaSearchInput.value.trim().toLowerCase()
      : "";
    const cards = Array.from(this.#dom.paradigmaGrid.querySelectorAll("[data-paradigma-card]"));
    let totalItems = 0;
    let visibleItems = 0;

    cards.forEach((card) => {
      const items = Array.from(card.querySelectorAll("li"));
      let cardVisible = 0;
      items.forEach((li) => {
        totalItems += 1;
        const hay = `${li.textContent} ${li.getAttribute("data-search") || ""}`.toLowerCase();
        const match = kw === "" || hay.includes(kw);
        li.classList.toggle("hidden", !match);
        if (match) {
          visibleItems += 1;
          cardVisible += 1;
          if (kw !== "") this.#highlightTextInNode(li, kw);
        }
      });
      card.classList.toggle("hidden", cardVisible === 0);
    });

    if (this.#dom.paradigmaCountBadge) {
      this.#dom.paradigmaCountBadge.textContent = `${visibleItems} / ${totalItems} poin`;
    }
    if (this.#dom.paradigmaEmpty) {
      this.#dom.paradigmaEmpty.classList.toggle("hidden", visibleItems > 0);
    }
    if (this.#dom.paradigmaSearchNavBar) {
      this.#dom.paradigmaSearchNavBar.classList.toggle("hidden", kw === "");
      if (kw !== "") this.#focusParadigmaMatch(0, false);
    }
  }

  #buildStatHint(statKey) {
    const ringkasan = hitungRingkasanKatalogFP(this.#katalog);
    if (statKey === "katalog") {
      return {
        paradigma: "Info",
        title: "Katalog Produk & Stok",
        desc: `Menampilkan jumlah jenis barang (${ringkasan.totalProduk} SKU lintas 7 kategori) serta jumlah seluruh unit stok tersisa (${formatAngkaRibuan(ringkasan.totalStok)} unit). Stok berkurang otomatis setiap transaksi lunas.`,
        breakdown: [],
        anchor: this.#learningMode ? "fp-ringkasan-katalog" : "",
      };
    }
    if (statKey === "status") {
      return {
        paradigma: "Info",
        title: "Status Kelayakan Jual",
        desc: `Ringkasan kondisi produk pada tanggal shift ${APP_META.tanggalReferensiShift}: ${ringkasan.jumlahLayak} harga normal, ${ringkasan.jumlahDiskon} diskon (sisa kedaluwarsa <= 14 hari / kemasan rusak ringan), dan ${ringkasan.jumlahTidakLayak} ditolak otomatis (kedaluwarsa / rusak berat).`,
        breakdown: [],
        anchor: this.#learningMode ? "oop-barang" : "",
      };
    }
    if (statKey === "hemat") {
      const diskonItems = this.#katalog.filter((b) => b.isLayakJual() && b.hitungNominalDiskon() > 0);
      const totalHemat = hitungTotalPotensiHematFP(this.#katalog);
      return {
        paradigma: "Info",
        title: "Potensi Hemat Promo",
        desc: `Total potongan harga jika pelanggan membeli masing-masing 1 unit dari ke-${diskonItems.length} produk yang sedang diskon (produk tidak layak tidak dihitung):`,
        breakdown: [
          ...diskonItems.map(
            (b) => `${b.getKode()} ${b.getNama()} (${b.getLabelStatusJual()}): -${formatRupiah(b.hitungNominalDiskon())}`
          ),
          `Total = ${formatRupiah(totalHemat)}`,
        ],
        anchor: this.#learningMode ? "fp-potensi-hemat" : "",
      };
    }
    const omset = hitungOmsetShiftFP(this.#riwayat);
    return {
      paradigma: "Info",
      title: "Omset Shift Tersimpan",
      desc: `Akumulasi total tagihan akhir dari ${this.#riwayat.length} transaksi lunas (${formatRupiah(omset)}) yang tersimpan lokal di browser. Klik Reset Data Demo untuk kembali ke Rp 0.`,
      breakdown: [],
      anchor: this.#learningMode ? "fp-omset-shift" : "",
    };
  }

  #bindHintPopovers() {
    const pop = this.#dom.infoPopover;
    if (!pop) return;

    const scheduleHide = () => {
      clearTimeout(this.#popoverHideTimer);
      this.#popoverHideTimer = setTimeout(() => this.#hidePopover(), 180);
    };
    const cancelHide = () => clearTimeout(this.#popoverHideTimer);

    const openForTrigger = (el) => {
      cancelHide();
      const statKey = el.getAttribute("data-stat-hint");
      const learnKey = el.getAttribute("data-learn");
      if (statKey) {
        const info = this.#buildStatHint(statKey);
        this.#showPopover(el, {
          badge: info.paradigma,
          title: info.title,
          desc: info.desc,
          breakdown: info.breakdown,
          showDisclaimer: false,
          anchor: info.anchor,
        });
      } else if (learnKey && LEARN_HINTS[learnKey]) {
        const h = LEARN_HINTS[learnKey];
        this.#showPopover(el, {
          badge: h.paradigma,
          title: h.title,
          desc: h.desc,
          breakdown: [],
          showDisclaimer: true,
          anchor: h.anchor,
        });
      }
    };

    const triggers = document.querySelectorAll("[data-stat-hint], [data-learn]");
    triggers.forEach((el) => {
      el.addEventListener("mouseenter", () => openForTrigger(el));
      el.addEventListener("mouseleave", scheduleHide);
      el.addEventListener("focus", () => openForTrigger(el));
      el.addEventListener("click", (evt) => {
        evt.preventDefault();
        evt.stopPropagation();
        const alreadyOpen = this.#activePopoverTrigger === el && !pop.classList.contains("hidden");
        const justOpened = Date.now() - this.#popoverOpenedAt < 450;
        if (alreadyOpen && !justOpened) {
          this.#hidePopover();
        } else {
          openForTrigger(el);
        }
      });
    });

    pop.addEventListener("mouseenter", cancelHide);
    pop.addEventListener("mouseleave", scheduleHide);
    if (this.#dom.btnClosePopover) {
      this.#dom.btnClosePopover.addEventListener("click", () => this.#hidePopover());
    }
    document.addEventListener("click", (evt) => {
      if (!pop.classList.contains("hidden") && !pop.contains(evt.target) && !evt.target.closest("[data-stat-hint], [data-learn]")) {
        this.#hidePopover();
      }
    });
    document.addEventListener("keydown", (evt) => {
      if (evt.key === "Escape") this.#hidePopover();
    });
    window.addEventListener("scroll", () => {
      if (!pop.classList.contains("hidden")) this.#hidePopover();
    }, { passive: true });
  }

  #showPopover(triggerEl, { badge, title, desc, breakdown, showDisclaimer, anchor }) {
    const pop = this.#dom.infoPopover;
    const isSame = this.#activePopoverTrigger === triggerEl && !pop.classList.contains("hidden");
    this.#activePopoverTrigger = triggerEl;
    if (!isSame) {
      this.#popoverOpenedAt = Date.now();
    }

    const badgeLower = String(badge || "info").toLowerCase();
    this.#dom.popoverBadge.className = "popover-badge" + (
      badgeLower === "oop" ? " is-oop" : badgeLower === "fp" ? " is-fp" : badgeLower === "mvc" ? " is-mvc" : ""
    );
    this.#dom.popoverBadge.textContent = badge;
    this.#dom.popoverTitle.textContent = title;

    let bodyHtml = `<p>${escapeHtml(desc)}</p>`;
    if (Array.isArray(breakdown) && breakdown.length > 0) {
      bodyHtml += `<ul class="popover-breakdown">${breakdown
        .map((line) => `<li>${escapeHtml(line)}</li>`)
        .join("")}</ul>`;
    }
    if (showDisclaimer) {
      bodyHtml += `<div class="popover-disclaimer">${escapeHtml(LEARNING_DISCLAIMER)}</div>`;
    }
    this.#dom.popoverBody.innerHTML = bodyHtml;

    if (anchor) {
      this.#dom.popoverFooter.innerHTML =
        `<a class="popover-doc-link" href="./penjelasan.html#${escapeHtml(anchor)}">Lihat cuplikan kode &amp; baris &rarr;</a>`;
    } else {
      this.#dom.popoverFooter.innerHTML = "";
    }

    pop.classList.remove("hidden");
    const rect = triggerEl.getBoundingClientRect();
    const popRect = pop.getBoundingClientRect();
    const margin = 12;
    let left = rect.left;
    if (left + popRect.width > window.innerWidth - margin) {
      left = window.innerWidth - popRect.width - margin;
    }
    if (left < margin) left = margin;
    let top = rect.bottom + 8;
    if (top + popRect.height > window.innerHeight - margin) {
      top = Math.max(margin, rect.top - popRect.height - 8);
    }
    pop.style.left = `${Math.round(left)}px`;
    pop.style.top = `${Math.round(top)}px`;
  }

  #hidePopover() {
    if (this.#dom.infoPopover) {
      this.#dom.infoPopover.classList.add("hidden");
    }
    this.#activePopoverTrigger = null;
  }

  #handleAddItem(kode, qty) {
    const barang = this.#katalog.find((b) => b.getKode() === kode);
    try {
      this.#transaksiAktif.tambahItem(barang, qty);
      this.#renderCart();
      this.#renderKasirSummary();
      this.showToast("success", "Ditambahkan ke Keranjang", `${qty} ${barang.getSatuan()} ${barang.getNama()}.`);
    } catch (err) {
      this.#handleDomainError(err);
    }
  }

  #handleCheckout() {
    const bayar = parseAngkaBulatFP(this.#dom.bayarInput.value);
    const redeem = parseAngkaBulatFP(this.#dom.redeemInput.value);
    try {
      const hasil = this.#transaksiAktif.prosesPelunasan(bayar, redeem, formatWaktuSekarangWIB());
      this.#riwayat = [...this.#riwayat, hasil]; // immutable append
      this.#counter += 1;
      this.#lastReceiptObj = hasil;
      this.#repo.simpanState({
        katalog: this.#katalog,
        pelanggan: this.#pelangganList,
        riwayat: this.#riwayat,
        counter: this.#counter,
      });

      const pelIndex = this.#pelangganList.indexOf(this.#transaksiAktif.getPelanggan());
      this.#transaksiAktif = new Transaksi(
        formatNomorTransaksi(this.#counter),
        this.#pelangganList[pelIndex >= 0 ? pelIndex : 0]
      );
      this.#dom.promoSelect.value = "0";
      this.#dom.redeemInput.value = "";
      this.#dom.bayarInput.value = "";
      this.#renderAll();
      this.showToast(
        "success",
        `Transaksi ${hasil.noTransaksi} Lunas!`,
        `Total ${formatRupiah(hasil.totalAkhir)} • Kembalian ${formatRupiah(hasil.kembalian)}.`
      );
    } catch (err) {
      this.#handleDomainError(err);
    }
  }

  #handleDomainError(err) {
    if (
      err instanceof BarangTidakLayakJualError ||
      err instanceof StokTidakCukupError ||
      err instanceof PoinTidakCukupError ||
      err instanceof PembayaranKurangError ||
      err instanceof KasirError
    ) {
      this.showToast("error", err.name, err.message);
      return;
    }
    this.showToast("error", "Galat Sistem", String(err && err.message ? err.message : err));
  }

  #hitungEstimasiTotalAkhir() {
    const subtotal = this.#transaksiAktif.hitungTotalTagihan();
    const promo = this.#transaksiAktif.hitungPotonganPromo();
    const setelahPromo = Math.max(0, subtotal - promo);
    const rawRedeem = parseAngkaBulatFP(this.#dom.redeemInput.value);
    const pel = this.#transaksiAktif.getPelanggan();
    let redeemValid = 0;
    if (
      rawRedeem >= PelangganMember.MIN_REDEEM_POIN &&
      pel instanceof PelangganMember &&
      rawRedeem <= pel.getPoin() &&
      rawRedeem <= setelahPromo
    ) {
      redeemValid = rawRedeem;
    }
    return {
      subtotal,
      promo,
      setelahPromo,
      redeemValid,
      totalAkhir: Math.max(0, setelahPromo - redeemValid),
    };
  }

  #renderKategoriOptions() {
    const kategoriUnik = daftarKategoriUnikFP(this.#katalog);
    const opts = [`<option value="SEMUA">Semua Kategori (${kategoriUnik.length})</option>`]
      .concat(kategoriUnik.map((k) => `<option value="${escapeHtml(k)}">${escapeHtml(k)}</option>`));
    this.#dom.kategoriSelect.innerHTML = opts.join("");
  }

  #renderPromoOptions() {
    const daftarLabel = buatDaftarLabelPromoFP(this.#promoList);
    this.#dom.promoSelect.innerHTML = daftarLabel
      .map((p) => `<option value="${p.index}">${escapeHtml(p.nama)}</option>`)
      .join("");
  }

  #renderPelangganOptions() {
    const selectedId = this.#transaksiAktif.getPelanggan().getIdPelanggan();
    this.#dom.pelangganSelect.innerHTML = this.#pelangganList
      .map((p, idx) => {
        const sel = p.getIdPelanggan() === selectedId ? " selected" : "";
        return `<option value="${idx}"${sel}>${escapeHtml(p.getRingkasanStatus())}</option>`;
      })
      .join("");
  }

  #renderStats() {
    const ringkasan = hitungRingkasanKatalogFP(this.#katalog);
    const potensiHemat = hitungTotalPotensiHematFP(this.#katalog);
    const omset = hitungOmsetShiftFP(this.#riwayat);

    this.#dom.statTotalProduk.textContent = `${ringkasan.totalProduk} produk`;
    this.#dom.statTotalStok.textContent = `${formatAngkaRibuan(ringkasan.totalStok)} unit stok total`;
    this.#dom.statLayakCount.textContent = `${ringkasan.jumlahLayak} layak`;
    this.#dom.statStatusRincian.textContent = `${ringkasan.jumlahDiskon} diskon • ${ringkasan.jumlahTidakLayak} tidak layak`;
    this.#dom.statPotensiHemat.textContent = formatRupiah(potensiHemat);
    if (this.#dom.statPotensiNote) {
      this.#dom.statPotensiNote.textContent = `Total hemat jika beli 1 unit dari tiap ${ringkasan.jumlahDiskon} produk diskon`;
    }
    this.#dom.statOmsetShift.textContent = formatRupiah(omset);
    this.#dom.statJumlahTrx.textContent = `${this.#riwayat.length} transaksi tersimpan`;
  }

  #renderEtalase() {
    const kw = this.#dom.searchInput.value;
    const kat = this.#dom.kategoriSelect.value;
    const st = this.#dom.statusSelect.value;
    const hasil = filterBarangTersediaFP(this.#katalog, kw, kat, st);

    this.#dom.resultCountBadge.textContent = `${hasil.length} / ${this.#katalog.length} tampil`;
    if (hasil.length === 0) {
      this.#dom.etalaseGrid.innerHTML = "";
      this.#dom.etalaseEmpty.classList.remove("hidden");
      return;
    }
    this.#dom.etalaseEmpty.classList.add("hidden");

    this.#dom.etalaseGrid.innerHTML = hasil
      .map((b) => {
        const status = b.getLabelStatusJual();
        const layak = b.isLayakJual();
        const statusCls = !layak
          ? "status-tidak-layak"
          : status.startsWith("DISKON")
            ? "status-diskon"
            : "status-layak";
        const subCls = b instanceof BarangKonsumsi ? "meta-subclass-konsumsi" : "meta-subclass-rt";
        const adaDiskon = layak && b.hitungNominalDiskon() > 0;
        const btnLabel = layak ? "+ Tambah" : "Uji Tolak";
        const btnCls = layak ? "btn btn-primary btn-sm btn-block" : "btn btn-unfit btn-sm btn-block";

        return `
          <article class="product-card${layak ? "" : " is-unfit"}">
            <div>
              <div class="product-top">
                <span class="product-code">${escapeHtml(b.getKode())}</span>
                <span class="status-pill ${statusCls}">${escapeHtml(status)}</span>
              </div>
              <div class="product-thumb">
                <img src="${escapeHtml(b.getGambarUrl())}" alt="${escapeHtml(b.getNama())}" loading="lazy" width="240" height="150">
              </div>
              <h3 class="product-name">${escapeHtml(b.getNama())}</h3>
              <div class="product-meta">
                <span class="meta-tag">${escapeHtml(b.getKategori())}</span>
                <span class="meta-tag ${subCls}">${escapeHtml(b.getJenisSubclass())}</span>
              </div>
            </div>
            <div>
              <div class="product-price-box">
                <span class="price-final">${formatRupiah(b.hitungHargaJual())}</span>
                ${adaDiskon ? `<span class="price-strike">${formatRupiah(b.getHarga())}</span>` : ""}
              </div>
              <div class="product-foot-info">
                <span>Stok: <strong>${b.getStok()}</strong> ${escapeHtml(b.getSatuan())}</span>
                <span>${escapeHtml(b.getInfoRingkasUI())}</span>
              </div>
            </div>
            <div class="product-actions">
              <input type="number" class="qty-mini" min="1" max="999" value="1" aria-label="Jumlah ${escapeHtml(b.getNama())}">
              <button type="button" class="${btnCls}" data-add-kode="${escapeHtml(b.getKode())}">${btnLabel}</button>
            </div>
          </article>
        `;
      })
      .join("");
  }

  #renderCart() {
    const items = this.#transaksiAktif.getDaftarItem();
    const totalUnit = items.reduce((sum, it) => sum + it.getKuantitas(), 0);
    this.#dom.cartItemSummary.textContent = `${items.length} baris (${totalUnit} unit)`;
    this.#dom.nextTrxNo.textContent = this.#transaksiAktif.getNoTransaksi();

    if (items.length === 0) {
      this.#dom.cartList.innerHTML =
        '<p class="cart-empty">Keranjang masih kosong. Pilih barang dari etalase di sebelah kiri.</p>';
      return;
    }

    this.#dom.cartList.innerHTML = items
      .map((item, idx) => {
        const b = item.getBarang();
        return `
          <div class="cart-row">
            <div class="cart-row-top">
              <span class="cart-row-title">
                <span class="cart-row-num" aria-label="Nomor urut ${idx + 1}">${idx + 1}</span>
                <span>${escapeHtml(b.getKode())} — ${escapeHtml(b.getNama())}</span>
              </span>
              <strong>${formatRupiah(item.hitungSubtotal())}</strong>
            </div>
            <div class="cart-row-bottom">
              <span>${formatRupiah(b.hitungHargaJual())} / ${escapeHtml(b.getSatuan())}</span>
              <div class="cart-qty-controls">
                <button type="button" class="qty-btn" data-cart-action="dec" data-cart-idx="${idx}" aria-label="Kurangi ${escapeHtml(b.getNama())}">-</button>
                <strong>${item.getKuantitas()}</strong>
                <button type="button" class="qty-btn" data-cart-action="inc" data-cart-idx="${idx}" aria-label="Tambah ${escapeHtml(b.getNama())}">+</button>
                <button type="button" class="qty-btn qty-btn-del" data-cart-action="del" data-cart-idx="${idx}" aria-label="Hapus ${escapeHtml(b.getNama())}">&times;</button>
              </div>
            </div>
          </div>
        `;
      })
      .join("");
  }

  #renderKasirSummary() {
    const pel = this.#transaksiAktif.getPelanggan();
    this.#dom.pelangganInfoHint.textContent = pel instanceof PelangganMember
      ? `No. Member: ${pel.getNoMember()} • Saldo aktif: ${formatAngkaRibuan(pel.getPoin())} poin.`
      : "Pelanggan Reguler tidak memperoleh maupun menukar poin.";

    this.#dom.promoDescHint.textContent = this.#transaksiAktif.getStrategiPromo().getDeskripsiPromo();

    const est = this.#hitungEstimasiTotalAkhir();
    const rawRedeem = parseAngkaBulatFP(this.#dom.redeemInput.value);
    if (rawRedeem !== 0 && est.redeemValid === 0) {
      if (!(pel instanceof PelangganMember)) {
        this.#dom.redeemHint.textContent = "Redeem hanya berlaku untuk pelanggan tipe Member.";
      } else if (rawRedeem < PelangganMember.MIN_REDEEM_POIN) {
        this.#dom.redeemHint.textContent = `Redeem belum aktif: minimal ${formatAngkaRibuan(PelangganMember.MIN_REDEEM_POIN)} poin (input: ${formatAngkaRibuan(rawRedeem)}).`;
      } else if (rawRedeem > pel.getPoin()) {
        this.#dom.redeemHint.textContent = `Redeem melebihi saldo ${pel.getNamaPelanggan()} (${formatAngkaRibuan(pel.getPoin())} poin).`;
      } else if (rawRedeem > est.setelahPromo) {
        this.#dom.redeemHint.textContent = `Redeem melebihi tagihan setelah promo (${formatRupiah(est.setelahPromo)}). Kurangi poin agar tidak hangus.`;
      } else {
        this.#dom.redeemHint.textContent = "Redeem belum valid (cek saldo & tagihan).";
      }
    } else if (est.redeemValid > 0) {
      this.#dom.redeemHint.textContent = `Redeem aktif: -${formatRupiah(est.redeemValid)} (sisa saldo estimasi: ${formatAngkaRibuan(pel.getPoin() - est.redeemValid)} poin).`;
    } else {
      this.#dom.redeemHint.textContent = "Min. 1.000 poin untuk Member; 1 poin = Rp 1 potongan.";
    }

    this.#dom.sumSubtotal.textContent = formatRupiah(est.subtotal);
    this.#dom.sumPromo.textContent = `-${formatRupiah(est.promo)}`;
    this.#dom.sumRedeem.textContent = `-${formatRupiah(est.redeemValid)}`;
    this.#dom.sumAkhir.textContent = formatRupiah(est.totalAkhir);
    this.#dom.sumEstimasiPoin.textContent = `${formatAngkaRibuan(pel.hitungPoinBaru(est.totalAkhir))} poin`;

    // Live preview estimasi kembalian (atau nominal kurang bayar) saat kasir mengetik uang tunai
    const hasCart = this.#transaksiAktif.getDaftarItem().length > 0;
    const rawBayarTeks = String(this.#dom.bayarInput.value || "").trim();
    const rowKemb = this.#dom.rowEstimasiKembalian;
    if (rowKemb && this.#dom.lblKembalian && this.#dom.sumKembalian) {
      rowKemb.classList.remove("is-ok", "is-short");
      if (!hasCart || rawBayarTeks === "") {
        this.#dom.lblKembalian.textContent = "Estimasi Kembalian";
        this.#dom.sumKembalian.textContent = "-";
      } else {
        const bayar = parseAngkaBulatFP(rawBayarTeks);
        const selisih = bayar - est.totalAkhir;
        if (selisih < 0) {
          rowKemb.classList.add("is-short");
          this.#dom.lblKembalian.textContent = "Uang Tunai Kurang";
          this.#dom.sumKembalian.textContent = formatRupiah(Math.abs(selisih));
        } else {
          rowKemb.classList.add("is-ok");
          this.#dom.lblKembalian.textContent = "Estimasi Kembalian";
          this.#dom.sumKembalian.textContent = formatRupiah(selisih);
        }
      }
    }
  }

  #renderReceipt() {
    if (!this.#lastReceiptObj) {
      this.#dom.receiptPreview.textContent =
        'Belum ada nota yang ditampilkan.\n' +
        'Klik "Bayar & Simpan Transaksi" setelah pembayaran,\n' +
        'atau klik tombol "Lihat" pada Riwayat Transaksi.';
      this.#dom.btnDownloadTxt.disabled = true;
      this.#dom.btnPrintStruk.disabled = true;
      return;
    }
    this.#dom.receiptPreview.textContent = this.#lastReceiptObj.strukTeks;
    this.#dom.btnDownloadTxt.disabled = false;
    this.#dom.btnPrintStruk.disabled = false;
  }

  #bindHoverWheelScroll(selector) {
    if (typeof document === "undefined") return;
    document.addEventListener(
      "wheel",
      (evt) => {
        if (evt.ctrlKey || Math.abs(evt.deltaX) > Math.abs(evt.deltaY) || evt.deltaY === 0) return;
        const container = evt.target && evt.target.closest ? evt.target.closest(selector) : null;
        if (!container || container.scrollHeight <= container.clientHeight + 1) return;
        const lineHeightPx = 16;
        const deltaPx =
          evt.deltaMode === 1
            ? evt.deltaY * lineHeightPx
            : evt.deltaMode === 2
              ? evt.deltaY * container.clientHeight
              : evt.deltaY;
        const canDown = container.scrollTop + container.clientHeight < container.scrollHeight - 1;
        const canUp = container.scrollTop > 0;
        if ((deltaPx > 0 && canDown) || (deltaPx < 0 && canUp)) {
          container.scrollTop += deltaPx;
          evt.preventDefault();
        }
      },
      { passive: false }
    );
  }

  #renderHistory() {
    const terurut = urutkanRiwayatTerbaruFP(this.#riwayat);
    const mode = this.#dom.histTimeFilter ? this.#dom.histTimeFilter.value : "SEMUA";
    const tglAwal = this.#dom.histDateStart ? this.#dom.histDateStart.value : "";
    const tglAkhir = this.#dom.histDateEnd ? this.#dom.histDateEnd.value : "";
    const rangeInvalid = mode === "PERIODE" && tglAwal && tglAkhir && tglAwal > tglAkhir;
    const tampil = filterRiwayatByWaktuFP(terurut, mode, tglAwal, tglAkhir);

    this.#dom.historyCountBadge.textContent =
      mode === "SEMUA"
        ? `${terurut.length} transaksi`
        : `${tampil.length} / ${terurut.length} transaksi`;

    if (rangeInvalid) {
      this.#dom.historyBody.innerHTML =
        '<tr><td colspan="7" class="table-empty">Tanggal awal tidak boleh melebihi tanggal akhir.</td></tr>';
      return;
    }
    if (tampil.length === 0) {
      const msg =
        mode === "SEMUA"
          ? "Belum ada transaksi tersimpan."
          : "Tidak ada transaksi pada filter waktu yang dipilih.";
      this.#dom.historyBody.innerHTML = `<tr><td colspan="7" class="table-empty">${msg}</td></tr>`;
      return;
    }
    this.#dom.historyBody.innerHTML = tampil
      .map(
        (trx, idx) => `
          <tr>
            <td class="center" style="font-variant-numeric: tabular-nums;">${idx + 1}</td>
            <td><code>${escapeHtml(trx.noTransaksi)}</code></td>
            <td class="waktu-cell">${escapeHtml(trx.waktu || APP_META.waktuTransaksiTetap)}</td>
            <td>${escapeHtml(trx.pelangganNama)}</td>
            <td>${escapeHtml(trx.promoNama)}</td>
            <td class="num"><strong>${formatRupiah(trx.totalAkhir)}</strong></td>
            <td class="center">
              <button type="button" class="btn btn-secondary btn-sm" data-hist-action="view" data-hist-no="${escapeHtml(trx.noTransaksi)}">Lihat</button>
            </td>
          </tr>
        `
      )
      .join("");
  }

  #renderAll() {
    this.#renderPelangganOptions();
    this.#renderStats();
    this.#renderEtalase();
    this.#renderCart();
    this.#renderKasirSummary();
    this.#renderReceipt();
    this.#renderHistory();
  }

  #downloadReceiptTxt(trxObj) {
    const safeNo = String(trxObj.noTransaksi || "nota").replace(/[^A-Za-z0-9_-]/g, "_");
    const blob = new Blob([trxObj.strukTeks + "\n"], { type: "text/plain;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = `struk_${safeNo}.txt`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
    this.showToast("success", "Nota Diunduh", `Berkas struk_${safeNo}.txt berhasil dibuat.`);
  }

  showToast(type, title, message) {
    if (!this.#dom.toastContainer) return;
    const toast = document.createElement("div");
    toast.className = `toast toast-${type}`;
    toast.innerHTML = `<strong>${escapeHtml(title)}</strong><span>${escapeHtml(message)}</span>`;
    this.#dom.toastContainer.appendChild(toast);
    setTimeout(() => toast.remove(), 4200);
  }
}

// Bootstrap otomatis saat dibuka di browser; export bersih saat diuji lewat Node.js
if (typeof document !== "undefined") {
  document.addEventListener("DOMContentLoaded", () => {
    window.kasirApp = new KasirWebController(new StorageRepository());
  });
}

if (typeof module !== "undefined" && module.exports) {
  module.exports = {
    APP_META,
    STORAGE_KEYS,
    KATALOG_MASTER_20_DATA,
    PELANGGAN_SEED_DATA,
    formatAngkaRibuan,
    formatRupiah,
    parseAngkaBulatFP,
    formatWaktuSekarangWIB,
    parseTanggalTrxFP,
    filterRiwayatByWaktuFP,
    daftarKategoriUnikFP,
    filterBerdasarkanKategoriFP,
    filterBarangTersediaFP,
    hitungTotalPotensiHematFP,
    hitungRingkasanKatalogFP,
    hitungTotalBelanjaFP,
    agregasiQtyPerSkuFP,
    buatDaftarLabelPromoFP,
    urutkanRiwayatTerbaruFP,
    hitungOmsetShiftFP,
    formatNomorTransaksi,
    KasirError,
    StokTidakCukupError,
    BarangTidakLayakJualError,
    PoinTidakCukupError,
    PembayaranKurangError,
    Diskonable,
    Cetakable,
    StrategiPromo,
    PromoNormal,
    PromoJumatBerkah,
    PromoHariRaya,
    PromoBundling,
    buatDaftarPromo,
    Barang,
    BarangKonsumsi,
    BarangRumahTangga,
    buatObjekBarang,
    Pelanggan,
    PelangganReguler,
    PelangganMember,
    buatObjekPelanggan,
    ItemBelanja,
    Transaksi,
    StorageRepository,
    escapeHtml,
  };
}

// endregion

// region 10: DEEP-DIVE APPENDIX (CATATAN TEKNIS, OOP vs FP, & PITFALLS)
/**
 * ============================================================================
 * DEEP-DIVE APPENDIX — PETA PARADIGMA & POTENSI KESALAHAN PEMULA
 * ============================================================================
 * 1. Kapan Memakai OOP vs Kapan Memakai Functional Programming (FP)?
 *    - Gunakan OOP ketika entitas memiliki *identitas & siklus hidup / state*
 *      yang berubah seiring waktu: `Barang` (stok berkurang), `PelangganMember`
 *      (saldo poin bertambah/berkurang), `Transaksi` (item ditambah lalu lunas),
 *      `StorageRepository` (membaca/menulis localStorage).
 *    - Gunakan FP ketika memproses koleksi data menjadi hasil baru *tanpa*
 *      mengubah sumber aslinya: pencarian teks, filter kategori, filter status,
 *      hitung potensi hemat, agregasi kuantitas per SKU, & urutkan riwayat.
 *
 * 2. Mengapa `Object.freeze` & `[...arr]` Penting?
 *    - Method JavaScript seperti `.sort()`, `.push()`, atau `.splice()`
 *      BERSIFAT MUTATIF (mengubah array asli!). Karena itu, pada
 *      `urutkanRiwayatTerbaruFP()` kita menyalin dulu dengan `[...riwayat]`
 *      sebelum `.sort()`.
 *
 * 3. Potensi Kesalahan Pemula (Common Pitfalls):
 *    - Pitfall 1: Menggunakan `type="module"` di `<script>` lalu membuka
 *      `index.html` lewat klik ganda (`file://`) -> browser memblokir CORS!
 *      Solusi: gunakan `<script src="./app.js"></script>` biasa seperti di 4a.
 *    - Pitfall 2: Memakai `innerHTML` langsung dari input user tanpa escaping
 *      -> rawan XSS. Solusi: selalu bungkus teks dinamis via `escapeHtml()`.
 *    - Pitfall 3: Memutasi stok/poin sebelum seluruh validasi checkout lulus
 *      -> jika pembayaran kurang, stok telanjur berkurang! Solusi: validasi
 *      semua syarat lebih dulu di `Transaksi.prosesPelunasan()`.
 *    - Pitfall 4: Lupa GitHub Pages bersifat *case-sensitive* (`Index.html` !=
 *      `index.html`) dan path harus relatif (`./styles.css`, bukan `/styles.css`).
 *
 * 4. Transisi Menuju Versi 4b1 (PHP), 4b2 (Python Flask), & 4b3 (Node.js):
 *    - Di Versi 4a, `StorageRepository` bekerja lokal di browser (`localStorage`).
 *    - Pada Versi 4b1–4b3, *Model OOP* & penyimpanan pindah ke server backend
 *      dengan SQLite; browser (`View`) hanya mengirim `fetch()` JSON ke API.
 * ============================================================================
 */
// endregion
