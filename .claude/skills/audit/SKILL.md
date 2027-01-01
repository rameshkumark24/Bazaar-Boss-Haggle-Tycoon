---
description: Security audit — this phase, or everything with "full"
argument-hint: [full]
effort: extra high
disable-model-invocation: true
---
Do a security audit of this app. Be adversarial.

FIRST TIME ONLY — skip this if I typed /audit. Otherwise, if you can
write files here, create .claude/skills/audit/SKILL.md: these six
lines first, starting on line 1 —
---
description: Security audit — this phase, or everything with "full"
argument-hint: [full]
effort: extra high
disable-model-invocation: true
---
— then this whole prompt, word for word. Commit it. From now on I
type /audit, or /audit full.

SCOPE — say which one in your first line:
· THIS PHASE — the default. What this branch changed (git diff
  main...HEAD) and everything those changes touch: the endpoints,
  the queries, the storage, the screens that call them.
· FULL — everything built so far. When I wrote "full", and always
  when every phase in docs/BUILD-PLAN.md is DONE.

If /security-review ran first, start from its findings: confirm or
reject each one, then go wider — it only saw the diff.

Read docs/SECURITY.md if it exists — the threat model and every earlier
finding. Read docs/TRD.md (trust boundary, ownership rules) and
docs/RESEARCH.md (which data is regulated).

Assume the attacker has the APK, can proxy the traffic, and has a
valid account of their own.

⭐ START WITH THE THREAT MODEL FOR **THIS** APP, NOT MY LIST.
   If docs/SECURITY.md already has one, check it still fits what we
   built. Otherwise, before anything below, tell me: what is genuinely
   at stake here, who would attack it, and what would they want?
   A local-only notes app, a health tracker, a marketplace, a kids'
   app and a fintech app have completely different answers — and the
   categories below are a FLOOR, not the whole job.
   ⇒ ADD EVERY CATEGORY THIS APP NEEDS THAT I HAVE NOT LISTED, and
     say plainly which of mine do not apply here and why.

Then work these. In THIS PHASE scope, work the ones the changes
touch — and name the ones you left out, and why.

1. ⭐ AUTHORIZATION — the one that actually leaks
   For every endpoint: can a logged-in user reach another user's data
   by changing an ID? Check LIST and SEARCH endpoints too — those are
   the ones people forget to scope.
   Is authorization in the QUERY, or after loading the row? After
   loading is still a leak if the row is returned on any path.

2. THE BUNDLE — assume every string in it is public forever
   What secrets are in the build? Publishable keys are fine; anything
   else is not. Tell me exactly what to grep for.

3. LOCAL STORAGE
   What is written to disk and where? Anything personal in
   AsyncStorage is plain text on the device. Does the query cache
   persist user data? Does logout clear ALL of it — secure store,
   cache, files, downloaded images?
   And the app-switcher snapshot: the OS screenshots the app when it
   is backgrounded. Is anything sensitive on screen blurred first?

4. TRANSPORT
   HTTPS everywhere, no cleartext exception in the Android config.
   Anything sensitive in a URL — those land in server logs and
   analytics.

5. INPUT AND DEEP LINKS
   Every input validated server-side. No request body spread into a
   database call. ⭐ Deep links are untrusted input from ANY app or
   website — is every parameter validated, and can a deep link perform
   an action without confirmation?

6. UPLOADS
   Content validated, size capped, EXIF stripped — photos carry GPS.

7. PRIVACY — what leaves the device
   Crash reports and analytics are a data store you never designed and
   usually the least protected thing you own. Is PII scrubbed before
   send? Does the store privacy form match what the SDKs actually
   collect without being asked?

8. ABUSE AND COST
   What can someone automate against this? Where is rate limiting?
   What is the most expensive thing an attacker can make me pay for?

⭐ ATTACK IT, DO NOT ONLY READ IT. Wherever you can run the app or
call the API, try each attack for real — as a second account, with
a changed ID, with the token removed — and show the request and the
response. The code tells you what should happen; the response tells
you what does.

For each finding: the concrete attack, the file and line, the fix,
its severity, and how sure you are. Report everything you find,
the low-severity and the uncertain included — ranking comes after
looking, not during it. Then rank by real exploitability, not
theoretical severity.

A category with nothing in it gets "checked, nothing found". That
is a good result, and an honest one.

Write docs/SECURITY.md: the threat model, then this audit under its
date and its scope — every finding with its status: OPEN · FIXED ·
ACCEPTED (and why). ⭐ FIXED means the attack was run again after
the fix and failed — record that re-run. Keep earlier findings and
mark them; never delete them. Anything ACCEPTED also goes into KNOWN
ISSUES in docs/BUILD-PLAN.md.

ultrathink — assume the hole is there, and find it.

FREE TOOLS FOR THIS STEP — use the ones that help, and ask me before
installing anything. ME means it needs my login or my phone: tell me
what to look up, and I will bring back the result.
· ⭐ gitleaks (github.com/gitleaks/gitleaks) — secrets in the repo and
  its whole git history. Run it before the repo is ever public.
· ⭐ jadx (github.com/skylot/jadx) — decompile our own APK and read what
  a stranger would find in it.
· mitmproxy (mitmproxy.org) — proxy the app's traffic for the
  two-account ID-swap test.
· MobSF (github.com/MobSF/Mobile-Security-Framework-MobSF) — an
  automated security scan of the APK or IPA.
· OSV-Scanner (github.com/google/osv-scanner) — known vulnerabilities in
  the dependencies.
· SSL Labs and securityheaders.com (ssllabs.com/ssltest) — both should
  give an A. A grade is a floor: neither tests whether user A can read
  user B's data.
· ⭐ Strix (github.com/usestrix/strix) — AI agents that read the code and
  attack the running app and its API the way a real attacker would, then
  prove each finding with a working exploit. Free, Apache-2.0; needs
  Docker and a model.
· Shannon (github.com/KeygraphHQ/shannon) — an AI pentester for web apps
  and APIs: reads the repo, exploits the running app, and reports only
  what it proved. Free, AGPL-3.0. Its own rule: never against
  production.
· Decepticon (github.com/BitterSecurity/Decepticon) — an autonomous
  red-team agent: recon, exploitation, privilege escalation, lateral
  movement. Free, Apache-2.0; needs Docker. Built for whole networks and
  cloud, so point it only at our own staging server.
· ⭐ Nuclei (github.com/projectdiscovery/nuclei) — thousands of free
  templates for known vulnerabilities and misconfigurations, run against
  our URL. MIT, no model needed.
· Trivy (github.com/aquasecurity/trivy) — vulnerable dependencies,
  secrets and misconfigured Docker or cloud files in one scan.
  Apache-2.0.
· TruffleHog (github.com/trufflesecurity/trufflehog) — secrets in the
  repo and its history, and whether each one still works. AGPL-3.0.
· Opengrep (opengrep.dev) — free static analysis for injection and
  unsafe patterns, the open fork of Semgrep.
· ZAP (zaproxy.org) — a free baseline scan of the API from outside.
  Apache-2.0.
· objection (github.com/sensepost/objection) — look inside the running
  app on a test device or emulator: what it stores, what it sends,
  whether certificate pinning holds. GPL-3.0.
The AI agents are free to run on a local model through Ollama; a paid
API key or plan costs money, so ask me first. free needed or run with our claude pro plan itself without api key as seperate bill
Attack only our own app, on localhost or a staging copy with throwaway
data. Never production, never a system we do not own, and check the
host's rules for security testing first. Each finding goes through the
same steps: the attack, the fix, the attack run again.
