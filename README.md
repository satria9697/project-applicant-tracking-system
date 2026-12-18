# Smart Applicant Scoring & Matching System

## job-candidate-service (port 8081)

| Method | Endpoint | Kegunaan |
|---|---|---|
| GET | `/api/jobs` | Menampilkan semua lowongan kerja |
| GET | `/api/jobs/{id}` | Menampilkan detail satu lowongan |
| POST | `/api/jobs` | Menambah lowongan baru |
| PUT | `/api/jobs/{id}` | Mengubah data lowongan |
| DELETE | `/api/jobs/{id}` | Menghapus lowongan |
| GET | `/api/candidates` | Menampilkan semua kandidat |
| GET | `/api/candidates/{id}` | Menampilkan detail satu kandidat |
| POST | `/api/candidates` | Menambah kandidat baru |
| PUT | `/api/candidates/{id}` | Mengubah data kandidat |
| DELETE | `/api/candidates/{id}` | Menghapus kandidat |

## matching-service (port 8082)

| Method | Endpoint | Kegunaan |
|---|---|---|
| POST | `/api/matching/evaluate` | Menilai semua kandidat terhadap semua lowongan, lalu menyimpan hasilnya |
| POST | `/api/matching/evaluate/jobs/{jobId}` | Menilai semua kandidat untuk satu lowongan saja |
| GET | `/api/matching/results?jobId=&passedOnly=` | Menampilkan hasil penilaian (bisa difilter per lowongan atau hanya yang lolos) |
| GET | `/api/matching/analytics/summary` | Ringkasan per lowongan: jumlah kandidat lolos, rata-rata skor, dan skill yang paling sering kurang |
| GET | `/api/matching/analytics/best-fit` | Menampilkan lowongan paling cocok untuk setiap kandidat |
| GET | `/api/matching/analytics/rankings?topN=3` | Menampilkan N kandidat terbaik di setiap lowongan |
| GET | `/api/matching/analytics/rankings/jobs/{jobId}` | Menampilkan peringkat lengkap kandidat untuk satu lowongan |
| GET | `/api/matching/analytics/skill-gap/jobs/{jobId}?minMatchPct=50` | Menampilkan persentase skill wajib yang dimiliki kandidat dan selisih ekspektasi gaji terhadap budget |

> Jalankan `POST /api/matching/evaluate` terlebih dahulu sebelum memanggil endpoint `results` dan `analytics`.
