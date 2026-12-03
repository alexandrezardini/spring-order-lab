# Constructing a Request

Use this reference to build or review a call. The API contract determines application-specific choices; inspect the client/runtime documentation when syntax or behavior is version-sensitive.

## Decisions that affect correctness

| Decision | What to establish |
|---|---|
| Destination | Scheme, host, optional port, path, and environment. Keep path parameters, query values, and body fields distinct. Use a URL builder or parameter encoder. |
| Operation | Follow the documented method and route rather than deriving an endpoint from generic CRUD conventions. |
| Authentication | Follow the documented scheme: a named API-key header, Bearer token, cookie, or another mechanism. Use the existing credential source; browser-delivered secrets are visible to the browser user. |
| Representation | Serialize the body using the client's supported mechanism. A header alone does not serialize an object. Preserve types, escaping, required fields, and omitted-versus-null semantics from the contract. |
| Response | Identify expected status codes and representation before choosing the parser. Preserve useful status and sanitized error details. |
| Execution | Distinguish generating a request, testing a local fixture, and calling a real environment. Use the authorization already supplied for the task. |

`Content-Type` describes the content being sent; `Accept` expresses acceptable response types. A bodyless GET generally needs no request `Content-Type`. In browser Fetch, GET and HEAD requests cannot have bodies. For multipart form data, let the client generate the boundary with its content-type header. [HTTP semantics](https://www.rfc-editor.org/rfc/rfc9110.html#section-8.3), [Fetch request construction](https://fetch.spec.whatwg.org/#dom-request)

## One portable example

Contract: a local greeting service accepts `GET /greeting`, with optional query parameter `name`, and returns JSON containing `id` and `content`. Run this only when the intended service is available and the call is authorized.

```sh
curl --get 'http://localhost:8080/greeting' \
  --data-urlencode 'name=Alex & Sam' \
  --header 'Accept: application/json' \
  --include \
  --connect-timeout 5 \
  --max-time 15
```

`--get` puts the encoded parameter in the query string. Encoding preserves the ampersand inside the name. `--include` makes response headers and status visible. The timeout values are illustrative local-test limits, not universal production defaults. Verify a successful status, JSON media type, and a greeting containing the full name. [curl options](https://curl.se/docs/manpage.html), [Spring greeting example](https://spring.io/guides/gs/rest-service/)

## Adapt to the runtime

- **Browser:** use the project's client or Fetch. Account for CORS, preflight, credential mode, and browser-controlled headers. Choose where a secret belongs before putting authentication in client code.
- **Server:** use the existing HTTP library, configuration, and credential provider. Apply bounded waiting/cancellation appropriate to that runtime. Check existing retry middleware before adding another retry layer.
- **Command line:** quote and encode values according to the actual shell. Redact credentials in shared reproductions and logs. Inspect the installed utility's options before using newer flags.

Fetch resolves its promise on HTTP error statuses such as 404 or 500; inspect the response status. A 204 or HEAD response has no content to parse. Select JSON or text parsing using the contract and response headers, and preserve useful error information if parsing fails. [Fetch response and method behavior](https://fetch.spec.whatwg.org/#fetch-method)

## Verification choices

Choose the check that covers the actual change: parse/encode a URL, inspect serialized bytes and headers in a local fixture, run a relevant project test, or make an authorized call. When a write could create another resource, prefer a fixture, designated test environment, or documented status lookup. State the observed result and any live-environment behavior that remains untested.
