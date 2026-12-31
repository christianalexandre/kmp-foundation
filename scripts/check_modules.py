#!/usr/bin/env python3
"""Confere quem depende de quem (docs/guidelines/03_modulos_e_camadas.md)."""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
errors = []


def dependencies(build_file):
    """Pares (é de teste, ':modulo') declarados com projects.x.y ou project(":x:y")."""
    text = re.sub(r"//.*", "", build_file.read_text())
    test_block = re.search(r"commonTest\.dependencies \{.*?\n\s*\}", text, re.S)
    for match in re.finditer(r'\bprojects\.([\w.]+)|project\("(:[^"]+)"\)', text):
        name = match[2] or ":" + re.sub(r"([A-Z])", r"-\1", match[1]).lower().replace(".", ":")
        in_test = bool(test_block) and test_block.start() <= match.start() < test_block.end()
        yield in_test, name


for build_file in sorted([*ROOT.glob("core/**/build.gradle.kts"), *ROOT.glob("feature/**/build.gradle.kts")]):
    module = ":" + ":".join(build_file.parent.relative_to(ROOT).parts)
    for in_test, target in dependencies(build_file):
        if target.startswith(":feature:"):
            errors.append(f"{module} depende de {target}: ninguém além do :shared conhece feature")
        if target in (":shared", ":androidApp"):
            errors.append(f"{module} depende de {target}: a seta é ao contrário")
        if target == ":core:testing" and not in_test:
            errors.append(f"{module}: :core:testing só entra em commonTest")
        if module.startswith(":core:ui:") and not target.startswith(":core:ui:"):
            errors.append(f"{module} depende de {target}: core:ui é só tela")

# Camadas: o que cada pasta da feature não pode importar.
FORBIDDEN = {
    "domain": r"\.(data|presentation|ui|di)\.|^androidx\.|\.core\.(nativebridge|ui)\.",
    "data": r"\.feature\.\w+\.(presentation|ui|di)\.|^androidx\.compose\.",
    "presentation": r"\.feature\.\w+\.(data|ui|di)\.|^androidx\.compose\.",
    "ui": r"\.feature\.\w+\.(data|di)\.",
}
for path in sorted(ROOT.glob("feature/**/src/*Main/**/*.kt")):
    layer = path.parent.name
    for name in re.findall(r"^import (\S+)", path.read_text(), re.M):
        if layer in FORBIDDEN and re.search(FORBIDDEN[layer], name):
            errors.append(f"{path.relative_to(ROOT)}: {layer}/ não importa {name}")

print("\n".join(errors) or "Dependências entre módulos e camadas em ordem.")
sys.exit(bool(errors))
