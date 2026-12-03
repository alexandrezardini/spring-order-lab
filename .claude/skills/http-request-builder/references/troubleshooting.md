# Diagnosing and Resolving Similar Problems

Use patterns to choose an investigation, not to declare the cause. A status code describes an outcome; evidence identifies the mechanism.

## Evidence-driven loop

1. Record expected versus actual behavior, runtime, environment, method/URL, sanitized outgoing headers/body, status/response or exact client error, and available timing/request IDs. Reuse facts already supplied; collect only missing evidence that affects the decision.
2. Classify the observable failure: request construction, name resolution, connection/TLS, browser access policy, HTTP rejection, or server processing. A broad message such as `Failed to fetch` does not isolate a layer.
3. Compare likely causes and select a check whose outcomes distinguish them. Explain why a prior similar incident applies or differs. Follow current evidence when it contradicts the historical pattern.
4. Make the smallest supported correction. In fix tasks, edit the relevant project code and check it; in review tasks, show the proposed patch. If evidence cannot identify a cause, retain that uncertainty and name the next useful check.
5. Verify against the original expected behavior. Report what ran, what happened, and what remains unresolved. Use the entrypoint's output contract, including an explicit unexecuted status when applicable.

## Pattern catalog

| Observation | Discriminating evidence/check | Correction direction |
|---|---|---|
| 400 or 422 | Compare the actual serialized payload and validation details with the API schema. | Correct the mismatched field, type, required value, or placement; preserve the documented contract. |
| 401 or 403 | Check the documented scheme, sanitized header presence, token audience/expiry/scopes where available, and permission response. | Repair the specific credential/configuration or access issue. Status alone does not prove which one. |
| 404 or 405 | Check base URL, environment, encoded path, supported method, and any `Allow` response header. | Correct the target or method supported by the API. |
| 415 | Inspect `Content-Type`, `Content-Encoding`, actual body bytes/boundaries, and any response `Accept-Encoding` or error detail. | Correct the evidenced media-type, serialization, or compression mismatch; retain JSON's media type when only compression was rejected. |
| 429 | Inspect rate-limit policy, `Retry-After` if present, and existing retry behavior. | Bound backoff and total attempts only when retry semantics permit it. |
| 500/502/503/504 | Correlate request ID and time with gateway/application/dependency logs. | Fix the evidenced component; preserve an unresolved root cause if logs are unavailable. |
| Works in curl, fails in browser | Compare actual URLs, headers, cookies, credentials, redirects, preflight, and JavaScript access to the response. | Fix the demonstrated browser/server configuration difference. |
| Name or TLS error | Inspect the exact resolver/certificate/hostname error, environment, and relevant client settings. | Repair that resolution or trust/hostname issue; retain certificate validation. |
| Timeout | Determine the deadline and stage reached, plus any server/request ID or operation record. | Investigate the delay and outcome before choosing a timeout adjustment or retry. |

## Browser evidence

A response visible in DevTools is not necessarily readable by page JavaScript. A failed preflight can prevent the actual request; a response failing CORS checks can hide the response from script after the server has handled it. `no-cors` produces an opaque response and is not a fix for needing readable API data. `Access-Control-Allow-Origin` is a response header set by the server. [Fetch CORS protocol](https://fetch.spec.whatwg.org/#http-cors-protocol)

Changing a cross-origin request to `application/json` can introduce a preflight. Treat a newly observed preflight failure as new evidence, rather than undoing a correct JSON media type.

## Uncertain writes and retries

A timeout or lost response does not establish whether the server executed a write. For an order/payment submission, consult a documented operation-status lookup, idempotency mechanism, or server evidence first. Replay protected by an idempotency key requires the same key already attached to the original attempt, the same logical request, and an unexpired deduplication window under the API's contract. A newly added key cannot protect an earlier unkeyed operation. If the original outcome remains unknown, reconcile it before replaying. Retry behavior must respect method semantics, the API contract, and a bounded overall deadline. [HTTP idempotency](https://www.rfc-editor.org/rfc/rfc9110.html#section-9.2.2)

## Example: similar symptom, different cause

Last week's browser failure involved CORS. Today's `POST /orders` has a 415 response saying JSON is required; the request declares `text/plain` but its body contains serialized JSON. The direct evidence supports correcting the media type. It does not establish that the server needs the previous CORS fix.

Review output should show the corrected header and explain serialization versus media type. Verification should inspect the outgoing header/body and the contract's expected response using an authorized fixture/test environment; when no call ran, explicitly state that. If browser access remains blocked afterward, inspect the preflight and response-access evidence separately.
