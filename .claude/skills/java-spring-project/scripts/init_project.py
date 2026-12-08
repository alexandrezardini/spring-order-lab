#!/usr/bin/env python3
"""Materialize the bundled, pinned Petclinic source without running its code."""

import argparse
import hashlib
import json
import shutil
import sys
import tarfile
import tempfile
from pathlib import Path, PurePosixPath

COMMIT = "1a87d2987d2cb7bd4247859db286b068cad1c40c"
ARCHIVE_SHA256 = "555806fb4b8b571f7e821b890af1dd479e40254ff861cfc3adfda8bc2670f688"
REPOSITORY = "https://github.com/spring-projects/spring-petclinic"
SKILL_ROOT = Path(__file__).resolve().parents[1]
OMIT = {
    "both": (),
    "maven": (
        "build.gradle", "settings.gradle", "gradle.properties", "gradlew",
        "gradlew.bat", "gradle", ".github/workflows/gradle-build.yml",
    ),
    "gradle": (
        "pom.xml", "mvnw", "mvnw.cmd", ".mvn",
        ".github/workflows/maven-build.yml",
    ),
}


def extract_source(archive, target):
    """Extract regular files and directories; reject links and unsafe names."""
    with tarfile.open(archive, "r:gz") as bundle:
        members = bundle.getmembers()
        seen = set()
        for member in members:
            path = PurePosixPath(member.name)
            if (
                path.is_absolute() or ".." in path.parts or not path.parts
                or "\\" in member.name or path.parts[0] == ".git"
                or path in seen or not (member.isfile() or member.isdir())
            ):
                raise ValueError("Unsafe or duplicate archive member: " + member.name)
            seen.add(path)
        for member in members:
            output = target.joinpath(*PurePosixPath(member.name).parts)
            if member.isdir():
                output.mkdir(parents=True, exist_ok=True)
                continue
            output.parent.mkdir(parents=True, exist_ok=True)
            content = bundle.extractfile(member)
            if content is None:
                raise ValueError("Missing archive file: " + member.name)
            with content, output.open("xb") as destination:
                shutil.copyfileobj(content, destination)
            output.chmod(0o755 if member.mode & 0o111 else 0o644)


def initialize(destination, build):
    archive = SKILL_ROOT / "assets" / "spring-petclinic.tar.gz"
    if hashlib.sha256(archive.read_bytes()).hexdigest() != ARCHIVE_SHA256:
        raise ValueError("Bundled baseline integrity check failed; no files extracted")
    destination = Path(destination).expanduser().absolute()
    if destination.exists() or destination.is_symlink():
        raise ValueError("Destination must not exist: " + str(destination))
    destination.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix=".petclinic-stage-", dir=destination.parent) as temporary:
        staged = Path(temporary) / "project"
        staged.mkdir()
        extract_source(archive, staged)
        removed = []
        for relative in OMIT[build]:
            path = staged / relative
            if path.is_dir():
                shutil.rmtree(path)
            else:
                path.unlink()
            removed.append(relative)
        record = {
            "repository": REPOSITORY,
            "commit": COMMIT,
            "archive_sha256": ARCHIVE_SHA256,
            "build": build,
            "removed_paths": removed,
            "adaptation": "Single-build selection; update copied documentation" if removed else None,
        }
        (staged / ".petclinic-baseline.json").write_text(
            json.dumps(record, indent=2) + "\n", encoding="utf-8"
        )
        # Reserve the destination without replacing a concurrently created directory.
        destination.mkdir()
        for child in staged.iterdir():
            child.rename(destination / child.name)
    return destination


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--destination", required=True, help="New project directory (must not exist)")
    parser.add_argument("--build", choices=tuple(OMIT), default="both")
    arguments = parser.parse_args()
    try:
        result = initialize(arguments.destination, arguments.build)
    except (OSError, ValueError, tarfile.TarError) as error:
        print("Project creation failed: " + str(error), file=sys.stderr)
        return 1
    print("Created source scaffold at " + str(result))
    print("Baseline commit: " + COMMIT + "; build: " + arguments.build)
    print("Dependencies, compilation, tests and identity adaptation have not run.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
