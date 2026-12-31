# Production monitoring checklist

Example starting thresholds. Tune against normal traffic and service objectives.
These checks describe deployment work, not installed monitoring.

- [ ] **Availability** Probe GET /stock?quantity=1 every minute from outside the service. Expect 200 and true. After three misses check routing, process health and recent deployments.
- [ ] **Latency** Chart p50, p95 and p99 by route. Investigate p95 above 500 ms for five minutes. Compare request volume, worker saturation and dependency timing.
- [ ] **Errors** Track 4xx separately from 5xx. Alert when 5xx exceed 1% over five minutes with at least 100 requests. Trace an affected request ID to ERROR events and check the latest release.
- [ ] **Resources** Collect CPU, JVM heap after GC, GC pauses, thread usage and free disk. Investigate CPU above 85% for ten minutes or disk below 15% free. Check capacity and log rotation.
- [ ] Route alerts to the on-call owner and test delivery. Restrict log access, set retention and sample logs after releases for unexpected sensitive fields. Keep request IDs out of metric labels.
