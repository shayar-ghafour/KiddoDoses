#!/usr/bin/env python3
"""Build (or verify) the remote dataset manifest for GitHub-raw hosting.

The app's DatasetManifest requires exactly these fields (plan §7.2):
    datasetVersion, sha256, url, size, minAppSchema, changelog
A manifest missing sha256/url/size is rejected with "bad manifest" and the
working dataset is kept — that is the hash-pinning guarantee, not a bug.

Usage:
    # stage files for upload to the host repo (KiddoDoses, remote/ dir):
    python3 tools/make_manifest.py --base-url \\
        https://raw.githubusercontent.com/shayar-ghafour/KiddoDoses/master/remote

    # verify an existing manifest against its drugs.json:
    python3 tools/make_manifest.py --check remote/manifest.json

Outputs (default --out-dir remote/):
    remote/drugs.json     byte-identical copy of the bundled dataset
    remote/manifest.json  pinned manifest pointing at <base-url>/drugs.json
Upload both to the host repo; the app fetches the manifest URL baked in
as DEFAULT_MANIFEST_URL in RemoteUpdate.kt.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
BUNDLED = REPO_ROOT / "shared/src/commonMain/composeResources/files/drugs.json"
DEFAULT_BASE_URL = "https://raw.githubusercontent.com/shayar-ghafour/KiddoDoses/master/remote"
APP_SCHEMA = 1


def build_manifest(
    drugs_path: Path = BUNDLED,
    base_url: str = DEFAULT_BASE_URL,
    out_dir: Path | None = None,
    dataset_version: str | None = None,
    changelog: str = "",
    min_app_schema: int = APP_SCHEMA,
) -> dict:
    raw = drugs_path.read_bytes()
    dataset = json.loads(raw.decode("utf-8"))
    version = dataset_version or dataset["datasetVersion"]
    manifest = {
        "datasetVersion": version,
        "sha256": hashlib.sha256(raw).hexdigest(),
        "url": f"{base_url.rstrip('/')}/drugs.json",
        "size": len(raw),
        "minAppSchema": min_app_schema,
        "changelog": changelog,
    }
    if out_dir is not None:
        out_dir.mkdir(parents=True, exist_ok=True)
        (out_dir / "drugs.json").write_bytes(raw)
        (out_dir / "manifest.json").write_text(
            json.dumps(manifest, indent=2, ensure_ascii=False) + "\n")
        print(f"wrote {out_dir / 'drugs.json'} ({len(raw)} bytes)")
        print(f"wrote {out_dir / 'manifest.json'}")
    return manifest


def check_manifest(manifest_path: Path) -> int:
    manifest = json.loads(manifest_path.read_text())
    for field in ("datasetVersion", "sha256", "url", "size"):
        if field not in manifest:
            print(f"ERROR: manifest missing required field: {field}", file=sys.stderr)
            return 1
    drugs_path = manifest_path.parent / "drugs.json"
    if not drugs_path.exists():
        print(f"ERROR: {drugs_path} not found next to manifest", file=sys.stderr)
        return 1
    raw = drugs_path.read_bytes()
    actual_sha = hashlib.sha256(raw).hexdigest()
    if actual_sha.lower() != str(manifest["sha256"]).lower():
        print("ERROR: sha256 mismatch — manifest is stale, regenerate it", file=sys.stderr)
        return 1
    if len(raw) != int(manifest["size"]):
        print("ERROR: size mismatch — manifest is stale, regenerate it", file=sys.stderr)
        return 1
    print(f"OK: {manifest_path} pins {drugs_path.name} "
          f"v{manifest['datasetVersion']} ({len(raw)} bytes)")
    return 0


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--base-url", default=DEFAULT_BASE_URL)
    ap.add_argument("--out-dir", type=Path, default=REPO_ROOT / "remote",
                    help="staging dir for drugs.json + manifest.json")
    ap.add_argument("--no-copy", action="store_true",
                    help="print manifest JSON without writing staging files")
    ap.add_argument("--dataset-version", default=None)
    ap.add_argument("--changelog", default="")
    ap.add_argument("--min-app-schema", type=int, default=APP_SCHEMA)
    ap.add_argument("--check", type=Path, default=None,
                    help="verify a manifest against its sibling drugs.json")
    args = ap.parse_args()

    if args.check is not None:
        return check_manifest(args.check)

    manifest = build_manifest(
        base_url=args.base_url,
        out_dir=None if args.no_copy else args.out_dir,
        dataset_version=args.dataset_version,
        changelog=args.changelog,
        min_app_schema=args.min_app_schema,
    )
    if args.no_copy:
        print(json.dumps(manifest, indent=2, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
