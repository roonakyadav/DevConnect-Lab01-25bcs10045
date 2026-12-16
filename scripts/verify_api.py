#!/usr/bin/env python3
"""Verify all required HTTP operations against a disposable PostgreSQL database.

Run with DB_URL, DB_USER, DB_PASSWORD and TEST_PG_DSN set. Requires psql.
Build the jar first using ./mvnw -DskipTests package.
"""
import json
import os
from pathlib import Path
import subprocess
import time
import urllib.request
import urllib.error
import uuid

ROOT = Path(__file__).resolve().parents[1]
PORT = os.environ.get("TEST_PORT", "8096")
BASE = f"http://127.0.0.1:{PORT}/api/v1"
ENV = dict(os.environ, SERVER_PORT=PORT, SERVER_ADDRESS="127.0.0.1")
TAG = uuid.uuid4().hex[:10]
checks = 0

def request(method, path, expected=200, body=None):
    global checks
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(BASE + path, data=data, method=method,
                                 headers={"Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=10) as response:
            status, raw = response.status, response.read()
    except urllib.error.HTTPError as error:
        status, raw = error.code, error.read()
    assert status == expected, (method, path, expected, status, raw.decode())
    checks += 1
    print(f"PASS {method} {path} -> {status}", flush=True)
    return json.loads(raw) if raw else None

def start():
    log = open(ROOT / "target" / "api-verification.log", "ab")
    process = subprocess.Popen(["java", "-jar", str(ROOT / "target" / "DevConnect-0.0.1-SNAPSHOT.jar")],
                               env=ENV, stdout=log, stderr=subprocess.STDOUT)
    log.close()
    for _ in range(90):
        if process.poll() is not None:
            raise RuntimeError("Application exited; inspect target/api-verification.log")
        try:
            with urllib.request.urlopen(f"http://127.0.0.1:{PORT}/health", timeout=1):
                return process
        except OSError:
            time.sleep(1)
    process.terminate()
    process.wait()
    raise RuntimeError("Application startup timed out")

def stop(process):
    process.terminate()
    try:
        process.wait(timeout=15)
    except subprocess.TimeoutExpired:
        process.kill()
        process.wait()

def sql(statement):
    return subprocess.check_output(["psql", os.environ["TEST_PG_DSN"], "-v", "ON_ERROR_STOP=1",
                                    "-tAq", "-c", statement], text=True).strip()

def contains(records, field, value):
    return any(record[field] == value for record in records)

app = start()
try:
    sid = int(sql(f"INSERT INTO skills(name,category) VALUES ('Java-{TAG}','Language') RETURNING id"))
    skill = f"Java-{TAG}"
    d = dict(name="Ronak", email=f"ronak-{TAG}@example.com", phoneNumber=f"+91-{int(TAG,16)}",
             bio="Backend developer", city="Bengaluru", githubUrl="https://github.com/roonakyadav",
             yearsOfExperience=1.5, skillIds=[sid])
    a = request("POST", "/developers", 201, d)
    aid = a["id"]
    assert a["skillIds"] == [sid] and a["createdAt"] and "ownedProjects" not in a
    b = request("POST", "/developers", 201, dict(d, name="Member", email=f"member-{TAG}@example.com", phoneNumber=d["phoneNumber"]+"1"))
    bid = b["id"]
    assert request("GET", f"/developers/{aid}") == a
    assert contains(request("GET", "/developers"), "id", aid)
    assert contains(request("GET", "/developers/search?skill="+skill.lower()), "id", aid)
    assert request("GET", "/developers/search?skill=no-such-skill-"+TAG) == []
    request("POST", "/developers", 409, d)
    request("POST", "/developers", 409, dict(d, email=b["email"]))
    request("POST", "/developers", 404, dict(d, email=f"bad-{TAG}@example.com", phoneNumber=d["phoneNumber"]+"9", skillIds=[9223372036854775807]))
    full = dict(d, name="Ronak Updated", city="Mumbai")
    updated = request("PUT", f"/developers/{aid}", 200, full)
    assert updated["id"] == aid and updated["createdAt"] == a["createdAt"] and updated["city"] == "Mumbai"
    patched = request("PATCH", f"/developers/{aid}", 200, {"bio":"Updated bio","city":None})
    assert patched["bio"] == "Updated bio" and patched["city"] == "Mumbai" and patched["email"] == d["email"]
    request("PATCH", f"/developers/{aid}", 409, {"email":b["email"]})
    request("GET", "/developers/9223372036854775807", 404)
    request("PUT", "/developers/9223372036854775807", 404, d)
    request("PATCH", "/developers/9223372036854775807", 404, {"name":"x"})
    request("PUT", f"/developers/{aid}", 400, {"name":"incomplete"})
    p = dict(projectTitle="DevConnect "+TAG, projectDescription="Spring Boot API", gitHubUrl="https://github.com/roonakyadav",
             projectOwnerId=aid, skills=["REST-"+TAG], techStackIds=[sid], memberIds=[bid,bid])
    project = request("POST", "/projects", 201, p)
    pid = project["projectId"]
    assert project["memberIds"] == [bid] and project["projectOwnerId"] == aid and "members" not in project
    assert request("GET", f"/projects/{pid}") == project
    assert contains(request("GET", "/projects"), "projectId", pid)
    assert contains(request("GET", "/projects/search?skill="+skill.lower()), "projectId", pid)
    assert contains(request("GET", "/projects/search?skill=rest-"+TAG), "projectId", pid)
    assert request("GET", "/projects/search?skill=missing-"+TAG) == []
    for developer in [aid,bid]:
        assert contains(request("GET", f"/projects/developer/{developer}"), "projectId", pid)
    request("POST", "/projects", 404, dict(p, projectOwnerId=9223372036854775807))
    request("POST", "/projects", 404, dict(p, memberIds=[9223372036854775807]))
    request("POST", "/projects", 404, dict(p, techStackIds=[9223372036854775807]))
    replaced = request("PUT", f"/projects/{pid}", 200, dict(p, projectTitle="Updated "+TAG, skills=["SQL-"+TAG]))
    assert replaced["projectCreatedAt"] == project["projectCreatedAt"] and replaced["projectId"] == pid
    patched_p = request("PATCH", f"/projects/{pid}", 200, {"projectDescription":"Patched", "memberIds":[]})
    assert patched_p["projectTitle"] == replaced["projectTitle"] and patched_p["memberIds"] == [] and patched_p["techStackIds"] == [sid]
    assert request("GET", f"/projects/developer/{bid}") == []
    request("GET", "/projects/developer/9223372036854775807", 404)
    request("GET", "/projects/9223372036854775807", 404)
    request("PUT", "/projects/9223372036854775807", 404, p)
    request("PATCH", "/projects/9223372036854775807", 404, {"projectTitle":"x"})
    request("PUT", f"/projects/{pid}", 400, {"projectTitle":"incomplete"})
    assert sql(f"SELECT bio FROM developers WHERE id={aid}") == "Updated bio"
    assert sql(f"SELECT project_description FROM projects WHERE project_id={pid}") == "Patched"
    stop(app)
    app = None
    app = start()
    assert request("GET", f"/developers/{aid}") == patched
    assert request("GET", f"/projects/{pid}") == patched_p
    print(f"SUCCESS: {checks} HTTP checks, direct SQL assertions and application restart", flush=True)
finally:
    if app is not None:
        stop(app)
