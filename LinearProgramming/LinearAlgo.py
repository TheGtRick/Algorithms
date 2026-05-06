import subprocess
from pathlib import Path

MODEL = "wifi_load.mod"
DATA = "generated.dat"
OUT = "output.txt"


def ask_int(prompt: str, min_value = 0) -> int:
    while True:
        try:
            v = int(input(prompt).strip())
            if min_value is not None and v < min_value:
                print(f"Enter an integer >= {min_value}.")
                continue
            return v
        except ValueError:
            print("Enter an integer.")


def write_dat(entities, wifis, penalty: int) -> None:
    lines = []
    lines.append("data;\n\n")

    lines.append("set E := " + " ".join(e["name"] for e in entities) + ";\n")
    lines.append("set W := " + " ".join(w["name"] for w in wifis) + ";\n\n")

    lines.append("param: x y z l :=\n")
    for e in entities:
        lines.append(f"{e['name']} {e['x']} {e['y']} {e['z']} {e['l']}\n")
    lines.append(";\n\n")

    lines.append("param: xw yw zw s c r :=\n")
    for w in wifis:
        lines.append(f"{w['name']} {w['xw']} {w['yw']} {w['zw']} {w['s']} {w['c']} {w['r']}\n")
    lines.append(";\n\n")

    lines.append(f"param penalty := {penalty};\n\n")
    lines.append("end;\n")

    Path(DATA).write_text("".join(lines), encoding="utf-8")


def run_solver() -> None:
    cmd = ["glpsol", "--model", MODEL, "--data", DATA]
    proc = subprocess.run(cmd, capture_output=True, text=True)

    if proc.returncode != 0:
        print("\nGLPK failed:")
        print(proc.stdout)
        print(proc.stderr)
        raise SystemExit(1)


def parse_output():
    p = Path(OUT)
    if not p.exists():
        raise FileNotFoundError(f"Missing {OUT}. Check that wifi_load.mod writes output.txt with printf.")

    mm = None
    penalty = None
    wifi_loads = {}
    assigns = {}
    unconnected = []

    for line in p.read_text(encoding="utf-8").splitlines():
        parts = line.strip().split()
        if not parts:
            continue

        tag = parts[0]
        if tag == "MM":
            mm = float(parts[1]) # For division we need to make them float
        elif tag == "PENALTY":
            penalty = int(float(parts[1]))
        elif tag == "WIFI":
            w = parts[1]
            load = float(parts[3])
            wifi_loads[w] = load
        elif tag == "ASSIGN":
            e, w = parts[1], parts[2]
            assigns[e] = w
        elif tag == "UNCONN":
            unconnected.append(parts[1])

    return mm, penalty, wifi_loads, assigns, unconnected


def main():
    print("=== Campus WiFi Load Optimizer UI ===")

    nE = ask_int("Number of entities: ", min_value=1)
    nW = ask_int("Number of WiFi points: ", min_value=1)

    penalty = ask_int("Penalty for unconnected (e.g., 1000): ", min_value=1)

    entities = []
    for i in range(1, nE + 1):
        print(f"\nEntity e{i}")
        entities.append({
            "name": f"e{i}",
            "x": ask_int("  x: "),
            "y": ask_int("  y: "),
            "z": ask_int("  z: "),
            "l": ask_int("  traffic length l (>0): ", min_value=1),
        })

    wifis = []
    for j in range(1, nW + 1):
        print(f"\nWiFi w{j}")
        wifis.append({
            "name": f"w{j}",
            "xw": ask_int("  xw: "),
            "yw": ask_int("  yw: "),
            "zw": ask_int("  zw: "),
            "s": ask_int("  speed s (>0): ", min_value=1),
            "c": ask_int("  capacity c (>=0): ", min_value=0),
            "r": ask_int("  radius r (>=0): ", min_value=0),
        })

    write_dat(entities, wifis, penalty)
    print(f"\nWrote {DATA}")

    run_solver()

    mm, pen, wifi_loads, assigns, unconnected = parse_output()

    print("\n==============================")
    print("Solution summary")
    print("==============================")
    print(f"Objective mm (max normalized load): {mm}")
    print(f"Unconnected penalty: {pen}")

    print("\nWiFi loads (normalized):")
    for w in sorted(wifi_loads):
        print(f"  {w}: {wifi_loads[w]}")

    print("\nAssignments:")
    for e in sorted(assigns):
        print(f"  {e} -> {assigns[e]}")

    print("\nUnconnected entities:")
    if unconnected:
        print("  " + ", ".join(sorted(unconnected)))
    else:
        print("  (none)")


if __name__ == "__main__":
    main()
