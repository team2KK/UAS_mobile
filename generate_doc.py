from docx import Document
from docx.shared import Inches, Pt, RGBColor, Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
import copy

INDIGO = RGBColor(0x4F, 0x46, 0xE5)
DARK = RGBColor(0x1E, 0x1B, 0x4B)
GRAY = RGBColor(0x6B, 0x72, 0x80)
LIGHT_BG = RGBColor(0xEE, 0xF2, 0xFF)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)
CODE_BG = RGBColor(0xF1, 0xF5, 0xF9)


def set_cell_background(cell, hex_color):
    tc = cell._tc
    tcPr = tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), hex_color)
    tcPr.append(shd)


def set_cell_border(cell):
    tc = cell._tc
    tcPr = tc.get_or_add_tcPr()
    tcBorders = OxmlElement("w:tcBorders")
    for side in ["top", "left", "bottom", "right"]:
        border = OxmlElement(f"w:{side}")
        border.set(qn("w:val"), "single")
        border.set(qn("w:sz"), "4")
        border.set(qn("w:space"), "0")
        border.set(qn("w:color"), "C7D2FE")
        tcBorders.append(border)
    tcPr.append(tcBorders)


def add_page_break(doc):
    doc.add_page_break()


def style_heading(paragraph, level=1):
    run = paragraph.runs[0] if paragraph.runs else paragraph.add_run()
    if level == 1:
        run.font.size = Pt(18)
        run.font.bold = True
        run.font.color.rgb = DARK
        paragraph.paragraph_format.space_before = Pt(18)
        paragraph.paragraph_format.space_after = Pt(6)
    elif level == 2:
        run.font.size = Pt(14)
        run.font.bold = True
        run.font.color.rgb = INDIGO
        paragraph.paragraph_format.space_before = Pt(14)
        paragraph.paragraph_format.space_after = Pt(4)
    elif level == 3:
        run.font.size = Pt(12)
        run.font.bold = True
        run.font.color.rgb = DARK
        paragraph.paragraph_format.space_before = Pt(10)
        paragraph.paragraph_format.space_after = Pt(2)


def add_heading(doc, text, level=1):
    p = doc.add_paragraph()
    run = p.add_run(text)
    if level == 1:
        run.font.size = Pt(18)
        run.font.bold = True
        run.font.color.rgb = DARK
        p.paragraph_format.space_before = Pt(20)
        p.paragraph_format.space_after = Pt(8)
    elif level == 2:
        run.font.size = Pt(14)
        run.font.bold = True
        run.font.color.rgb = INDIGO
        p.paragraph_format.space_before = Pt(14)
        p.paragraph_format.space_after = Pt(4)
    elif level == 3:
        run.font.size = Pt(12)
        run.font.bold = True
        run.font.color.rgb = DARK
        p.paragraph_format.space_before = Pt(10)
        p.paragraph_format.space_after = Pt(2)
    return p


def add_body(doc, text, indent=False):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.font.size = Pt(11)
    run.font.color.rgb = RGBColor(0x37, 0x41, 0x51)
    p.paragraph_format.space_after = Pt(4)
    if indent:
        p.paragraph_format.left_indent = Cm(0.5)
    return p


def add_bullet(doc, text, bold_prefix=None):
    p = doc.add_paragraph(style="List Bullet")
    if bold_prefix:
        r = p.add_run(bold_prefix)
        r.bold = True
        r.font.size = Pt(11)
        r.font.color.rgb = DARK
        r2 = p.add_run(text)
        r2.font.size = Pt(11)
        r2.font.color.rgb = RGBColor(0x37, 0x41, 0x51)
    else:
        r = p.add_run(text)
        r.font.size = Pt(11)
        r.font.color.rgb = RGBColor(0x37, 0x41, 0x51)
    p.paragraph_format.space_after = Pt(2)
    return p


def add_code_block(doc, code_text, lang=""):
    p = doc.add_paragraph()
    p.paragraph_format.left_indent = Cm(0.5)
    p.paragraph_format.right_indent = Cm(0.5)
    pPr = p._p.get_or_add_pPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), "F1F5F9")
    pPr.append(shd)
    run = p.add_run(code_text)
    run.font.name = "Courier New"
    run.font.size = Pt(9)
    run.font.color.rgb = RGBColor(0x1E, 0x40, 0xAF)
    p.paragraph_format.space_before = Pt(4)
    p.paragraph_format.space_after = Pt(4)
    return p


def add_info_box(doc, label, content):
    p = doc.add_paragraph()
    pPr = p._p.get_or_add_pPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), "EEF2FF")
    pPr.append(shd)
    r1 = p.add_run(f"{label}: ")
    r1.bold = True
    r1.font.size = Pt(11)
    r1.font.color.rgb = INDIGO
    r2 = p.add_run(content)
    r2.font.size = Pt(11)
    r2.font.color.rgb = DARK
    p.paragraph_format.left_indent = Cm(0.3)
    p.paragraph_format.space_after = Pt(3)


def add_table(doc, headers, rows, col_widths=None):
    table = doc.add_table(rows=1 + len(rows), cols=len(headers))
    table.style = "Table Grid"

    header_row = table.rows[0]
    for i, h in enumerate(headers):
        cell = header_row.cells[i]
        cell.text = h
        set_cell_background(cell, "4F46E5")
        for para in cell.paragraphs:
            for run in para.runs:
                run.font.bold = True
                run.font.color.rgb = WHITE
                run.font.size = Pt(10)
            para.alignment = WD_ALIGN_PARAGRAPH.CENTER

    for r_idx, row_data in enumerate(rows):
        row = table.rows[r_idx + 1]
        fill = "F5F3FF" if r_idx % 2 == 0 else "FFFFFF"
        for c_idx, val in enumerate(row_data):
            cell = row.cells[c_idx]
            cell.text = str(val)
            set_cell_background(cell, fill)
            set_cell_border(cell)
            for para in cell.paragraphs:
                for run in para.runs:
                    run.font.size = Pt(10)
                    run.font.color.rgb = RGBColor(0x37, 0x41, 0x51)

    if col_widths:
        for i, w in enumerate(col_widths):
            for row in table.rows:
                row.cells[i].width = Cm(w)

    doc.add_paragraph()
    return table


def add_divider(doc):
    p = doc.add_paragraph()
    pPr = p._p.get_or_add_pPr()
    pBdr = OxmlElement("w:pBdr")
    bottom = OxmlElement("w:bottom")
    bottom.set(qn("w:val"), "single")
    bottom.set(qn("w:sz"), "4")
    bottom.set(qn("w:space"), "1")
    bottom.set(qn("w:color"), "C7D2FE")
    pBdr.append(bottom)
    pPr.append(pBdr)
    p.paragraph_format.space_before = Pt(4)
    p.paragraph_format.space_after = Pt(8)


def build_document():
    doc = Document()

    section = doc.sections[0]
    section.page_width = Cm(21)
    section.page_height = Cm(29.7)
    section.left_margin = Cm(2.5)
    section.right_margin = Cm(2.5)
    section.top_margin = Cm(2.5)
    section.bottom_margin = Cm(2.5)

    style = doc.styles["Normal"]
    style.font.name = "Segoe UI"
    style.font.size = Pt(11)

    # ── COVER ──────────────────────────────────────────────────────────────────
    for _ in range(6):
        doc.add_paragraph()

    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("DOKUMENTASI PERANCANGAN APLIKASI ANDROID")
    r.font.size = Pt(20)
    r.font.bold = True
    r.font.color.rgb = DARK
    r.font.name = "Segoe UI"

    doc.add_paragraph()

    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("EduTask")
    r.font.size = Pt(36)
    r.font.bold = True
    r.font.color.rgb = INDIGO
    r.font.name = "Segoe UI"

    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("Aplikasi Manajemen Tugas Kuliah Mahasiswa")
    r.font.size = Pt(14)
    r.font.italic = True
    r.font.color.rgb = GRAY
    r.font.name = "Segoe UI"

    for _ in range(8):
        doc.add_paragraph()

    info_items = [
        ("Nama", "Muhammad Raka Zakaria"),
        ("NIM", "24552011090"),
        ("Mata Kuliah", "Pemrograman Mobile 1 (Kotlin & XML)"),
        ("Tugas", "Tugas II — Proyek Perancangan Aplikasi Android"),
        ("Tahun", "2026"),
    ]
    for label, value in info_items:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r1 = p.add_run(f"{label}: ")
        r1.font.bold = True
        r1.font.size = Pt(12)
        r1.font.color.rgb = DARK
        r2 = p.add_run(value)
        r2.font.size = Pt(12)
        r2.font.color.rgb = GRAY

    add_page_break(doc)

    # ── SECTION 1: DESKRIPSI APLIKASI ─────────────────────────────────────────
    add_heading(doc, "1. Deskripsi Aplikasi", level=1)
    add_divider(doc)

    add_heading(doc, "1.1 Nama Aplikasi", level=2)
    add_body(doc, "EduTask")

    add_heading(doc, "1.2 Latar Belakang Permasalahan", level=2)
    add_body(doc,
        "Mahasiswa sering mendapatkan berbagai tugas dari banyak mata kuliah dengan deadline "
        "yang berbeda-beda. Tidak jarang mahasiswa lupa mengerjakan tugas karena pencatatan "
        "yang kurang terorganisir.")
    add_body(doc,
        "Sebagian besar mahasiswa masih menggunakan catatan manual atau aplikasi umum yang "
        "tidak dirancang khusus untuk kebutuhan akademik. Akibatnya, pengelolaan tugas "
        "menjadi kurang efektif.")
    add_body(doc,
        "Untuk mengatasi permasalahan tersebut, diperlukan sebuah aplikasi Android yang "
        "mampu membantu mahasiswa dalam mencatat, mengelola, dan memantau tugas perkuliahan "
        "secara terstruktur.")

    add_heading(doc, "1.3 Tujuan Aplikasi", level=2)
    for item in [
        "Membantu mahasiswa mengelola tugas kuliah.",
        "Menyimpan informasi deadline tugas.",
        "Memudahkan pemantauan progres tugas.",
        "Mengurangi risiko keterlambatan pengumpulan tugas.",
        "Membantu meningkatkan produktivitas belajar.",
    ]:
        add_bullet(doc, item)

    add_heading(doc, "1.4 Target Pengguna", level=2)
    for item in ["Mahasiswa", "Pelajar", "Asisten Dosen", "Pengguna yang membutuhkan manajemen tugas akademik"]:
        add_bullet(doc, item)

    add_heading(doc, "1.5 Manfaat Aplikasi", level=2)
    for item in [
        "Mempermudah pencatatan tugas.",
        "Mengingatkan deadline tugas melalui notifikasi.",
        "Menampilkan daftar tugas berdasarkan prioritas.",
        "Membantu manajemen waktu belajar dengan Pomodoro Timer.",
        "Menyediakan statistik progress penyelesaian tugas.",
    ]:
        add_bullet(doc, item)

    add_heading(doc, "1.6 Ruang Lingkup Aplikasi", level=2)
    add_body(doc, "Aplikasi mencakup:")
    for item in [
        "Pengelolaan mata kuliah (CRUD).",
        "Pengelolaan tugas dengan prioritas dan status.",
        "Reminder dan notifikasi deadline.",
        "Kalender akademik.",
        "Statistik progress tugas.",
        "Pomodoro Timer terintegrasi.",
        "Manajemen profil pengguna.",
    ]:
        add_bullet(doc, item)

    add_page_break(doc)

    # ── SECTION 2: ANALISIS KEBUTUHAN FITUR ───────────────────────────────────
    add_heading(doc, "2. Analisis Kebutuhan Fitur", level=1)
    add_divider(doc)

    add_heading(doc, "2.1 Fitur Utama", level=2)
    features_main = [
        ("Manajemen Tugas (CRUD)", "Tambah, edit, hapus, dan lihat daftar tugas perkuliahan."),
        ("Manajemen Mata Kuliah (CRUD)", "Tambah, edit, hapus, dan lihat daftar mata kuliah dengan kode warna."),
        ("Prioritas Tugas", "Penentuan tingkat urgensi tugas: HIGH, MEDIUM, LOW."),
        ("Reminder Deadline", "Notifikasi pengingat yang dijadwalkan otomatis via WorkManager."),
        ("Kalender Akademik", "Tampilan kalender bulanan dengan penanda event dan deadline."),
        ("Statistik Progress", "Grafik dan ringkasan penyelesaian tugas per mata kuliah."),
        ("Pomodoro Timer", "Timer 25/5 menit terintegrasi dengan tugas aktif."),
    ]
    add_table(doc,
        ["Fitur", "Deskripsi"],
        features_main,
        col_widths=[5, 11])

    add_heading(doc, "2.2 Fitur Pendukung", level=2)
    features_support = [
        ("Filter & Pencarian Tugas", "Filter berdasarkan status, prioritas, dan mata kuliah; pencarian by keyword."),
        ("Quick Notes pada Tugas", "Catatan tambahan di dalam detail tugas."),
        ("Tab Status Tugas", "Tampilan terpisah untuk tugas Semua / Aktif / Selesai."),
        ("Onboarding Screen", "Panduan singkat 3 halaman untuk pengguna baru."),
        ("Kode Warna Mata Kuliah", "Identifikasi visual mata kuliah dengan color picker."),
        ("Dark/Light Theme", "Dukungan tema gelap dan terang sistem Android."),
        ("SharedPreferences", "Penyimpanan preferensi pengguna (profil, pengaturan notifikasi)."),
    ]
    add_table(doc,
        ["Fitur", "Deskripsi"],
        features_support,
        col_widths=[5, 11])

    add_heading(doc, "2.3 Hak Akses Pengguna", level=2)
    add_body(doc,
        "Aplikasi EduTask dirancang untuk pengguna tunggal (single user) tanpa sistem "
        "autentikasi login. Seluruh data tersimpan secara lokal di perangkat menggunakan "
        "Room Database. Semua fitur dapat diakses langsung tanpa pembatasan hak akses.")

    add_page_break(doc)

    # ── SECTION 3: USE CASE DIAGRAM ────────────────────────────────────────────
    add_heading(doc, "3. Use Case Diagram", level=1)
    add_divider(doc)

    add_heading(doc, "3.1 Deskripsi Aktor", level=2)
    add_table(doc,
        ["Aktor", "Deskripsi"],
        [
            ("Mahasiswa", "Pengguna utama aplikasi yang melakukan semua operasi manajemen tugas."),
            ("Sistem Notifikasi", "Background service (WorkManager) yang mengirimkan reminder deadline otomatis."),
        ],
        col_widths=[4, 12])

    add_heading(doc, "3.2 Daftar Use Case", level=2)
    use_cases = [
        ("UC01", "Tambah Mata Kuliah", "Mahasiswa", "Mahasiswa menambahkan data mata kuliah baru ke sistem."),
        ("UC02", "Edit / Hapus Mata Kuliah", "Mahasiswa", "Mahasiswa mengubah atau menghapus data mata kuliah yang sudah ada."),
        ("UC03", "Tambah Tugas", "Mahasiswa", "Mahasiswa menambahkan tugas baru dengan atribut lengkap (include: UC07, UC08)."),
        ("UC04", "Edit / Hapus Tugas", "Mahasiswa", "Mahasiswa mengubah atau menghapus data tugas yang sudah ada."),
        ("UC05", "Lihat & Cari Tugas", "Mahasiswa", "Mahasiswa melihat daftar tugas dan mencari berdasarkan kata kunci atau filter."),
        ("UC06", "Tandai Selesai", "Mahasiswa", "Mahasiswa menandai tugas sebagai selesai dikerjakan (extend: UC13)."),
        ("UC07", "Set Prioritas", "Mahasiswa", "Mahasiswa menetapkan prioritas tugas: HIGH / MEDIUM / LOW. Di-include oleh UC03."),
        ("UC08", "Set Reminder Deadline", "Mahasiswa", "Mahasiswa menetapkan waktu pengingat untuk deadline tugas (triggers: UC09). Di-include oleh UC03."),
        ("UC09", "Kirim Notifikasi", "Sistem Notifikasi", "Sistem mengirimkan notifikasi reminder ke perangkat pengguna. Dipicu oleh UC08."),
        ("UC10", "Terima Notifikasi", "Sistem Notifikasi", "Pengguna menerima notifikasi reminder deadline dari sistem."),
        ("UC11", "Lihat Kalender Akademik", "Mahasiswa", "Mahasiswa melihat tampilan kalender bulanan dengan penanda tugas dan event."),
        ("UC12", "Tambah Event Kalender", "Mahasiswa", "Mahasiswa menambahkan event akademik (ujian, libur, dll.) ke kalender."),
        ("UC13", "Lihat Statistik Progress", "Mahasiswa", "Mahasiswa melihat ringkasan progress penyelesaian tugas secara visual. Di-extend oleh UC06."),
        ("UC14", "Kelola Profil", "Mahasiswa", "Mahasiswa mengedit informasi profil dan pengaturan notifikasi."),
        ("UC15", "Pomodoro Timer", "Mahasiswa", "Mahasiswa menggunakan timer Pomodoro 25/5 menit untuk fokus belajar."),
    ]
    add_table(doc,
        ["ID", "Use Case", "Aktor", "Deskripsi"],
        use_cases,
        col_widths=[1.5, 4, 3, 7.5])

    add_heading(doc, "3.3 Kode Diagram — PlantUML (untuk diagrams.net)", level=2)
    add_body(doc, "Salin kode berikut, buka https://app.diagrams.net/ → Arrange → Insert → Edit Diagram → PlantUML:")

    plantuml_code = """@startuml
skinparam actorStyle awesome
skinparam backgroundColor #F8F9FA
skinparam usecase {
  BackgroundColor #EEF2FF
  BorderColor #4F46E5
}
left to right direction

actor "Mahasiswa" as user
actor "Sistem Notifikasi" as sys

rectangle "EduTask System" {
  package "Manajemen Mata Kuliah" {
    usecase "Tambah Mata Kuliah" as UC1
    usecase "Edit Mata Kuliah" as UC2
    usecase "Hapus Mata Kuliah" as UC3
    usecase "Lihat Mata Kuliah" as UC4
  }
  package "Manajemen Tugas" {
    usecase "Tambah Tugas" as UC5
    usecase "Edit Tugas" as UC6
    usecase "Hapus Tugas" as UC7
    usecase "Lihat Daftar Tugas" as UC8
    usecase "Filter & Cari Tugas" as UC9
    usecase "Tandai Selesai" as UC10
    usecase "Set Prioritas" as UC11
  }
  package "Reminder & Kalender" {
    usecase "Set Reminder Deadline" as UC12
    usecase "Lihat Kalender Akademik" as UC13
    usecase "Tambah Event Kalender" as UC14
    usecase "Terima Notifikasi" as UC15
  }
  package "Statistik & Profil" {
    usecase "Lihat Statistik Progress" as UC16
    usecase "Kelola Profil" as UC17
    usecase "Pomodoro Timer" as UC18
  }
}

user --> UC1
user --> UC2
user --> UC3
user --> UC4
user --> UC5
user --> UC6
user --> UC7
user --> UC8
user --> UC9
user --> UC10
user --> UC11
user --> UC12
user --> UC13
user --> UC14
user --> UC15
user --> UC16
user --> UC17
user --> UC18
sys --> UC15
UC12 ..> UC15 : <<triggers>>
UC5 ..> UC11 : <<include>>
UC5 ..> UC12 : <<include>>
@enduml"""
    add_code_block(doc, plantuml_code)

    add_page_break(doc)

    # ── SECTION 4: RANCANGAN DATA & ERD ───────────────────────────────────────
    add_heading(doc, "4. Rancangan Data dan ERD", level=1)
    add_divider(doc)

    add_heading(doc, "4.1 Daftar Entitas / Tabel", level=2)
    add_table(doc,
        ["Entitas", "Deskripsi"],
        [
            ("users", "Menyimpan data profil pengguna aplikasi."),
            ("courses", "Menyimpan data mata kuliah yang diambil mahasiswa."),
            ("tasks", "Menyimpan data tugas dengan deadline, prioritas, dan status."),
            ("reminders", "Menyimpan jadwal notifikasi reminder untuk setiap tugas."),
            ("calendar_events", "Menyimpan event akademik pada kalender (ujian, libur, dll.)."),
        ],
        col_widths=[4, 12])

    add_heading(doc, "4.2 Struktur Atribut Entitas", level=2)

    add_heading(doc, "Tabel: users", level=3)
    add_table(doc,
        ["Atribut", "Tipe Data", "Keterangan"],
        [
            ("id", "INTEGER", "Primary Key, Auto Increment"),
            ("name", "TEXT", "Nama lengkap pengguna"),
            ("nim", "TEXT", "Nomor Induk Mahasiswa"),
            ("university", "TEXT", "Nama perguruan tinggi"),
            ("faculty", "TEXT", "Nama fakultas / jurusan"),
            ("photo_path", "TEXT", "Path foto profil (nullable)"),
            ("created_at", "TEXT", "Waktu pembuatan akun (ISO 8601)"),
        ],
        col_widths=[4, 4, 8])

    add_heading(doc, "Tabel: courses", level=3)
    add_table(doc,
        ["Atribut", "Tipe Data", "Keterangan"],
        [
            ("id", "INTEGER", "Primary Key, Auto Increment"),
            ("name", "TEXT", "Nama mata kuliah"),
            ("code", "TEXT", "Kode mata kuliah"),
            ("lecturer", "TEXT", "Nama dosen pengampu"),
            ("color_hex", "TEXT", "Kode warna hex untuk identifikasi visual"),
            ("semester", "INTEGER", "Semester aktif mata kuliah"),
            ("sks", "INTEGER", "Jumlah SKS"),
            ("user_id", "INTEGER", "Foreign Key → users.id"),
            ("created_at", "TEXT", "Waktu pembuatan data"),
        ],
        col_widths=[4, 4, 8])

    add_heading(doc, "Tabel: tasks", level=3)
    add_table(doc,
        ["Atribut", "Tipe Data", "Keterangan"],
        [
            ("id", "INTEGER", "Primary Key, Auto Increment"),
            ("title", "TEXT", "Judul / nama tugas"),
            ("description", "TEXT", "Deskripsi tugas (nullable)"),
            ("course_id", "INTEGER", "Foreign Key → courses.id"),
            ("deadline", "TEXT", "Deadline tugas (ISO 8601)"),
            ("priority", "TEXT", "Tingkat prioritas: HIGH / MEDIUM / LOW"),
            ("status", "TEXT", "Status: PENDING / IN_PROGRESS / COMPLETED"),
            ("notes", "TEXT", "Catatan tambahan (nullable)"),
            ("created_at", "TEXT", "Waktu pembuatan tugas"),
            ("updated_at", "TEXT", "Waktu terakhir diperbarui"),
        ],
        col_widths=[4, 4, 8])

    add_heading(doc, "Tabel: reminders", level=3)
    add_table(doc,
        ["Atribut", "Tipe Data", "Keterangan"],
        [
            ("id", "INTEGER", "Primary Key, Auto Increment"),
            ("task_id", "INTEGER", "Foreign Key → tasks.id"),
            ("remind_at", "TEXT", "Waktu pengingat (ISO 8601)"),
            ("is_sent", "INTEGER", "0 = belum terkirim, 1 = sudah terkirim"),
            ("created_at", "TEXT", "Waktu pembuatan reminder"),
        ],
        col_widths=[4, 4, 8])

    add_heading(doc, "Tabel: calendar_events", level=3)
    add_table(doc,
        ["Atribut", "Tipe Data", "Keterangan"],
        [
            ("id", "INTEGER", "Primary Key, Auto Increment"),
            ("title", "TEXT", "Judul event"),
            ("event_date", "TEXT", "Tanggal event (YYYY-MM-DD)"),
            ("event_type", "TEXT", "Tipe: DEADLINE / EXAM / HOLIDAY / OTHER"),
            ("description", "TEXT", "Keterangan event (nullable)"),
            ("user_id", "INTEGER", "Foreign Key → users.id"),
            ("created_at", "TEXT", "Waktu pembuatan event"),
        ],
        col_widths=[4, 4, 8])

    add_heading(doc, "4.3 Relasi Antar Entitas", level=2)
    add_table(doc,
        ["Relasi", "Kardinalitas", "Keterangan"],
        [
            ("users → courses", "One-to-Many (1:N)", "Satu pengguna memiliki banyak mata kuliah."),
            ("courses → tasks", "One-to-Many (1:N)", "Satu mata kuliah memiliki banyak tugas."),
            ("tasks → reminders", "One-to-Many (1:N)", "Satu tugas dapat memiliki banyak reminder."),
            ("users → calendar_events", "One-to-Many (1:N)", "Satu pengguna dapat membuat banyak event kalender."),
        ],
        col_widths=[4, 4, 8])

    add_heading(doc, "4.4 Kode ERD — Mermaid (untuk diagrams.net)", level=2)
    add_body(doc, "Salin kode berikut, buka https://app.diagrams.net/ → Arrange → Insert → Mermaid:")

    erd_code = """erDiagram
    USER {
        INTEGER id PK
        TEXT name
        TEXT nim
        TEXT university
        TEXT faculty
        TEXT photo_path
        TEXT created_at
    }
    COURSE {
        INTEGER id PK
        TEXT name
        TEXT code
        TEXT lecturer
        TEXT color_hex
        INTEGER semester
        INTEGER sks
        INTEGER user_id FK
        TEXT created_at
    }
    TASK {
        INTEGER id PK
        TEXT title
        TEXT description
        INTEGER course_id FK
        TEXT deadline
        TEXT priority
        TEXT status
        TEXT notes
        TEXT created_at
        TEXT updated_at
    }
    REMINDER {
        INTEGER id PK
        INTEGER task_id FK
        TEXT remind_at
        INTEGER is_sent
        TEXT created_at
    }
    CALENDAR_EVENT {
        INTEGER id PK
        TEXT title
        TEXT event_date
        TEXT event_type
        TEXT description
        INTEGER user_id FK
        TEXT created_at
    }

    USER ||--o{ COURSE : "memiliki"
    USER ||--o{ CALENDAR_EVENT : "membuat"
    COURSE ||--o{ TASK : "berisi"
    TASK ||--o{ REMINDER : "memiliki\""""
    add_code_block(doc, erd_code)

    add_page_break(doc)

    # ── SECTION 5: ACTIVITY & NAVIGASI ────────────────────────────────────────
    add_heading(doc, "5. Rancangan Activity dan Navigasi", level=1)
    add_divider(doc)

    add_heading(doc, "5.1 Daftar Activity dan Fragment", level=2)
    activities = [
        ("SplashActivity", "Activity", "Halaman splash dengan animasi logo. Mengecek status first-launch untuk menentukan navigasi awal."),
        ("OnboardingActivity", "Activity", "Halaman pengenalan aplikasi 3 slide menggunakan ViewPager2. Ditampilkan hanya saat pertama kali membuka aplikasi."),
        ("MainActivity", "Activity (host)", "Activity utama yang menjadi host untuk Navigation Component (Bottom Navigation dengan 4 fragment)."),
        ("HomeFragment", "Fragment", "Dashboard utama: greeting pengguna, upcoming deadlines hari ini, progress ring keseluruhan, shortcut tambah tugas."),
        ("TasksFragment", "Fragment", "Daftar semua tugas dengan TabLayout (Semua / Aktif / Selesai), search bar, dan filter. FAB untuk tambah tugas."),
        ("CalendarFragment", "Fragment", "Tampilan kalender bulanan dengan penanda tugas dan event akademik. Daftar event pada tanggal yang dipilih."),
        ("StatisticsFragment", "Fragment", "Statistik visual: completion rate (donut chart), jumlah tugas per mata kuliah (bar), tugas mingguan."),
        ("AddEditTaskActivity", "Activity", "Form tambah/edit tugas: judul, deskripsi, pilih mata kuliah, deadline date-time picker, prioritas, reminder, notes."),
        ("TaskDetailActivity", "Activity", "Tampilan detail lengkap sebuah tugas. Tombol complete, edit, dan delete. Menampilkan countdown to deadline."),
        ("CoursesActivity", "Activity", "Daftar mata kuliah dalam grid card. FAB untuk tambah mata kuliah baru."),
        ("AddEditCourseActivity", "Activity", "Form tambah/edit mata kuliah: nama, kode, dosen, semester, SKS, pilih warna."),
        ("ProfileActivity", "Activity", "Edit profil pengguna (nama, NIM, kampus, foto). Pengaturan notifikasi (toggle, waktu default reminder)."),
        ("PomodoroActivity", "Activity", "Timer Pomodoro 25/5 menit. Pilih tugas yang sedang dikerjakan. Animasi circular timer, riwayat sesi."),
    ]
    add_table(doc,
        ["Class", "Tipe", "Deskripsi"],
        activities,
        col_widths=[4.5, 3, 8.5])

    add_heading(doc, "5.2 Alur Perpindahan Antar Halaman", level=2)
    flows = [
        ("SplashActivity", "OnboardingActivity", "First launch (SharedPreferences isFirstLaunch = true)"),
        ("SplashActivity", "MainActivity", "Bukan first launch"),
        ("OnboardingActivity", "MainActivity", "Selesai onboarding (tombol Mulai)"),
        ("MainActivity (HomeFragment)", "TaskDetailActivity", "Tap item upcoming task"),
        ("MainActivity (HomeFragment)", "AddEditTaskActivity [ADD]", "Tap FAB atau shortcut tambah"),
        ("MainActivity (TasksFragment)", "TaskDetailActivity", "Tap item task dari list"),
        ("MainActivity (TasksFragment)", "AddEditTaskActivity [ADD]", "Tap FAB"),
        ("TasksFragment (menu)", "CoursesActivity", "Tap ikon Courses di Toolbar"),
        ("TaskDetailActivity", "AddEditTaskActivity [EDIT]", "Tap tombol Edit"),
        ("CoursesActivity", "AddEditCourseActivity [ADD]", "Tap FAB"),
        ("CoursesActivity", "AddEditCourseActivity [EDIT]", "Tap item course → Edit"),
        ("MainActivity (CalendarFragment)", "AddEditTaskActivity [ADD]", "Tap FAB tambah event"),
        ("MainActivity (toolbar)", "ProfileActivity", "Tap ikon profil di Toolbar"),
        ("TaskDetailActivity", "PomodoroActivity", "Tap tombol Pomodoro"),
    ]
    add_table(doc,
        ["Dari", "Ke", "Trigger"],
        flows,
        col_widths=[4.5, 4.5, 7])

    add_heading(doc, "5.3 Kode Diagram Navigasi — Mermaid (untuk diagrams.net)", level=2)
    add_body(doc, "Salin kode berikut, buka https://app.diagrams.net/ → Arrange → Insert → Mermaid:")

    nav_code = """flowchart TD
    A([SplashActivity]) --> B{First Launch?}
    B -->|Ya| C[OnboardingActivity]
    B -->|Tidak| D[MainActivity]
    C --> D

    subgraph MainActivity [MainActivity - Bottom Navigation]
        E[HomeFragment]
        F[TasksFragment]
        G[CalendarFragment]
        H[StatisticsFragment]
    end
    D --- E
    D --- F
    D --- G
    D --- H

    E -->|Tap task| I[TaskDetailActivity]
    E -->|FAB| J[AddEditTaskActivity ADD]
    F -->|Tap task| I
    F -->|FAB| J
    F -->|Menu| K[CoursesActivity]
    I -->|Edit| L[AddEditTaskActivity EDIT]
    I -->|Pomodoro| M[PomodoroActivity]
    K --> N[AddEditCourseActivity ADD/EDIT]
    G -->|FAB| J
    D -->|Profile icon| O[ProfileActivity]

    style A fill:#4F46E5,color:#fff
    style D fill:#7C3AED,color:#fff
    style E fill:#EEF2FF
    style F fill:#EEF2FF
    style G fill:#EEF2FF
    style H fill:#EEF2FF"""
    add_code_block(doc, nav_code)

    add_heading(doc, "5.4 Kode Activity Diagram (Alur Tambah Tugas) — Mermaid", level=2)
    add_body(doc, "Salin kode berikut, buka https://app.diagrams.net/ → Arrange → Insert → Mermaid:")

    act_code = """flowchart TD
    Start([Mulai]) --> A[Buka TasksFragment]
    A --> B[Tap FAB Tambah Tugas]
    B --> C[Buka AddEditTaskActivity]
    C --> D[Isi Judul Tugas]
    D --> E[Pilih Mata Kuliah]
    E --> F[Set Deadline - DateTimePicker]
    F --> G[Pilih Prioritas HIGH / MEDIUM / LOW]
    G --> H{Set Reminder?}
    H -->|Ya| I[Pilih waktu reminder]
    H -->|Tidak| J[Tap Simpan]
    I --> J
    J --> K{Validasi Form}
    K -->|Gagal| L[Tampilkan Error Snackbar]
    L --> D
    K -->|Berhasil| M[Simpan ke Room Database]
    M --> N[Schedule WorkManager Reminder]
    N --> O[Kembali ke TasksFragment]
    O --> End([Selesai])"""
    add_code_block(doc, act_code)

    add_page_break(doc)

    # ── SECTION 6: TEKNOLOGI ──────────────────────────────────────────────────
    add_heading(doc, "6. Teknologi yang Digunakan", level=1)
    add_divider(doc)

    add_heading(doc, "6.1 Stack Teknologi", level=2)
    tech_stack = [
        ("Bahasa Pemrograman", "Kotlin 1.9", "Bahasa resmi Android yang modern, concise, null-safe, dan fully interoperable dengan Java."),
        ("UI Framework", "XML + Material Design 3", "Desain antarmuka deklaratif berbasis XML dengan komponen Material3 dari Google (MaterialCardView, ExtendedFAB, dll.)."),
        ("Database Lokal", "Room (SQLite)", "Abstraction layer di atas SQLite yang menyediakan compile-time SQL verification dan integrasi dengan Kotlin Coroutines."),
        ("Arsitektur", "MVVM + Repository Pattern", "Separation of concerns: ViewModel mengelola UI state, Repository menghubungkan ViewModel ke data source."),
        ("Async Programming", "Kotlin Coroutines + Flow", "Pengganti callback untuk operasi async (DB, network). Flow untuk reactive data stream dari Room."),
        ("Navigation", "Navigation Component", "Pengelolaan navigasi Fragment dengan NavGraph. Mendukung safe args dan back-stack otomatis."),
        ("Background Task", "WorkManager", "Penjadwalan notifikasi reminder yang andal bahkan saat aplikasi tidak berjalan di foreground."),
        ("Dependency Injection", "Manual (Application class)", "Simplified DI tanpa library eksternal untuk menjaga kompleksitas rendah pada tahap ini."),
        ("Paging & List", "RecyclerView + DiffUtil", "Rendering daftar yang efisien dengan deteksi perubahan item secara otomatis."),
        ("Onboarding & Swipe", "ViewPager2", "Komponen swipe halaman modern pengganti ViewPager lama."),
    ]
    add_table(doc,
        ["Komponen", "Teknologi", "Alasan Pemilihan"],
        tech_stack,
        col_widths=[3.5, 4, 8.5])

    add_heading(doc, "6.2 Komponen Android yang Digunakan", level=2)
    components = [
        ("Activity", "SplashActivity, OnboardingActivity, MainActivity, AddEditTaskActivity, TaskDetailActivity, CoursesActivity, AddEditCourseActivity, ProfileActivity, PomodoroActivity"),
        ("Fragment", "HomeFragment, TasksFragment, CalendarFragment, StatisticsFragment"),
        ("ViewModel", "HomeViewModel, TasksViewModel, CalendarViewModel, StatisticsViewModel, CoursesViewModel, ProfileViewModel, PomodoroViewModel"),
        ("Room DAO", "TaskDao, CourseDao, ReminderDao, CalendarEventDao"),
        ("WorkManager", "ReminderWorker — penjadwal notifikasi deadline"),
        ("Notification", "NotificationCompat.Builder — tampilan notifikasi sistem"),
        ("SharedPreferences", "Penyimpanan setting pengguna dan status first-launch"),
        ("CalendarView (Android)", "Tampilan kalender native pada CalendarFragment"),
        ("CountDownTimer", "Timer Pomodoro pada PomodoroActivity"),
        ("RecyclerView", "Daftar tugas, mata kuliah, upcoming deadline"),
    ]
    for comp, detail in components:
        add_bullet(doc, f"{detail}", bold_prefix=f"{comp}: ")

    add_heading(doc, "6.3 Dependency (app/build.gradle)", level=2)
    deps_code = """dependencies {
    // AndroidX Core
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'

    // Room Database
    implementation 'androidx.room:room-runtime:2.6.1'
    implementation 'androidx.room:room-ktx:2.6.1'
    kapt 'androidx.room:room-compiler:2.6.1'

    // Lifecycle - ViewModel & LiveData
    implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-runtime-ktx:2.7.0'

    // Navigation Component
    implementation 'androidx.navigation:navigation-fragment-ktx:2.7.6'
    implementation 'androidx.navigation:navigation-ui-ktx:2.7.6'

    // WorkManager
    implementation 'androidx.work:work-runtime-ktx:2.9.0'

    // Coroutines
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'

    // ViewPager2
    implementation 'androidx.viewpager2:viewpager2:1.0.0'

    // Fragment KTX
    implementation 'androidx.fragment:fragment-ktx:1.6.2'
}"""
    add_code_block(doc, deps_code)

    add_page_break(doc)

    # ── SECTION 7: MOCKUP ─────────────────────────────────────────────────────
    add_heading(doc, "7. Mockup Antarmuka Aplikasi", level=1)
    add_divider(doc)

    add_body(doc,
        "Berikut adalah deskripsi desain antarmuka untuk setiap halaman aplikasi EduTask. "
        "Desain menggunakan tema Material Design 3 dengan palet warna primary Indigo (#4F46E5) "
        "dan secondary Cyan (#06B6D4). Screenshot dapat ditambahkan dari hasil build aplikasi.")

    screens = [
        (
            "Halaman 1: Splash Screen",
            [
                "Layout: FrameLayout dengan background gradient Indigo.",
                "Komponen: ImageView (logo EduTask), TextView nama aplikasi, animasi fade-in + scale.",
                "Durasi: 2 detik, lalu navigasi ke Onboarding atau MainActivity.",
            ]
        ),
        (
            "Halaman 2: Onboarding Screen",
            [
                "Layout: ViewPager2 dengan 3 halaman slide.",
                "Slide 1: Ilustrasi task management, judul 'Kelola Tugas Kuliah', deskripsi singkat.",
                "Slide 2: Ilustrasi reminder, judul 'Jangan Sampai Telat', deskripsi notifikasi.",
                "Slide 3: Ilustrasi statistik, judul 'Pantau Progressmu', deskripsi statistik.",
                "Komponen: TabLayout (dot indicator), tombol Skip, tombol Next/Mulai.",
            ]
        ),
        (
            "Halaman 3: Home / Dashboard",
            [
                "Layout: NestedScrollView dengan CoordinatorLayout.",
                "Komponen atas: Greeting card (nama, tanggal), Progress Ring CircularProgressIndicator.",
                "Section: 'Deadline Hari Ini' — horizontal RecyclerView dengan deadline cards.",
                "Section: 'Tugas Terbaru' — vertikal list 3 tugas terbaru.",
                "FAB: Extended FAB 'Tambah Tugas' di pojok kanan bawah.",
                "Bottom Navigation: Home, Tasks, Calendar, Statistics.",
            ]
        ),
        (
            "Halaman 4: Daftar Tugas",
            [
                "Layout: CoordinatorLayout + AppBarLayout.",
                "Komponen: SearchView di toolbar, TabLayout (Semua / Aktif / Selesai).",
                "List: RecyclerView dengan MaterialCardView per item tugas.",
                "Item card: judul, nama matkul (color chip), deadline, priority badge, status icon.",
                "FAB: Extended FAB 'Tambah Tugas'.",
                "Empty state: ilustrasi + teks ketika list kosong.",
            ]
        ),
        (
            "Halaman 5: Kalender Akademik",
            [
                "Layout: NestedScrollView.",
                "Komponen atas: CalendarView Android native (tampilan bulan).",
                "Komponen bawah: RecyclerView event pada tanggal yang dipilih.",
                "Event item: warna berdasarkan tipe (DEADLINE = merah, EXAM = oranye, HOLIDAY = hijau).",
                "FAB: Tambah event kalender.",
            ]
        ),
        (
            "Halaman 6: Statistik Progress",
            [
                "Layout: NestedScrollView.",
                "Card 1: Completion Rate — CircularProgressIndicator besar (% selesai), angka tugas selesai vs total.",
                "Card 2: Tugas per Mata Kuliah — LinearProgressIndicator per matkul dengan label.",
                "Card 3: Ringkasan Minggu Ini — 4 chip angka (Total / Selesai / Aktif / Overdue).",
                "Card 4: Distribusi Prioritas — 3 bar horizontal (HIGH/MEDIUM/LOW) dengan warna.",
            ]
        ),
        (
            "Halaman 7: Tambah / Edit Tugas",
            [
                "Layout: NestedScrollView + MaterialToolbar.",
                "Field: TextInputLayout Judul (required), Deskripsi (multiline).",
                "Dropdown: Pilih Mata Kuliah (MaterialAutoCompleteTextView).",
                "Date-Time Picker: Deadline menggunakan MaterialDatePicker + MaterialTimePicker.",
                "Chip Group: Prioritas (HIGH / MEDIUM / LOW) dengan warna berbeda.",
                "Switch: Aktifkan Reminder + TimePicker waktu reminder.",
                "Field: Notes (optional, multiline).",
                "Button: Simpan Tugas (full-width MaterialButton).",
            ]
        ),
        (
            "Halaman 8: Detail Tugas",
            [
                "Layout: CoordinatorLayout + CollapsingToolbarLayout.",
                "Header: Warna matkul, judul tugas, priority badge, status chip.",
                "Info section: deadline countdown, nama matkul, deskripsi, notes.",
                "Reminder section: waktu reminder yang sudah di-set.",
                "Action buttons: Tandai Selesai (primary), Edit (outline), Hapus (text danger).",
                "FAB: Pomodoro Timer untuk mulai belajar langsung.",
            ]
        ),
        (
            "Halaman 9: Daftar Mata Kuliah",
            [
                "Layout: CoordinatorLayout.",
                "Grid: RecyclerView 2 kolom dengan MaterialCardView per matkul.",
                "Card: Warna header sesuai color_hex, nama matkul, kode, dosen, badge jumlah tugas.",
                "FAB: Tambah Mata Kuliah.",
                "Long press: Opsi edit / hapus via ContextMenu.",
            ]
        ),
        (
            "Halaman 10: Tambah / Edit Mata Kuliah",
            [
                "Layout: NestedScrollView.",
                "Field: Nama Mata Kuliah, Kode MK, Nama Dosen.",
                "Spinner: Semester (dropdown 1-8).",
                "NumberPicker: SKS (1-6).",
                "Color Picker: Grid 12 warna pilihan untuk identifikasi visual.",
                "Preview: Card preview tampilan matkul dengan warna yang dipilih.",
                "Button: Simpan (full-width).",
            ]
        ),
        (
            "Halaman 11: Profil Pengguna",
            [
                "Layout: NestedScrollView.",
                "Header: CircleImageView foto profil (tap untuk ganti), nama, NIM.",
                "Section Profil: Field nama, NIM, universitas, fakultas.",
                "Section Notifikasi: Toggle aktifkan notifikasi, TimePicker default reminder.",
                "Section Tentang: Versi aplikasi, link kebijakan privasi.",
                "Button: Simpan Profil.",
            ]
        ),
        (
            "Halaman 12: Pomodoro Timer",
            [
                "Layout: ConstraintLayout dengan dark/semi-dark background.",
                "Komponen utama: CircularProgressIndicator besar (countdown visual).",
                "TextView: Sisa waktu (MM:SS) ukuran besar.",
                "Status: Label 'Fokus' (25 min) atau 'Istirahat' (5 min).",
                "Tugas terhubung: Card kecil menampilkan tugas yang sedang dikerjakan.",
                "Controls: Tombol Play/Pause, Reset, Skip.",
                "Counter: Jumlah sesi Pomodoro selesai hari ini.",
            ]
        ),
    ]

    for screen_title, details in screens:
        add_heading(doc, screen_title, level=2)
        for d in details:
            add_bullet(doc, d)

    add_page_break(doc)

    # ── SECTION 8: RANCANGAN LAYOUT XML ───────────────────────────────────────
    add_heading(doc, "8. Rancangan Layout XML", level=1)
    add_divider(doc)

    add_heading(doc, "8.1 Daftar File Layout", level=2)
    layouts = [
        ("activity_splash.xml", "FrameLayout", "Layout splash screen dengan logo dan animasi."),
        ("activity_onboarding.xml", "ViewPager2 + TabLayout", "Kontainer 3 halaman onboarding."),
        ("layout_onboarding_page.xml", "ConstraintLayout", "Template satu halaman onboarding (reused 3x)."),
        ("activity_main.xml", "CoordinatorLayout + BottomNavigationView", "Host activity dengan bottom nav dan NavHostFragment."),
        ("fragment_home.xml", "CoordinatorLayout + NestedScrollView", "Dashboard dengan progress ring dan upcoming tasks."),
        ("fragment_tasks.xml", "CoordinatorLayout + TabLayout + RecyclerView", "Daftar tugas dengan tab status."),
        ("fragment_calendar.xml", "NestedScrollView + CalendarView + RecyclerView", "Kalender dan daftar event."),
        ("fragment_statistics.xml", "NestedScrollView + LinearLayout", "Cards statistik dan progress bars."),
        ("activity_add_edit_task.xml", "NestedScrollView + MaterialToolbar", "Form lengkap tambah/edit tugas."),
        ("activity_task_detail.xml", "CoordinatorLayout + CollapsingToolbarLayout", "Detail tugas dengan action buttons."),
        ("activity_courses.xml", "CoordinatorLayout + RecyclerView (GridLayoutManager)", "Grid daftar mata kuliah."),
        ("activity_add_edit_course.xml", "NestedScrollView", "Form tambah/edit mata kuliah + color picker."),
        ("activity_profile.xml", "NestedScrollView + MaterialToolbar", "Form profil dan pengaturan notifikasi."),
        ("activity_pomodoro.xml", "ConstraintLayout", "Timer Pomodoro dengan circular indicator."),
        ("item_task_card.xml", "MaterialCardView", "Item card untuk RecyclerView daftar tugas."),
        ("item_course_card.xml", "MaterialCardView", "Item card untuk grid daftar mata kuliah."),
        ("item_upcoming_deadline.xml", "MaterialCardView (horizontal)", "Item kompak untuk upcoming deadline di Home."),
    ]
    add_table(doc,
        ["File", "Root Layout", "Deskripsi"],
        layouts,
        col_widths=[5, 4.5, 6.5])

    add_heading(doc, "8.2 Komponen UI Utama per Halaman", level=2)
    ui_components = [
        ("activity_main.xml", "FragmentContainerView (NavHost), BottomNavigationView, CoordinatorLayout"),
        ("fragment_home.xml", "MaterialToolbar, CircularProgressIndicator, HorizontalScrollView, RecyclerView, ExtendedFloatingActionButton"),
        ("fragment_tasks.xml", "SearchView, TabLayout, RecyclerView, ExtendedFloatingActionButton, Chip (filter)"),
        ("fragment_calendar.xml", "CalendarView, RecyclerView, FloatingActionButton"),
        ("fragment_statistics.xml", "MaterialCardView, CircularProgressIndicator, LinearProgressIndicator, TextViews"),
        ("activity_add_edit_task.xml", "TextInputLayout (x4), MaterialAutoCompleteTextView, ChipGroup, MaterialDatePicker (dialog), SwitchMaterial, MaterialButton"),
        ("activity_task_detail.xml", "CollapsingToolbarLayout, Chip (status), Chip (priority), CountdownTextView, MaterialButton (x3)"),
        ("activity_courses.xml", "RecyclerView (GridLayoutManager 2 col), ExtendedFloatingActionButton"),
        ("activity_add_edit_course.xml", "TextInputLayout (x3), Spinner, NumberPicker-like Chip, GridLayout (color picker), MaterialButton"),
        ("activity_pomodoro.xml", "CircularProgressIndicator, TextView (MM:SS), MaterialCardView (task info), ImageButton (play/pause), ImageButton (reset)"),
    ]
    add_table(doc,
        ["Layout File", "Komponen UI"],
        ui_components,
        col_widths=[5.5, 10.5])

    add_heading(doc, "8.3 Contoh Kode Layout — item_task_card.xml", level=2)
    xml_example = """<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="8dp"
    app:cardCornerRadius="12dp"
    app:cardElevation="2dp"
    app:strokeWidth="0dp">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:padding="16dp"
        android:layout_width="match_parent"
        android:layout_height="wrap_content">

        <View
            android:id="@+id/priorityIndicator"
            android:layout_width="4dp"
            android:layout_height="0dp"
            android:background="@color/priority_high"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent" />

        <TextView
            android:id="@+id/tvTaskTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:textSize="15sp"
            android:textStyle="bold"
            android:textColor="@color/text_primary"
            app:layout_constraintStart_toEndOf="@id/priorityIndicator"
            app:layout_constraintTop_toTopOf="parent"
            android:layout_marginStart="12dp" />

        <com.google.android.material.chip.Chip
            android:id="@+id/chipCourse"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            app:layout_constraintStart_toStartOf="@id/tvTaskTitle"
            app:layout_constraintTop_toBottomOf="@id/tvTaskTitle" />

        <TextView
            android:id="@+id/tvDeadline"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textSize="12sp"
            android:textColor="@color/text_secondary"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintBottom_toBottomOf="parent" />

    </androidx.constraintlayout.widget.ConstraintLayout>
</com.google.android.material.card.MaterialCardView>"""
    add_code_block(doc, xml_example)

    add_page_break(doc)

    # ── SECTION 9: KESIMPULAN ─────────────────────────────────────────────────
    add_heading(doc, "9. Kesimpulan", level=1)
    add_divider(doc)

    add_heading(doc, "9.1 Kelayakan Aplikasi", level=2)
    add_body(doc,
        "Aplikasi EduTask layak untuk dikembangkan sebagai solusi nyata bagi permasalahan "
        "manajemen tugas kuliah mahasiswa. Perancangan telah mempertimbangkan kebutuhan "
        "pengguna secara komprehensif dengan fitur CRUD lengkap, reminder otomatis, "
        "visualisasi progress, dan fitur produktivitas tambahan (Pomodoro). "
        "Pemilihan teknologi Room + MVVM + Kotlin Coroutines memastikan arsitektur yang "
        "scalable, testable, dan sesuai best practice Android modern.")

    add_heading(doc, "9.2 Manfaat bagi Pengguna", level=2)
    for m in [
        "Mengurangi risiko lupa deadline dengan reminder otomatis berbasis WorkManager.",
        "Membantu prioritisasi tugas sehingga mahasiswa fokus pada yang paling urgent.",
        "Meningkatkan produktivitas belajar melalui teknik Pomodoro yang terintegrasi.",
        "Memberikan visibilitas progres akademik secara real-time lewat dashboard statistik.",
        "Menyederhanakan pengelolaan banyak mata kuliah dalam satu aplikasi terpadu.",
    ]:
        add_bullet(doc, m)

    add_heading(doc, "9.3 Potensi Pengembangan di Masa Mendatang", level=2)
    potentials = [
        ("Sinkronisasi Cloud", "Integrasi dengan Firebase Firestore untuk backup dan sinkronisasi data antar perangkat."),
        ("Mode Kolaborasi", "Fitur berbagi tugas dan pengumuman antar mahasiswa dalam satu kelompok belajar."),
        ("Integrasi Siakad", "Parsing jadwal kuliah dari portal akademik kampus untuk mengisi kalender otomatis."),
        ("AI Smart Reminder", "Sistem cerdas yang menyesuaikan waktu reminder berdasarkan pola kebiasaan belajar."),
        ("Widget Homescreen", "Widget Android untuk melihat deadline terdekat langsung dari homescreen."),
        ("Gamifikasi", "Sistem badge, streak, dan level untuk meningkatkan motivasi penyelesaian tugas."),
        ("Export PDF", "Laporan progres akademik per semester dalam format PDF."),
    ]
    add_table(doc,
        ["Fitur", "Deskripsi"],
        potentials,
        col_widths=[4.5, 11.5])

    add_body(doc,
        "\nDengan rancangan yang terstruktur dan teknologi yang tepat, EduTask memiliki potensi "
        "besar untuk menjadi aplikasi produktivitas akademik yang benar-benar bermanfaat bagi "
        "mahasiswa Indonesia.")

    return doc


if __name__ == "__main__":
    doc = build_document()
    output_path = "/home/rakukntua/data/TUGAS/semester_4/Pemrograman Mobile/EduTask_Dokumentasi.docx"
    doc.save(output_path)
    print(f"Dokumen berhasil dibuat: {output_path}")
