# -*- coding: utf-8 -*-
import re
from pathlib import Path

path = Path(r"C:\Users\servo\.grok\agent-host-daemon\daemon.log")
fails = []
errs = []
with path.open(encoding="utf-8", errors="replace") as f:
    for ln in f:
        if "harnessToolName: \"GenerateImage\"" in ln and "failure" in ln:
            m = re.search(r"durationMs: (\d+)", ln)
            t = ln[:24]
            fails.append((t, m.group(1) if m else "?"))
        if "ManagedLocalGenerateImageError" in ln:
            errs.append(ln.rstrip()[:220])

print("fail_count", len(fails))
print("durations", [d for _, d in fails[:10]], "...", [d for _, d in fails[-5:]])
print("times", fails[0][0] if fails else None, fails[-1][0] if fails else None)
print("unique_durations", sorted(set(d for _, d in fails))[:20])
print("err_samples")
for e in errs[:3]:
    print(e)
print("min_dur", min(int(d) for _, d in fails if d.isdigit()))
print("max_dur", max(int(d) for _, d in fails if d.isdigit()))
print("avg_dur", sum(int(d) for _, d in fails if d.isdigit()) / max(1, len(fails)))
