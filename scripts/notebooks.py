"""Runs the notebooks of notebooks/ and compares their outputs with the saved ones (or saves them).

    python scripts/notebooks.py check  [NOTEBOOK ...]   # CI: .github/workflows/notebooks.yml
    python scripts/notebooks.py update [NOTEBOOK ...]   # after a change: run, save the outputs, commit

Without names: every notebooks/*.ipynb. The kernel is the Python that runs this script, with
notebooks/requirements.txt installed (th-tool from PyPI). The cells run in notebooks/.

Checked:
- the first cell has the "Open in Colab" badge of this very file, the last cell is the footer about th-tool and
  core-utils (the same text in every notebook of a language);
- every cell runs without an error;
- the outputs of every code cell are the saved ones, byte for byte (text, SVG, audio), without execution counts and
  metadata. A cell tagged ``unchecked`` (the version of th-tool) runs, but its output is not compared.
"""

import copy
import difflib
import pathlib
import sys

import nbformat
from nbclient import NotebookClient

ROOT = pathlib.Path(__file__).resolve().parent.parent
COLAB = "https://colab.research.google.com/github/krm-demo/krm-demo-org-site/blob/main/notebooks/"
FOOTER = {
    "en": "**Every picture and formula in this notebook is drawn by",
    "ru": "**Все рисунки и формулы этого ноутбука нарисовал",
}
HINT = "an intended change? save the new outputs: python scripts/notebooks.py update <notebook>"


def structure(path: pathlib.Path, nb: nbformat.NotebookNode) -> list:
    problems = []
    lang = path.name.split(".")[-2]
    if lang not in FOOTER:
        return [f"the name is not <id>.<lang>.ipynb with a language of {sorted(FOOTER)}"]
    first, last = nb.cells[0], nb.cells[-1]
    if first.cell_type != "markdown" or COLAB + path.name + ")" not in first.source:
        problems.append(f"the first cell has no Colab badge for {COLAB + path.name}")
    if last.cell_type != "markdown" or FOOTER[lang] not in last.source or "core-utils" not in last.source:
        problems.append("the last cell is not the footer about th-tool and core-utils")
    return problems


def execute(path: pathlib.Path) -> nbformat.NotebookNode:
    nb = nbformat.read(path, as_version=4)
    NotebookClient(nb, timeout=600, kernel_name="python3",
                   resources={"metadata": {"path": str(path.parent)}}).execute()
    return nb


def joined(items: list) -> list:
    """The outputs with neighbouring pieces of one stream as one: a slow cell may send its text in several pieces."""
    result = []
    for item in copy.deepcopy(list(items)):
        last = result[-1] if result else None
        if last and item.output_type == last.output_type == "stream" and item.name == last.name:
            last.text += item.text
        else:
            result.append(item)
    return result


def clean(nb: nbformat.NotebookNode) -> nbformat.NotebookNode:
    """The notebook as it is saved: no local metadata, execution counts 1, 2, 3 ... (as after Run all)."""
    nb = copy.deepcopy(nb)
    nb.metadata = nbformat.from_dict({"kernelspec": {"name": "python3", "display_name": "Python 3",
                                                     "language": "python"}})
    count = 0
    for cell in nb.cells:
        tags = cell.metadata.get("tags")
        cell.metadata = nbformat.from_dict({"tags": tags} if tags else {})
        if cell.cell_type == "code":
            count += 1
            cell.execution_count = count
            cell.outputs = joined(cell.outputs)
            for output in cell.outputs:
                if "execution_count" in output:
                    output.execution_count = count
                if "metadata" in output:
                    output.metadata = nbformat.from_dict({})
    return nb


def outputs(cell) -> list:
    return [{k: v for k, v in o.items() if k not in ("execution_count", "metadata")} for o in joined(cell.outputs)]


def as_text(items: list) -> list:
    lines = []
    for item in items:
        for key, value in sorted(item.items()):
            if isinstance(value, dict):
                for mime, data in sorted(value.items()):
                    text = "".join(data) if isinstance(data, list) else str(data)
                    lines += [f"{key} {mime}:"] + text.splitlines()
            else:
                text = "".join(value) if isinstance(value, list) else str(value)
                lines += [f"{key}:"] + text.splitlines()
    return lines


def check(path: pathlib.Path) -> int:
    saved = nbformat.read(path, as_version=4)
    problems = structure(path, saved)
    for p in problems:
        print(f"{path.name}: {p}", file=sys.stderr)
    ran = clean(execute(path))
    if len(saved.cells) != len(ran.cells):
        print(f"{path.name}: {len(saved.cells)} cells saved, {len(ran.cells)} ran", file=sys.stderr)
        return 1
    failed = 0
    code = 0
    for old, new in zip(saved.cells, ran.cells):
        if new.cell_type != "code":
            continue
        code += 1
        if "unchecked" in new.metadata.get("tags", []):
            continue
        if outputs(old) != outputs(new):
            failed += 1
            diff = difflib.unified_diff(as_text(outputs(old)), as_text(outputs(new)), "saved", "now", n=1, lineterm="")
            print(f"{path.name}: code cell {code} printed something else:", file=sys.stderr)
            for line in list(diff)[:30]:
                print("    " + line[:160], file=sys.stderr)
    if failed:
        print(f"{path.name}: {failed} cell(s) differ; {HINT}", file=sys.stderr)
    if failed or problems:
        return 1
    print(f"{path.name}: {code} code cells, the outputs are the saved ones")
    return 0


def update(path: pathlib.Path) -> int:
    nb = clean(execute(path))
    nbformat.write(nb, path)
    problems = structure(path, nb)
    for p in problems:
        print(f"{path.name}: {p}", file=sys.stderr)
    print(f"{path.name}: outputs saved")
    return 1 if problems else 0


if __name__ == "__main__":
    if len(sys.argv) < 2 or sys.argv[1] not in ("check", "update"):
        sys.exit("usage: notebooks.py check|update [NOTEBOOK ...]")
    paths = [pathlib.Path(p).resolve() for p in sys.argv[2:]] or sorted((ROOT / "notebooks").glob("*.ipynb"))
    if not paths:
        sys.exit("no notebooks in notebooks/")
    run = {"check": check, "update": update}[sys.argv[1]]
    sys.exit(max(run(p) for p in paths))
