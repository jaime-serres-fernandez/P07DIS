#!/usr/bin/env python3
import os, re, sys, csv, json, random, string, time
from typing import List, Tuple, Optional

# ----------------- Config -----------------
BASE_URL = os.environ.get("P7_BASE_URL", "http://localhost:8080")
API_STUDENTS = f"{BASE_URL}/api/students"
API_SUBJECTS = f"{BASE_URL}/api/subjects"
API_ENROLLMENTS = f"{BASE_URL}/api/enrollments"
WAIT_TIMEOUT = 30  # segundos para esperar que levante el servicio

# ----------------- Dependencia opcional -----------------
try:
    import requests  # type: ignore
except Exception:
    requests = None  # seguimos sin romper CI

# ----------------- Utilidades comunes (estilo P5) -----------------
def extract_github_user() -> str:
    repo_name = os.getenv("GITHUB_REPOSITORY", "")  # owner/repo
    if repo_name:
        repo_short = repo_name.split("/")[-1]
    else:
        repo_short = os.path.basename(os.getcwd())
    # Limpieza de prefijos habituales para P7
    cleaned = re.sub(r"(?i)^(DIS|dis)[_-]?p07[_-]?", "", repo_short)
    cleaned = re.sub(r"(?i)^p07[_-]?", "", cleaned)
    return cleaned or repo_short or "desconocido"

def write_csv_row(path: str, headers: List[str], row: List[str], append: bool = True):
    os.makedirs(os.path.dirname(path) or ".", exist_ok=True)
    file_exists = os.path.exists(path)
    mode = "a" if append else "w"
    with open(path, mode, newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        if not file_exists or not append:
            w.writerow(headers)
        w.writerow(row)

def _rand_id():
    return random.randint(10000, 99999)

def _rand_suffix(n=5):
    import string as _s
    return ''.join(random.choices(_s.ascii_lowercase + _s.digits, k=n))

def wait_for_service(url: str, timeout: int = WAIT_TIMEOUT) -> bool:
    if requests is None:
        return False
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

# ----------------- Pruebas con recogida de criterios -----------------
# Cada entrada de 'checks' será (nombre, peso, ok_bool)
def test_students(checks: List[Tuple[str, float, int]]):
    sid = _rand_id()

    # 1) GET /api/students -> 200 lista
    ok = 0
    if requests is not None:
        try:
            r = requests.get(API_STUDENTS, timeout=10)
            ok = 1 if (r.status_code == 200 and isinstance(r.json(), list)) else 0
        except Exception:
            ok = 0
    checks.append(("students_get_all_200", 0.53, ok))

    # 2) POST create -> 201
    ok = 0
    if requests is not None:
        payload = {"id": sid, "name": "Test Student", "email": f"student_{_rand_suffix()}@test.com"}
        try:
            r = requests.post(API_STUDENTS, json=payload, timeout=10)
            ok = 1 if r.status_code == 201 else 0
        except Exception:
            ok = 0
    checks.append(("students_post_201", 0.53, ok))

    # 3) GET by id -> 200 y mismo id
    ok = 0
    if requests is not None:
        try:
            r = requests.get(f"{API_STUDENTS}/{sid}", timeout=10)
            ok = 1 if (r.status_code == 200 and (r.json() or {}).get("id") == sid) else 0
        except Exception:
            ok = 0
    checks.append(("students_get_id_200", 0.53, ok))

    # 4) PUT update -> 200 y nombre actualizado
    ok = 0
    if requests is not None:
        try:
            upd = {"id": sid, "name": "Updated Name", "email": f"upd_{_rand_suffix()}@test.com"}
            r = requests.put(f"{API_STUDENTS}/{sid}", json=upd, timeout=10)
            ok = 1 if (r.status_code == 200 and (r.json() or {}).get("name") == "Updated Name") else 0
        except Exception:
            ok = 0
    checks.append(("students_put_200", 0.53, ok))

    # 5) DELETE -> 204
    ok = 0
    if requests is not None:
        try:
            r = requests.delete(f"{API_STUDENTS}/{sid}", timeout=10)
            ok = 1 if r.status_code == 204 else 0
        except Exception:
            ok = 0
    checks.append(("students_delete_204", 0.53, ok))

def test_subjects(checks: List[Tuple[str, float, int]]):
    sub_id = _rand_id()

    # 1) GET /api/subjects -> 200 lista
    ok = 0
    if requests is not None:
        try:
            r = requests.get(API_SUBJECTS, timeout=10)
            ok = 1 if (r.status_code == 200 and isinstance(r.json(), list)) else 0
        except Exception:
            ok = 0
    checks.append(("subjects_get_all_200", 0.53, ok))

    # 2) POST create -> 201
    ok = 0
    if requests is not None:
        payload = {
            "id": sub_id,
            "code": f"ALG{_rand_suffix(2)}".upper(),
            "name": "Álgebra Lineal",
            "ects": 6
        }
        try:
            r = requests.post(API_SUBJECTS, json=payload, timeout=10)
            ok = 1 if r.status_code == 201 else 0
        except Exception:
            ok = 0
    checks.append(("subjects_post_201", 0.53, ok))

    # 3) GET by id -> 200 y mismo id
    ok = 0
    if requests is not None:
        try:
            r = requests.get(f"{API_SUBJECTS}/{sub_id}", timeout=10)
            ok = 1 if (r.status_code == 200 and (r.json() or {}).get("id") == sub_id) else 0
        except Exception:
            ok = 0
    checks.append(("subjects_get_id_200", 0.53, ok))

    # 4) PUT update -> 200 y nombre actualizado
    ok = 0
    if requests is not None:
        try:
            upd = {"id": sub_id, "code": "ALG", "name": "Álgebra Lineal (Actualizada)", "ects": 6}
            r = requests.put(f"{API_SUBJECTS}/{sub_id}", json=upd, timeout=10)
            body = (r.json() or {}) if r.headers.get("content-type","").startswith("application/json") else {}
            ok = 1 if (r.status_code == 200 and str(body.get("name","")).startswith("Álgebra Lineal")) else 0
        except Exception:
            ok = 0
    checks.append(("subjects_put_200", 0.53, ok))

    # 5) DELETE -> 204
    ok = 0
    if requests is not None:
        try:
            r = requests.delete(f"{API_SUBJECTS}/{sub_id}", timeout=10)
            ok = 1 if r.status_code == 204 else 0
        except Exception:
            ok = 0
    checks.append(("subjects_delete_204", 0.53, ok))

def test_git_flow(checks: List[Tuple[str, float, int]]):
    """Evalúa Git Flow basándose en estructura de branches y commits"""
    import subprocess
    
    # 1) Verificar existencia de branch develop
    ok = 0
    try:
        result = subprocess.run(['git', 'branch', '-a'], capture_output=True, text=True, timeout=5)
        if 'develop' in result.stdout or 'origin/develop' in result.stdout:
            ok = 1
    except Exception:
        ok = 0
    checks.append(("gitflow_develop_exists", 0.88, ok))

    # 2) Verificar existencia de features branches en historial
    ok = 0
    try:
        result = subprocess.run(['git', 'log', '--all', '--oneline', '--grep=feature'], capture_output=True, text=True, timeout=5)
        if len(result.stdout.strip().split('\n')) >= 3:  # Al menos 3 commits con "feature"
            ok = 1
    except Exception:
        try:
            # Alternativa: buscar en branch names
            result = subprocess.run(['git', 'branch', '-a'], capture_output=True, text=True, timeout=5)
            feature_count = result.stdout.count('feature/')
            if feature_count >= 2:  # Al menos 2 feature branches
                ok = 1
        except Exception:
            ok = 0
    checks.append(("gitflow_feature_branches", 0.88, ok))

    # 3) Verificar commits organizados (más de 10 commits sugiere desarrollo estructurado)
    ok = 0
    try:
        result = subprocess.run(['git', 'rev-list', '--count', 'HEAD'], capture_output=True, text=True, timeout=5)
        commit_count = int(result.stdout.strip())
        if commit_count >= 10:
            ok = 1
    except Exception:
        ok = 0
    checks.append(("gitflow_structured_commits", 0.88, ok))

def test_enrollments(checks: List[Tuple[str, float, int]]):
    enr_id = _rand_id()
    student_id = 1  # Asumimos que existe
    subject_id = 1  # Asumimos que existe

    # 1) GET /api/enrollments -> 200 lista
    ok = 0
    if requests is not None:
        try:
            r = requests.get(API_ENROLLMENTS, timeout=10)
            ok = 1 if (r.status_code == 200 and isinstance(r.json(), list)) else 0
        except Exception:
            ok = 0
    checks.append(("enrollments_get_all_200", 0.52, ok))

    # 2) POST create -> 201
    ok = 0
    if requests is not None:
        payload = {
            "id": enr_id,
            "studentId": student_id,
            "subjectId": subject_id,
            "enrollmentDate": "2024-10-01",
            "status": "ACTIVE"
        }
        try:
            r = requests.post(API_ENROLLMENTS, json=payload, timeout=10)
            ok = 1 if r.status_code == 201 else 0
        except Exception:
            ok = 0
    checks.append(("enrollments_post_201", 0.52, ok))

    # 3) GET by id -> 200 y mismo id
    ok = 0
    if requests is not None:
        try:
            r = requests.get(f"{API_ENROLLMENTS}/{enr_id}", timeout=10)
            ok = 1 if (r.status_code == 200 and (r.json() or {}).get("id") == enr_id) else 0
        except Exception:
            ok = 0
    checks.append(("enrollments_get_id_200", 0.52, ok))

    # 4) PUT update grade -> 200
    ok = 0
    if requests is not None:
        try:
            r = requests.put(f"{API_ENROLLMENTS}/{enr_id}/grade", json={"grade": 8.5}, timeout=10)
            ok = 1 if r.status_code == 200 else 0
        except Exception:
            ok = 0
    checks.append(("enrollments_put_grade_200", 0.52, ok))

    # 5) GET by student -> 200 y contiene nuestro enrollment
    ok = 0
    if requests is not None:
        try:
            r = requests.get(f"{API_ENROLLMENTS}/student/{student_id}", timeout=10)
            data = r.json() if r.status_code == 200 else []
            ok = 1 if (r.status_code == 200 and isinstance(data, list) and any(e.get("id") == enr_id for e in data)) else 0
        except Exception:
            ok = 0
    checks.append(("enrollments_get_by_student_200", 0.52, ok))

def test_thunder_client_evidences(checks: List[Tuple[str, float, int]]):
    """Evalúa la existencia de capturas de Thunder Client con nombres específicos"""
    evidences_folder = os.path.join(os.getcwd(), "evidencias")
    
    # Lista de archivos requeridos (nombres exactos, case sensitive)
    required_files = [
        "ThunderClient_GET_Students",
        "ThunderClient_POST_Students", 
        "ThunderClient_GET_Subjects",
        "ThunderClient_POST_Enrollments",
        "ThunderClient_GET_Enrollments_Student"
    ]
    
    for file_name in required_files:
        ok = 0
        # Verificar si existe con extensión .png o .jpg
        png_path = os.path.join(evidences_folder, f"{file_name}.png")
        jpg_path = os.path.join(evidences_folder, f"{file_name}.jpg")
        
        if os.path.exists(png_path) or os.path.exists(jpg_path):
            ok = 1
            
        checks.append((f"evidence_{file_name}", 0.4, ok))

# ----------------- Empaquetado CSV y salida -----------------
def build_comentarios(checks: List[Tuple[str, float, int]], final_10: float) -> str:
    s = "criterio,peso,ok(0/1)\n"
    for name, weight, ok in checks:
        s += f"{name},{weight},{ok}\n"
    s += f"TOTAL,10,{final_10}\n"
    return s

def main():
    checks: List[Tuple[str, float, int]] = []
    notes: List[str] = []

    # Intento de espera (no obligatorio)
    if requests is None:
        notes.append("La librería 'requests' no está instalada; no se pudieron ejecutar llamadas HTTP.")
    else:
        if not wait_for_service(API_STUDENTS, timeout=WAIT_TIMEOUT):
            notes.append(f"No hubo respuesta en {API_STUDENTS} en {WAIT_TIMEOUT}s. Se continúa igualmente.")

    # Ejecutar test suites (aunque falle el servicio recogerán 0)
    test_students(checks)              # 2.65 puntos (5 * 0.53)
    test_subjects(checks)              # 2.65 puntos (5 * 0.53)
    test_git_flow(checks)              # 2.64 puntos (3 * 0.88)  
    test_enrollments(checks)           # 2.60 puntos (5 * 0.52)
    test_thunder_client_evidences(checks)  # 2.00 puntos (5 * 0.4)

    # Suma y normalización a /10 (total: 2.65 + 2.65 + 2.64 + 2.60 + 2.00 = 12.54 -> normalizar a 10)
    score_raw = sum(weight for _, weight, ok in checks if ok == 1)
    max_score = sum(weight for _, weight, _ in checks)  
    final_10 = round((score_raw * 10.0) / (max_score if max_score > 0 else 1.0), 2)

    # Escribir resultados.csv (formato uniforme P5/P6)
    github_user = extract_github_user()
    local_csv = os.path.join(os.getcwd(), "resultados.csv")
    comentarios = build_comentarios(checks, final_10)
    write_csv_row(
        local_csv,
        ["Usuario GitHub", "Practica", "Nota", "Comentarios"],
        [github_user, "P7", str(final_10), comentarios],
        append=False,
    )

    # Imprimir un pequeño reporte JSON (útil en logs)
    report = {
        "score_raw": score_raw,
        "max_score": max_score,
        "final_10": final_10,
        "notes": notes,
        "base_url": BASE_URL
    }
    print(json.dumps(report, indent=2, ensure_ascii=False))

    # ¡Importante! Nunca romper el CI
    sys.exit(0)

if __name__ == "__main__":
    main()
