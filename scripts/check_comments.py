#!/usr/bin/env python3
"""Confere o limite de linhas por bloco de comentário (docs/guidelines/06_comentarios.md)."""
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LIMIT = 4
errors = []

for path in sorted([*ROOT.rglob("*.kt"), *ROOT.rglob("*.swift")]):
    if {"build", ".gradle", ".kotlin"} & set(path.relative_to(ROOT).parts):
        continue
    start = size = 0
    for number, line in enumerate([*path.read_text().splitlines(), ""], 1):
        if line.strip().startswith(("//", "/*", "*")):
            start, size = start or number, size + 1
            continue
        if size > LIMIT:
            errors.append(f"{path.relative_to(ROOT)}:{start}: bloco de {size} linhas (máximo {LIMIT})")
        start = size = 0

print("\n".join(errors) or "Comentários dentro do limite.")
sys.exit(bool(errors))
