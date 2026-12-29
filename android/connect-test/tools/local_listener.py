"""Tiny local TCP listener for debugging the Android 1.1 emulator network path.

Listens on 0.0.0.0:18443 (or argv port), accepts connections for 90 seconds and
prints whatever bytes arrive on each (hex). Run: python tools/local_listener.py [port]
"""
import socket
import sys
import time

port = int(sys.argv[1]) if len(sys.argv) > 1 else 18443
srv = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
srv.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
srv.bind(("0.0.0.0", port))
srv.listen(5)
srv.settimeout(2)
print("listening on", port, flush=True)
deadline = time.time() + 120
n = 0
while time.time() < deadline and n < 6:
    try:
        conn, addr = srv.accept()
    except socket.timeout:
        continue
    n += 1
    print("conn", n, "from", addr, flush=True)
    conn.settimeout(2)
    data = b""
    try:
        while True:
            chunk = conn.recv(4096)
            if not chunk:
                break
            data += chunk
            if len(data) >= 512:
                break
    except socket.timeout:
        pass
    print("conn", n, "received", len(data), "bytes:", data[:160].hex(), flush=True)
    conn.close()
srv.close()
print("listener done", flush=True)
