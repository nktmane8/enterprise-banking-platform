#!/usr/bin/env python3
"""Validate the Academy registry and complete skills-matrix crosswalk.

Uses only Python's standard library. Run from any working directory:
    python scripts/academy/validate_academy_registry.py
"""
from __future__ import annotations

import csv
import re
import sys
from collections import defaultdict
from pathlib import Path
from urllib.parse import unquote, urlparse

ROOT = Path(__file__).resolve().parents[2]
MATRIX = ROOT / "docs/TECHNICAL_SKILLS_MATRIX.md"
REGISTRY = ROOT / "learning-academy/LESSON_REGISTRY.md"
CROSSWALK = ROOT / "learning-academy/SKILLS_MATRIX_CROSSWALK.csv"
ID_PATTERN = re.compile(r"\b[A-Z][A-Z0-9]*(?:-[A-Z0-9]+)+\b")
LINK_PATTERN = re.compile(r"\[[^\]]+\]\(([^)]+)\)")


def markdown_cells(line: str) -> list[str]:
    return [cell.strip() for cell in line.strip().strip("|").split("|")]


def matrix_topics() -> list[str]:
    topics: list[str] = []
    for line in MATRIX.read_text(encoding="utf-8").splitlines():
        if not line.startswith("|") or "---" in line:
            continue
        cells = markdown_cells(line)
        if len(cells) >= 5 and cells[0].lower() != "topic":
            topics.append(cells[0])
    return topics


def registry_catalog() -> tuple[dict[str, str], dict[str, set[str]], dict[str, str]]:
    content = REGISTRY.read_text(encoding="utf-8")
    paths: dict[str, str] = {}
    graph: dict[str, set[str]] = defaultdict(set)
    aliases: dict[str, str] = {}

    for line in content.splitlines():
        if not line.startswith("|") or "---" in line:
            continue
        cells = markdown_cells(line)
        if len(cells) < 5 or not cells[0].startswith("`"):
            continue
        identifier = cells[0].strip("`")
        if not ID_PATTERN.fullmatch(identifier):
            continue
        if identifier.startswith("GAP-"):
            # Gap records live in the registry itself; the prerequisites are column 3.
            prereq_cell = cells[2] if len(cells) > 2 else ""
            paths[identifier] = "learning-academy/LESSON_REGISTRY.md"
            graph[identifier].update(ID_PATTERN.findall(prereq_cell))
            continue
        if len(cells) >= 6:
            link = LINK_PATTERN.search(cells[3])
            if link:
                target = link.group(1).split("#", 1)[0].split("?", 1)[0]
                if target and not target.startswith(("http://", "https://", "mailto:")):
                    resolved = (REGISTRY.parent / target).resolve()
                    try:
                        paths[identifier] = resolved.relative_to(ROOT).as_posix()
                    except ValueError:
                        paths[identifier] = target
            graph[identifier].update(ID_PATTERN.findall(cells[2]))

    alias_section = content.split("## Canonical aliases", 1)
    if len(alias_section) == 2:
        for line in alias_section[1].splitlines():
            if not line.startswith("|") or "---" in line:
                continue
            cells = markdown_cells(line)
            if len(cells) >= 3 and cells[0].startswith("`") and cells[1].startswith("`"):
                aliases[cells[0].strip("`")] = cells[1].strip("`")
    return paths, graph, aliases



def validate_registry_concepts(aliases: dict[str, str], errors: list[str]) -> None:
    """Reject duplicate canonical lesson titles unless explicitly aliased."""
    titles: dict[str, list[str]] = defaultdict(list)
    statuses: dict[str, str] = {}
    for line in REGISTRY.read_text(encoding="utf-8").splitlines():
        if not line.startswith("|") or "---" in line:
            continue
        cells = markdown_cells(line)
        if len(cells) < 6 or not cells[0].startswith("`"):
            continue
        identifier = cells[0].strip("`")
        if not ID_PATTERN.fullmatch(identifier) or identifier.startswith("GAP-"):
            continue
        normalized = re.sub(r"[^a-z0-9]+", " ", cells[1].lower()).strip()
        titles[normalized].append(identifier)
        statuses[identifier] = cells[4]
    for normalized, identifiers in titles.items():
        if len(identifiers) > 1:
            approved = all(
                identifier in aliases
                or identifier in aliases.values()
                for identifier in identifiers
            )
            if not approved:
                errors.append(
                    f"Duplicate canonical lesson concept without explicit alias: "
                    f"{normalized} -> {sorted(identifiers)}"
                )
    for alias, canonical in aliases.items():
        if "alias" not in statuses.get(alias, "").lower():
            errors.append(f"Alias registry row is not marked Alias: {alias}")
        if alias == canonical:
            errors.append(f"Alias points to itself: {alias}")

def validate_acyclic(graph: dict[str, set[str]], known: set[str], errors: list[str]) -> None:
    for node, dependencies in graph.items():
        for dependency in dependencies:
            if dependency not in known:
                errors.append(f"Unknown prerequisite {dependency} referenced by {node}")

    visiting: set[str] = set()
    visited: set[str] = set()

    def visit(node: str, trail: list[str]) -> None:
        if node in visiting:
            errors.append("Prerequisite cycle: " + " -> ".join(trail + [node]))
            return
        if node in visited:
            return
        visiting.add(node)
        for dependency in graph.get(node, set()):
            if dependency in known:
                visit(dependency, trail + [node])
        visiting.remove(node)
        visited.add(node)

    for node in known:
        visit(node, [])




def validate_gap_ownership(errors: list[str]) -> None:
    content = REGISTRY.read_text(encoding="utf-8")
    section_start = content.find("## Explicit canonical-lesson gaps")
    section_end = content.find("The curriculum has entries for many of these areas", section_start)
    if section_start < 0 or section_end < 0:
        errors.append("Explicit canonical-lesson gap section is missing.")
        return
    section = content[section_start:section_end]
    for line in section.splitlines():
        if not line.startswith("| `GAP-"):
            continue
        cells = markdown_cells(line)
        identifier = cells[0].strip("`")
        if len(cells) < 6:
            errors.append(f"Gap {identifier} is missing the owner column.")
            continue
        if cells[4] != "Academy curriculum":
            errors.append(f"Gap {identifier} has no explicit Academy curriculum owner.")
        if not cells[3].strip():
            errors.append(f"Gap {identifier} has no next action.")


def validate_local_markdown_links(errors: list[str]) -> None:
    """Validate relative links in the Academy indexes and evidence artifacts."""
    files = [
        ROOT / "docs/TECHNICAL_SKILLS_MATRIX.md",
        ROOT / "learning-academy/LESSON_REGISTRY.md",
        ROOT / "learning-academy/CONCEPT_DEPENDENCY_MAP.md",
        ROOT / "learning-academy/curriculum/OVERPACKED_PLACEHOLDER_REVIEW.md",
        ROOT / "learning-academy/REFERENCES_AND_VERSION_BASELINE.md",
        ROOT / "learning-academy/IMPLEMENTATION_EVIDENCE_MAP.md",
    ]
    # Every track index participates in the same canonical navigation contract.
    files.extend((ROOT / "learning-academy").rglob("README.md"))
    files.extend([
        ROOT / "learning-academy/curriculum/spring-ecosystem/lesson-05-spring-ai.md",
    ])
    for source in files:
        if not source.is_file():
            errors.append(f"Link-check source file missing: {source.relative_to(ROOT)}")
            continue
        for target_text in LINK_PATTERN.findall(source.read_text(encoding="utf-8")):
            target_text = target_text.strip()
            if target_text.startswith("<") and target_text.endswith(">"):
                target_text = target_text[1:-1]
            parsed = urlparse(target_text)
            if parsed.scheme or parsed.netloc or not parsed.path:
                continue
            target_path = unquote(parsed.path)
            resolved = (source.parent / target_path).resolve()
            if not resolved.exists():
                errors.append(
                    f"Broken local link in {source.relative_to(ROOT)}: {target_text}"
                )

def main() -> int:
    errors: list[str] = []
    topics = matrix_topics()
    registry_paths, graph, aliases = registry_catalog()
    known = set(registry_paths)

    if not MATRIX.is_file() or not REGISTRY.is_file() or not CROSSWALK.is_file():
        print("ERROR: Required Academy input file is missing.")
        return 2

    if len(topics) != 149:
        errors.append(f"Expected 149 skills-matrix topic rows; found {len(topics)}")

    crosswalk_rows: list[dict[str, str]] = []
    with CROSSWALK.open(encoding="utf-8", newline="") as handle:
        reader = csv.DictReader(handle)
        required = {
            "matrix_row", "topic", "learning_status", "application_status",
            "operations_status", "canonical_id", "canonical_path",
            "mapping_kind", "coverage_note", "matrix_evidence",
        }
        if not required.issubset(set(reader.fieldnames or [])):
            errors.append("Crosswalk is missing required columns.")
        crosswalk_rows = list(reader)

    if len(crosswalk_rows) != len(topics):
        errors.append(f"Crosswalk rows {len(crosswalk_rows)} != matrix topics {len(topics)}")

    seen_rows: set[int] = set()
    seen_topics: set[str] = set()
    mappings: dict[str, list[dict[str, str]]] = defaultdict(list)

    for item in crosswalk_rows:
        try:
            row_number = int(item["matrix_row"])
        except (ValueError, KeyError):
            errors.append(f"Invalid matrix_row value: {item.get('matrix_row')}")
            continue
        if row_number < 1 or row_number > len(topics):
            errors.append(f"Out-of-range matrix row: {row_number}")
            continue
        if row_number in seen_rows:
            errors.append(f"Duplicate crosswalk matrix_row: {row_number}")
        seen_rows.add(row_number)
        if item["topic"] != topics[row_number - 1]:
            errors.append(f"Topic mismatch at matrix row {row_number}: {item['topic']!r}")
        if item["topic"] in seen_topics:
            errors.append(f"Duplicate skills-matrix topic text: {item['topic']}")
        seen_topics.add(item["topic"])

        identifier = item["canonical_id"]
        if identifier not in known:
            errors.append(f"Matrix row {row_number} references unknown registry ID {identifier}")
            continue
        expected_path = registry_paths[identifier]
        if item["canonical_path"] != expected_path:
            errors.append(
                f"Path mismatch for row {row_number} / {identifier}: "
                f"{item['canonical_path']} != {expected_path}"
            )
        target = ROOT / item["canonical_path"]
        if not target.exists():
            errors.append(f"Missing canonical path for row {row_number}: {item['canonical_path']}")
        if not item["coverage_note"].strip():
            errors.append(f"Missing coverage rationale for matrix row {row_number}")
        if item["mapping_kind"] == "gap":
            if "Owner: Academy curriculum" not in item["coverage_note"]:
                errors.append(f"Gap mapping at row {row_number} has no owner")
            if "Next action:" not in item["coverage_note"]:
                errors.append(f"Gap mapping at row {row_number} has no next action")
        mappings[identifier].append(item)

    missing_rows = set(range(1, len(topics) + 1)) - seen_rows
    if missing_rows:
        errors.append(f"Unmapped skills-matrix rows: {sorted(missing_rows)}")

    allowed_shared = {"subtopic", "cross-cutting", "alias", "gap"}
    for identifier, items in mappings.items():
        if len(items) > 1:
            kinds = {item["mapping_kind"] for item in items}
            if not kinds.issubset(allowed_shared):
                errors.append(f"Shared ID {identifier} lacks explicit subtopic/alias classification: {sorted(kinds)}")
            if any(not item["coverage_note"].strip() for item in items):
                errors.append(f"Shared ID {identifier} has an undocumented mapping")

    for alias, canonical in aliases.items():
        if alias not in known:
            errors.append(f"Alias ID does not exist: {alias}")
        if canonical not in known:
            errors.append(f"Alias target does not exist: {canonical}")
        if alias == canonical:
            errors.append(f"Alias points to itself: {alias}")

    validate_acyclic(graph, known, errors)
    validate_registry_concepts(aliases, errors)
    validate_gap_ownership(errors)
    validate_local_markdown_links(errors)

    # Registry lesson paths must all resolve, not only the paths used by the matrix.
    for identifier, relative_path in registry_paths.items():
        if not (ROOT / relative_path).exists():
            errors.append(f"Registry path missing for {identifier}: {relative_path}")

    if errors:
        print(f"ACADEMY VALIDATION FAILED: {len(errors)} error(s)")
        for error in errors:
            print(f"- {error}")
        return 1

    gap_count = sum(1 for item in crosswalk_rows if item["mapping_kind"] == "gap")
    print("ACADEMY VALIDATION PASSED")
    print(f"- skills-matrix topics: {len(topics)}")
    print(f"- crosswalk rows: {len(crosswalk_rows)}")
    print(f"- canonical registry IDs: {len(known)}")
    print(f"- explicit gap mappings in crosswalk: {gap_count}")
    print("- every gap has an owner, rationale and next action")
    print(f"- aliases: {len(aliases)}")
    print("- duplicate canonical concepts: none without an explicit alias")
    print("- prerequisites: all references resolve; graph is acyclic")
    print("- registry and crosswalk canonical paths: all resolve")
    print("- Academy local Markdown links: all resolve")
    return 0


if __name__ == "__main__":
    sys.exit(main())
