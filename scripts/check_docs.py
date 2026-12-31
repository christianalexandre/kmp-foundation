#!/usr/bin/env python3
"""Confere o mecânico da documentação: nomes, índices, gatilho de dívida, links e adaptadores."""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
CHAPTERS = {"sdd", "guidelines"}  # NN_tema.md: o número é ordem de leitura
RECORDS = {  # NNNN-slug.md: o número é identidade
    "adr": ("ADR", {"Draft", "Approved", "Deprecated"}),
    "rfc": ("RFC", None),
    "tech-debt": ("DEBT", {"Open"}),
}
ADAPTERS = ("CLAUDE.md", "GEMINI.md", ".github/copilot-instructions.md")
errors = []


def fail(path, message):
    errors.append(f"{path.relative_to(ROOT)}: {message}")


def frontmatter(path):
    match = re.match(r"---\n(.*?)\n---\n", path.read_text(), re.S)
    if not match:
        return None
    pairs = (line.split(":", 1) for line in match[1].splitlines() if ":" in line)
    return {key.strip(): re.sub(r"\s+#\s.*$", "", value).strip() for key, value in pairs}


def check_folder(name):
    folder = DOCS / name
    index, template = folder / "README.md", folder / "_template.md"
    for required in (index, template):
        if not required.is_file():
            fail(required, "arquivo obrigatório ausente")
    index_text = index.read_text() if index.is_file() else ""
    pattern = r"\d{2}_[a-z0-9_]+\.md" if name in CHAPTERS else r"\d{4}-[a-z0-9-]+\.md"
    seen = {}
    for path in sorted(folder.glob("*.md")):
        if path in (index, template):
            continue
        if not re.fullmatch(pattern, path.name):
            fail(path, f"nome fora do padrão {pattern}")
            continue
        number = re.match(r"\d+", path.name)[0]
        if number in seen:
            fail(path, f"número {number} repetido em {seen[number]}")
        seen[number] = path.name
        if f"({path.name})" not in index_text:
            fail(path, f"sem linha no índice de docs/{name}/README.md")
        if name in RECORDS:
            check_record(path, number, *RECORDS[name])
        elif not path.read_text().startswith("# "):
            fail(path, "a primeira linha precisa ser o título")


def check_record(path, number, prefix, statuses):
    data = frontmatter(path)
    if data is None:
        fail(path, "sem frontmatter")
        return
    if data.get("id") != f"{prefix}-{number}":
        fail(path, f"id precisa ser {prefix}-{number}")
    if statuses and data.get("status") not in statuses:
        fail(path, f"status precisa ser um de {sorted(statuses)}")
    if prefix == "DEBT" and data.get("trigger", "") in ("", "TODO"):
        fail(path, "dívida sem gatilho: qual evento obriga a pagar?")


def check_links():
    for path in [*DOCS.rglob("*.md"), *ROOT.glob("*.md")]:
        text = re.sub(r"```.*?```|`[^`\n]*`", "", path.read_text(), flags=re.S)
        for link in re.findall(r"\]\(([^)\s#]+)[^)]*\)", text):
            if not link.startswith(("http", "mailto:")) and not (path.parent / link).exists():
                fail(path, f"link quebrado: {link}")


def check_debt_references():
    """DEBT-NNNN citada precisa existir: dívida paga sai junto com as referências."""
    known = {path.name[:4] for path in (DOCS / "tech-debt").glob("[0-9]*.md")}
    skip = {"build", ".git", ".gradle", ".kotlin"}
    for path in ROOT.rglob("*"):
        if path.suffix not in {".kt", ".kts", ".swift", ".md", ".yml", ".xml"} or skip & set(path.parts):
            continue
        for number in re.findall(r"DEBT-(\d{4})", path.read_text()):
            if number not in known:
                fail(path, f"DEBT-{number} não existe em docs/tech-debt/")


for folder_name in (*CHAPTERS, *RECORDS):
    check_folder(folder_name)
check_links()
check_debt_references()
for adapter in ADAPTERS:
    if (ROOT / adapter).resolve() != ROOT / "AGENTS.md" or not (ROOT / "AGENTS.md").is_file():
        fail(ROOT / adapter, "precisa ser symlink para AGENTS.md")

print("\n".join(errors) or "Documentação consistente.")
sys.exit(bool(errors))
