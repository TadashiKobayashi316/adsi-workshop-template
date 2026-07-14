import http from "node:http";
import httpProxy from "http-proxy";

const NEXT_PORT = 3001;
const PROXY_PORT = 3000;
const BASE_PATH_PREFIX = "/codeeditor/default";

const proxy = httpProxy.createProxyServer({ target: `http://127.0.0.1:${NEXT_PORT}` });

proxy.on("error", (err, _req, res) => {
  console.error("Proxy error:", err.message);
  if (res.writeHead) {
    res.writeHead(502, { "Content-Type": "text/plain" });
    res.end("Bad Gateway");
  }
});

const server = http.createServer((req, res) => {
  req.url = `${BASE_PATH_PREFIX}${req.url}`;
  proxy.web(req, res);
});

server.on("upgrade", (req, socket, head) => {
  req.url = `${BASE_PATH_PREFIX}${req.url}`;
  proxy.ws(req, socket, head);
});

server.listen(PROXY_PORT, "0.0.0.0", () => {
  console.log(`SageMaker proxy listening on :${PROXY_PORT} → next(:${NEXT_PORT})`);
  console.log(`Prepending "${BASE_PATH_PREFIX}" to all requests`);
});
