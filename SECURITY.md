# Security and deployment boundaries

This is a personal engineering demonstration using synthetic data. The included credentials are development fixtures, not production secrets. All published Compose ports bind to loopback. Do not expose these services to public networks. Rotate any accidentally exposed real credentials immediately; deleting a file does not remove it from history.

The local Kafka stack uses plaintext listeners, demo database credentials, unauthenticated JMX and local Grafana access. Production requires TLS/SASL, ACLs, secret providers and restricted monitoring endpoints.

Report suspected vulnerabilities privately to the repository owner. Avoid sharing customer logs, secrets or proprietary data in public issues.
