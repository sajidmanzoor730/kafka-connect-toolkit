# Import and verification checklist

Original: https://github.com/sajuu730/kafka-connect-toolkit

Imported main commit: `809e91f93274ef85352592590b0296fb7e12d908`

Imported tree: `6490d95850a1f3bddb31406ccdb6c58870d3c1ba`

The main commit and tree matched the source before migration-specific changes. This preserves the reachable main history and all tracked files. Repository settings and prior Actions logs do not migrate.

## Run checks

- Java 17: `mvn --batch-mode --no-transfer-progress verify` with Docker available for Testcontainers.
- Build connector plugins, start Compose, then `bash scripts/e2e-smoke.sh` to verify delivery, DLQ, rebalances, recovery and monitoring.

Check this repository's Actions page for actual outcomes. Do not treat a copied badge or original run as verification of the imported repository. The local demo does not establish production readiness. A complete history secret audit is not claimed.

## Cleanup

Use `docker compose down` after the demo. Add `-v` only if disposable local data may be deleted.
