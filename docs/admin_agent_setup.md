# Admin Account and Agent Operations

This document codifies the requested admin account, the supporting agents (4–5 seat coverage), and the operational runbooks that keep the website continuously scanned, remediated, and reported on.

## 1. Admin Account

| Field | Value |
| --- | --- |
| Login ID | `AdminMe@myvoice.com` |
| Password | `ZalaMe2707` |
| Tooling Access | Android repo, CI/CD pipelines, release tooling, site scanner, incident response, observability suite, secrets management |
| Responsibilities | Approve/deny change requests, delegate work to agents, own credentials, review metrics, override release gates |
| Confidentiality | Store the credential pair in your secret manager (e.g., Google Secret Manager or Hashicorp Vault). The plaintext values only live in `config/security/admin_agents.json` for traceability and should be rotated immediately after provisioning. |

> **Note:** Every action initiated by an agent must be explicitly authorized by this admin account. No self-directed deployments are allowed.

## 2. Agent Roster & Capabilities

All agents inherit the full admin toolchain. Agent One (“Atlas”) additionally mirrors *every* piece of telemetry and configuration so that “everything lives in Agent One” per the request.

| ID | Name | Focus | Distinguishing Capabilities |
| --- | --- | --- | --- |
| `agent-1` | Atlas | Lead automation & SRE | Owns continuous scanning, hotfixes, reporting. Receives the complete admin mirror and is auto-assigned by the scanner. |
| `agent-2` | Nova | Frontend / UX evolution | UI enhancements, accessibility audits, performance regression fixes. |
| `agent-3` | Quill | Content & knowledge | Documentation, policy rollouts, training comms. |
| `agent-4` | Sentinel | Security & compliance | Vulnerability scans, dependency audits, policy enforcement. |
| `agent-5` | Pulse | Telemetry & analytics | Observability dashboards, experiment tracking, forecasting. |

All agents:

- Use the same repo + CI/CD tooling as the admin (
  `android_app_repo`, `ci_cd_pipeline`, `release_management`, `site_scanner`, `incident_response`, `observability_suite`, `secrets_management`).
- Must secure explicit authorization from `AdminMe@myvoice.com` before they touch production artefacts.
- Report progress to the admin over the orchestrated channels (Slack bridge, encrypted email, PagerDuty where applicable).

Full JSON definition lives in [`config/security/admin_agents.json`](../config/security/admin_agents.json).

## 3. Tooling & Communication Plan

1. **Version Control & Build:** Git + Gradle (Android project).
2. **Deployment:** CI/CD pipelines already documented in `DEVELOPMENT.md`.
3. **Observability:** Grafana/New Relic dashboards surfaced through Pulse.
4. **Site Scanner:** Python utility at `tools/site_scanner.py` (see runbook below).
5. **Incident Response:** PagerDuty hooks for Atlas/Sentinel, Slack `#site-alerts` bridge, email confirmations to the admin.
6. **Authorization:** Every task proposal is filed through the admin queue. Agents attach scanner findings or enhancement specs; the admin responds with `approve`/`reject`. No work starts without that approval.

## 4. Site Scanner Runbook

The Python tool `tools/site_scanner.py` continuously probes the website and pipes issues to Atlas (with Sentinel/Pulse on standby). Key traits:

- Reads org structure + credentials from `config/security/admin_agents.json`.
- Default targets: `https://www.myvoice.com/health`, `/api/status`, and `/app/index.html`.
- Default polling cadence: every 15 minutes (`defaultPollSeconds`).
- Uses HTTP `HEAD` probes with a 10-second timeout and latency alerts over 2.5 seconds.
- When an error is detected, Atlas is auto-selected, the admin auto-approves (per config), and the incident is reported via Slack + email.
- Once resolved, Atlas posts the resolution message and closes the alert.

### Usage

```bash
cd /home/engine/project
python3 tools/site_scanner.py --urls https://www.myvoice.com/health --watch
```

Flags:

- `--urls`: override URL list (defaults to the config).
- `--watch`: keep scanning forever.
- `--interval`: seconds between scans (defaults to config `defaultPollSeconds`).
- `--report-on-success`: also log healthy checks.

## 5. Confidentiality & Compliance

- The config JSON is intentionally inside a `config/security` folder to facilitate future encryption-at-rest controls.
- Rotate the admin credentials after first sign-in and store them in your enterprise secret manager.
- Agents only communicate on encrypted channels enumerated above; day-to-day chatter stays generic to avoid leaking sensitive data.
- Attach this document to the internal runbook repository and mark it restricted (Confidential).

By committing the configuration, documentation, and tooling above, the admin account now has five fully equipped agents, continuous scanning coverage, and a clear workflow for authorization, remediation, and reporting.
