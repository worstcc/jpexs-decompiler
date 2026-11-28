#!/usr/bin/env python3
"""Compute the worstcc build version and write version.properties."""

import datetime
import re
import shlex
import subprocess
import sys
from pathlib import Path

UPSTREAM_REPO = "https://github.com/jindrapetrik/jpexs-decompiler.git"
ROOT = Path(__file__).resolve().parent.parent
VERSION_FILE = ROOT / "version.properties"


def git(*args, check=True):
    result = subprocess.run(
        ["git", *args], cwd=ROOT, text=True, capture_output=True
    )
    if check and result.returncode != 0:
        raise RuntimeError(result.stderr.strip() or f"git {' '.join(args)} failed")
    return result


def git_output(*args):
    return git(*args).stdout.strip()


def latest_upstream_nightly():
    result = git(
        "ls-remote", "--tags", "--refs", UPSTREAM_REPO, "nightly*", check=False
    )
    names = []
    if result.returncode == 0:
        for line in result.stdout.splitlines():
            ref = line.split("\t")[-1]
            name = ref.rsplit("/", 1)[-1]
            if re.fullmatch(r"nightly\d+", name):
                names.append(name)

    if not names:
        local = git("tag", "-l", "nightly*", check=False)
        names = [n for n in local.stdout.split() if re.fullmatch(r"nightly\d+", n)]

    if not names:
        raise RuntimeError("No upstream nightly tag found")

    return max(names, key=lambda n: int(n[len("nightly"):]))


def base_version(nightly_tag):
    try:
        changelog = git_output("show", f"{nightly_tag}:CHANGELOG.md")
    except RuntimeError:
        ref = f"refs/tags/upstream-{nightly_tag}"
        git(
            "fetch",
            "--no-tags",
            "--depth=1",
            UPSTREAM_REPO,
            f"refs/tags/{nightly_tag}:{ref}",
        )
        changelog = git_output("show", f"{ref}:CHANGELOG.md")

    match = re.search(r"^## \[(\d+\.\d+\.\d+)\]", changelog, re.MULTILINE)
    if not match:
        raise RuntimeError(f"Cannot read base version from {nightly_tag}")
    return match.group(1)


def worstcc_numbers():
    git("fetch", "--tags", "--force", "origin", check=False)
    tags = git_output("tag", "-l", "worstcc*").split()
    numbers = [
        int(tag[len("worstcc"):])
        for tag in tags
        if re.fullmatch(r"worstcc\d+", tag)
    ]
    if not numbers:
        return 1, ""
    previous = max(numbers)
    return previous + 1, f"worstcc{previous}"


def main():
    nightly_tag = latest_upstream_nightly()
    nightly_number = int(nightly_tag.replace("nightly", ""))
    base = base_version(nightly_tag)
    major, minor, release = (int(part) for part in base.split("."))
    worstcc_number, previous_tag = worstcc_numbers()

    now = datetime.datetime.now().astimezone()
    VERSION_FILE.write_text(
        "#DO NOT MODIFY - it is updated automatically with the build script\n"
        f"#{now.strftime('%a, %d %b %Y %H:%M:%S %z')}\n\n"
        f"major={major}\n"
        f"minor={minor}\n"
        f"release={release}\n"
        f"build={nightly_number}\n"
        "debug=true\n",
        encoding="utf-8",
    )

    values = {
        "BASE_VERSION": base,
        "UPSTREAM_NIGHTLY": nightly_tag,
        "UPSTREAM_NIGHTLY_NUMBER": str(nightly_number),
        "WORSTCC_NUMBER": str(worstcc_number),
        "PREVIOUS_TAG": previous_tag,
        "RELEASE_TAG": f"worstcc{worstcc_number}",
        "RELEASE_TITLE": (
            f"JPEXS Free Flash Decompiler {base} nightly build "
            f"{nightly_number} (worstcc {worstcc_number})"
        ),
        "RELEASE_ASSET": (
            f"ffdec_{base}_nightly{nightly_number}_worstcc{worstcc_number}.zip"
        ),
    }
    for key, value in values.items():
        print(f"{key}={shlex.quote(value)}")


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"error: {exc}", file=sys.stderr)
        sys.exit(1)
