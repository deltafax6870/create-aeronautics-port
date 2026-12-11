#!/usr/bin/env python3
"""Migrate legacy recipe ingredient shapes while retaining amounts, results and conditions."""
import json
from pathlib import Path


def ingredient(value):
    if isinstance(value, list):
        return [ingredient(element) for element in value]
    if not isinstance(value, dict):
        return value
    if set(value) == {"item"}:
        return value["item"]
    if set(value) == {"tag"}:
        return "#" + value["tag"]
    if value.get("type") in {"neoforge:tag", "neoforge:single"} and "amount" in value:
        source = "#" + value["tag"] if "tag" in value else value.get("fluid")
        if source is None:
            raise ValueError(f"Unsupported legacy fluid ingredient: {value}")
        return {"ingredient": source, "amount": value["amount"]}
    return visit(value)


def visit(value):
    if isinstance(value, list):
        return [visit(element) for element in value]
    if not isinstance(value, dict):
        return value
    result = {}
    for key, element in value.items():
        if key in {"ingredient", "ingredients"}:
            result[key] = ingredient(element)
        elif key == "key" and isinstance(element, dict):
            result[key] = {symbol: ingredient(entry) for symbol, entry in element.items()}
        else:
            result[key] = visit(element)
    return result


def main():
    workspace = Path(__file__).resolve().parents[2]
    changed = 0
    for module in ("simulated", "aeronautics", "offroad"):
        for kind in ("main", "generated"):
            root = workspace / module / "common" / "src" / kind / "resources" / "data"
            for path in root.rglob("*.json"):
                if "recipe" not in path.parts:
                    continue
                original = json.loads(path.read_text())
                converted = visit(original)
                if converted != original:
                    path.write_text(json.dumps(converted, indent=2) + "\n")
                    changed += 1
    print(f"Migrated recipe ingredient resources: {changed}")


if __name__ == "__main__":
    main()
