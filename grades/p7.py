#!/usr/bin/env python3
import json, os, sys, random, string, time, csv
from pathlib import Path

try:
    import requests
except ImportError:
    print("requests not installed")
    sys.exit(1)

BASE_URL = os.environ.get("P7_BASE_URL", "http://localhost:8080")
API_STUDENTS = f"{BASE_URL}/api/students"
API_SUBJECTS = f"{BASE_URL}/api/subjects"

# CSV output (for later ingestion on your server)
OUT_DIR = Path("grades")
OUT_DIR.mkdir(parents=True, exist_ok=True)
CSV_PATH = OUT_DIR / "result_p7.csv"

def repo_info():
    repo = os.environ.get("GITHUB_REPOSITORY", "")
    actor = os.environ.get("GITHUB_ACTOR", "")
    sha = os.environ.get("GITHUB_SHA", "")
    run_id = os.environ.get("GITHUB_RUN_ID", "")
    return repo, actor, sha, run_id

def _rand_id():
    return random.randint(10000, 99999)

def _rand_suffix(n=5):
    return ''.join(random.choices(string.ascii_lowercase + string.digits, k=n))

def score_line(ok, pts, msg):
    status = "OK" if ok else "FAIL"
    print(f"[{status}] (+{pts if ok else 0}) {msg}")
    return pts if ok else 0

def wait_for_service(url, timeout=20):
    import time
    start = time.time()
    while time.time() - start < timeout:
        try:
            r = requests.get(url, timeout=2)
            if r.status_code < 500:
                return True
        except Exception:
            pass
        time.sleep(1)
    return False

def test_students():
    total = 0
    max_score = 10
    print("\n=== Pruebas: STUDENTS ===")

    # 1) service up + GET all
    try:
        r = requests.get(API_STUDENTS, timeout=10)
        ok = r.status_code == 200 and isinstance(r.json(), list)
        total += score_line(ok, 2, "GET /api/students responde 200 y devuelve lista")
    except Exception as e:
        print("Error conectando a /api/students:", e)
        return total, max_score

    # 2) POST create
    sid = _rand_id()
    payload = {"id": sid, "name": "Test Student", "email": f"student_{_rand_suffix()}@test.com"}
    try:
        r = requests.post(API_STUDENTS, json=payload, timeout=10)
        total += score_line(r.status_code == 201, 2, "POST /api/students crea estudiante (201)")
    except Exception as e:
        print("Error en POST /api/students:", e)

    # 3) GET by id
    try:
        r = requests.get(f"{API_STUDENTS}/{sid}", timeout=10)
        ok = r.status_code == 200 and r.json().get("id") == sid
        total += score_line(ok, 2, "GET /api/students/{id} devuelve el creado (200)")
    except Exception as e:
        print("Error en GET /api/students/{id}:", e)

    # 4) PUT update
    try:
        upd = {"id": sid, "name": "Updated Name", "email": f"upd_{_rand_suffix()}@test.com"}
        r = requests.put(f"{API_STUDENTS}/{sid}", json=upd, timeout=10)
        ok = r.status_code == 200 and r.json().get("name") == "Updated Name"
        total += score_line(ok, 2, "PUT /api/students/{id} actualiza (200)")
    except Exception as e:
        print("Error en PUT /api/students/{id}:", e)

    # 5) DELETE
    try:
        r = requests.delete(f"{API_STUDENTS}/{sid}", timeout=10)
        total += score_line(r.status_code == 204, 2, "DELETE /api/students/{id} elimina (204)")
    except Exception as e:
        print("Error en DELETE /api/students/{id}:", e)

    return total, max_score

def test_subjects():
    total = 0
    max_score = 10
    print("\n=== Pruebas: SUBJECTS ===")

    # 1) GET all
    try:
        r = requests.get(API_SUBJECTS, timeout=10)
        ok = r.status_code == 200 and isinstance(r.json(), list)
        total += score_line(ok, 2, "GET /api/subjects responde 200 y devuelve lista")
    except Exception as e:
        print("Error conectando a /api/subjects:", e)
        return total, max_score

    # 2) POST create
    sub_id = _rand_id()
    payload = {
        "id": sub_id,
        "code": f"ALG{_rand_suffix(2)}".upper(),
        "name": "Álgebra Lineal",
        "ects": 6
    }
    try:
        r = requests.post(API_SUBJECTS, json=payload, timeout=10)
        total += score_line(r.status_code == 201, 2, "POST /api/subjects crea asignatura (201)")
    except Exception as e:
        print("Error en POST /api/subjects:", e)

    # 3) GET by id
    try:
        r = requests.get(f"{API_SUBJECTS}/{sub_id}", timeout=10)
        ok = r.status_code == 200 and r.json().get("id") == sub_id
        total += score_line(ok, 2, "GET /api/subjects/{id} devuelve la creada (200)")
    except Exception as e:
        print("Error en GET /api/subjects/{id}:", e)

    # 4) PUT update
    try:
        upd = {
            "id": sub_id,
            "code": "ALG",
            "name": "Álgebra Lineal (Actualizada)",
            "ects": 6
        }
        r = requests.put(f"{API_SUBJECTS}/{sub_id}", json=upd, timeout=10)
        ok = r.status_code == 200 and r.json().get("name", "").startswith("Álgebra Lineal")
        total += score_line(ok, 2, "PUT /api/subjects/{id} actualiza (200)")
    except Exception as e:
        print("Error en PUT /api/subjects/{id}:", e)

    # 5) DELETE
    try:
        r = requests.delete(f"{API_SUBJECTS}/{sub_id}", timeout=10)
        total += score_line(r.status_code == 204, 2, "DELETE /api/subjects/{id} elimina (204)")
    except Exception as e:
        print("Error en DELETE /api/subjects/{id}:", e)

    return total, max_score

def write_csv(total, max_score, passed):
    repo, actor, sha, run_id = repo_info()
    with open(CSV_PATH, "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(["repository","actor","commit","run_id","score","max_score","passed"])
        w.writerow([repo, actor, sha, run_id, total, max_score, "yes" if passed else "no"])

def main():
    # Esperar a que el servicio esté arriba (por si tarda)
    if not wait_for_service(API_STUDENTS, timeout=30):
        print("El servicio no respondió a tiempo en /api/students. Intento continuar igualmente...")

    s_total, s_max = test_students()
    subj_total, subj_max = test_subjects()

    total = s_total + subj_total
    max_score = s_max + subj_max
    print(f"\nPUNTUACIÓN TOTAL: {total}/{max_score}")

    # criterio de aprobado (>=50%)
    passed = total >= (max_score // 2)
    write_csv(total, max_score, passed)

    # exit code controla el estado del job en Actions
    if passed:
        sys.exit(0)
    else:
        sys.exit(1)

if __name__ == "__main__":
    main()
