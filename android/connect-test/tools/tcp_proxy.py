"""Debug TCP proxy: listens on 0.0.0.0:18443, forwards to api.deepseek.com:443,
logs every chunk in both directions (hex, truncated) so we can see what the
server does with the emulator's ClientHello.
"""
import select
import socket
import sys
import threading
import time

LISTEN = ("0.0.0.0", 18443)
TARGET = ("api.deepseek.com", 443)
deadline = time.time() + 150


def log(*a):
    print(*a, flush=True)


def pipe(src, dst, tag, conn_id):
    try:
        while time.time() < deadline:
            r, _, _ = select.select([src], [], [], 1)
            if not r:
                continue
            data = src.recv(4096)
            if not data:
                log("conn", conn_id, tag, "EOF")
                break
            log("conn", conn_id, tag, len(data), "bytes:", data[:120].hex())
            dst.sendall(data)
    except Exception as e:
        log("conn", conn_id, tag, "ERR", repr(e))
    finally:
        try:
            dst.shutdown(socket.SHUT_WR)
        except Exception:
            pass


def handle(client, addr, conn_id):
    log("conn", conn_id, "accepted from", addr)
    try:
        server = socket.create_connection(TARGET, timeout=10)
    except Exception as e:
        log("conn", conn_id, "connect target failed", repr(e))
        client.close()
        return
    t1 = threading.Thread(target=pipe, args=(client, server, "C>S", conn_id), daemon=True)
    t2 = threading.Thread(target=pipe, args=(server, client, "S>C", conn_id), daemon=True)
    t1.start()
    t2.start()
    t1.join()
    t2.join()
    client.close()
    server.close()
    log("conn", conn_id, "closed")


srv = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
srv.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
srv.bind(LISTEN)
srv.listen(5)
srv.settimeout(2)
log("proxy listening on", LISTEN, "->", TARGET)
conn_id = 0
while time.time() < deadline and conn_id < 8:
    try:
        c, a = srv.accept()
    except socket.timeout:
        continue
    conn_id += 1
    threading.Thread(target=handle, args=(c, a, conn_id), daemon=True).start()
srv.close()
log("proxy done")
