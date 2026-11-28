#!/usr/bin/env python3
"""Compute the worstcc build version, write version.properties and release notes."""

import datetime
import re
import shlex
import subprocess
import sys
from pathlib import Path

UPSTREAM_REPO = "https://github.com/jindrapetrik/jpexs-decompiler.git"
RELEASE_REPO = "worstcc/jpexs-decompiler"
ROOT = Path(__file__).resolve().parent.parent
VERSION_FILE = ROOT / "version.properties"

ICONS_URL = "https://github.com/jindrapetrik/jpexs-decompiler/wiki/images"

NOISE_COMMITS = re.compile(
    r"^(build test|move to github|merge|initial plan)\b", re.IGNORECASE
)
CONVENTIONAL_COMMIT = re.compile(
    r"^(feat|fix|perf)(\([^)]*\))?!?:\s*(.+)$", re.IGNORECASE
)
PLAIN_FEATURE = re.compile(
    r"^(add|support|integrate|implement|introduce|allow|create|improve|"
    r"transform|clone|re-order|cleanup|set|show|sort|merge)\b",
    re.IGNORECASE,
)
PLAIN_FIX = re.compile(r"^fix\b", re.IGNORECASE)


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


def change_category(subject):
    match = CONVENTIONAL_COMMIT.match(subject)
    if match:
        commit_type = match.group(1).lower()
        description = match.group(3).strip()
        if commit_type == "feat":
            return "Features", description
        if commit_type == "fix":
            return "Bug Fixes", description
        return "Performance Improvements", description

    if PLAIN_FIX.match(subject):
        return "Bug Fixes", subject
    if PLAIN_FEATURE.match(subject):
        return "Features", subject
    return "Changes", subject


def collect_changes(previous_tag):
    args = ["log", "--no-merges", "--author=worstcc", "--pretty=format:%s"]
    if previous_tag:
        args.append(f"{previous_tag}..HEAD")

    changes = {}
    subjects = []
    for subject in git_output(*args).splitlines():
        subject = subject.strip()
        if subject:
            subjects.append(subject)

    filtered = [s for s in subjects if not NOISE_COMMITS.match(s)]
    if not filtered:
        filtered = subjects

    for subject in filtered:
        category, description = change_category(subject)
        changes.setdefault(category, []).append(description)
    return changes


def release_notes(base, nightly_number, tag, asset, previous_tag):
    changes = collect_changes(previous_tag)
    lines = [
        f"Based on version {base} nightly {nightly_number}",
        "",
        "## Downloads:",
        "",
        "| Name | File | OS |",
        "|---|---|---|",
        (
            "| **ZIP (Windows, Linux, Mac OS)** | "
            "![ZIP (Windows, Linux, Mac OS)][zip_icon] "
            f"[{asset}] | "
            "![Works on Windows][windows_icon]"
            "![Works on Linux][linux_icon]"
            "![Works with macOS][macosx_icon] |"
        ),
        "",
        "## What's new:",
    ]

    if changes:
        for section in ("Features", "Bug Fixes", "Performance Improvements", "Changes"):
            if section not in changes:
                continue
            lines.extend(["", f"### {section}"])
            lines.extend(f"- {item}" for item in changes[section])
    else:
        lines.extend(["", "No notable changes yet"])

    lines.extend(
        [
            "",
            f"[zip_icon]: {ICONS_URL}/downloads/16/zip.png",
            f"[windows_icon]: {ICONS_URL}/os/24/windows.png",
            f"[linux_icon]: {ICONS_URL}/os/24/linux.png",
            f"[macosx_icon]: {ICONS_URL}/os/24/macosx.png",
            f"[{asset}]: https://github.com/{RELEASE_REPO}/releases/download/{tag}/{asset}",
        ]
    )
    return "\n".join(lines) + "\n"


def parse_args():
    notes_path = None
    worstcc_override = None
    args = sys.argv[1:]
    index = 0
    while index < len(args):
        if args[index] == "--notes" and index + 1 < len(args):
            notes_path = Path(args[index + 1])
            index += 2
        elif args[index] == "--worstcc" and index + 1 < len(args):
            worstcc_override = int(args[index + 1])
            index += 2
        else:
            print(
                "usage: worstcc_version.py [--notes PATH] [--worstcc NUMBER]",
                file=sys.stderr,
            )
            sys.exit(1)
    return notes_path, worstcc_override


def main():
    notes_path, worstcc_override = parse_args()
    nightly_tag = latest_upstream_nightly()
    nightly_number = int(nightly_tag.replace("nightly", ""))
    base = base_version(nightly_tag)
    major, minor, release = (int(part) for part in base.split("."))
    worstcc_number, previous_tag = worstcc_numbers()

    if worstcc_override is not None:
        worstcc_number = worstcc_override
        previous_tag = (
            f"worstcc{worstcc_number - 1}" if worstcc_number > 1 else ""
        )

    now = datetime.datetime.now().astimezone()
    VERSION_FILE.write_text(
        "#DO NOT MODIFY - it is updated automatically with the build script\n"
        f"#{now.strftime('%a, %d %b %Y %H:%M:%S %z')}\n\n"
        f"major={major}\n"
        f"minor={minor}\n"
        f"release={release}\n"
        f"build={nightly_number}\n"
        f"worstcc={worstcc_number}\n"
        "debug=true\n",
        encoding="utf-8",
    )

    tag = f"worstcc{worstcc_number}"
    asset = f"ffdec_{base}_nightly{nightly_number}_worstcc{worstcc_number}.zip"
    values = {
        "BASE_VERSION": base,
        "UPSTREAM_NIGHTLY": nightly_tag,
        "UPSTREAM_NIGHTLY_NUMBER": str(nightly_number),
        "WORSTCC_NUMBER": str(worstcc_number),
        "PREVIOUS_TAG": previous_tag,
        "RELEASE_TAG": tag,
        "RELEASE_TITLE": f"worstcc {worstcc_number}",
        "RELEASE_ASSET": asset,
    }

    if notes_path is not None:
        notes_path.write_text(
            release_notes(
                base, nightly_number, tag, asset, previous_tag
            ),
            encoding="utf-8",
        )

    for key, value in values.items():
        print(f"{key}={shlex.quote(value)}")


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"error: {exc}", file=sys.stderr)
        sys.exit(1)
