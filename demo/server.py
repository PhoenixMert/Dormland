"""In-memory stand-in for the Supabase backend.

Implements only the REST and Auth calls DormLand makes, with sample data.
Everything is lost when the server stops. Any password is accepted.

Usage: python3 demo/server.py [port]
"""
import json
import sys
import uuid
from datetime import datetime, timezone
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qsl, urlsplit

STUDENT_ID = "11111111-1111-1111-1111-111111111111"
OTHER_ID = "22222222-2222-2222-2222-222222222222"
SLOTS = ["09:00-12:00", "12:00-15:00", "15:00-18:00", "18:00-21:00"]

BUILDINGS = [
    ("Bilkent 50th Year Dormitory", "Main Campus - East", 5),
    ("Bilkent 76th Dormitory", "Main Campus - West", 4),
    ("East Campus Residence", "East Campus", 6),
    ("Valley View Dormitory", "Valley Area", 3),
    ("Highland Residence Hall", "North Campus", 4),
]


def student(student_id, name, email, bilkent_id):
    return {"id": student_id, "name": name, "email": email,
            "bilkent_id": bilkent_id, "department": "Computer Engineering",
            "room_number": None, "building_name": None, "floor": None}


def request(number, student_id, kind, description, status, priority):
    return {"id": f"request-{number}", "student_id": student_id, "room_id": None,
            "building_id": "building-1", "request_type": kind, "description": description,
            "location": "Room 201", "status": status, "priority": priority,
            "submitted_at": f"2025-05-{number:02d}T10:00:00Z", "updated_at": None,
            "scheduled_date": None, "assigned_to": None, "notes": None, "images": None}


def sample_data():
    tables = {
        "students": [
            student(STUDENT_ID, "Demo Student", "demo@example.com", "10000001"),
            student(OTHER_ID, "Deniz Example", "deniz@example.com", "10000002"),
        ],
        "student_preferences": [],
        "reservations": [],
        "buildings": [], "rooms": [], "facilities": [],
        "maintenance_requests": [
            request(1, STUDENT_ID, "Plumbing", "Sink drains slowly", "Pending", "Medium"),
            request(2, OTHER_ID, "Electrical", "Desk socket does not work", "In Progress", "High"),
            request(3, STUDENT_ID, "Furniture", "Wardrobe door is loose", "Closed", "Low"),
        ],
    }
    for number, (name, location, floors) in enumerate(BUILDINGS, 1):
        building_id = f"building-{number}"
        tables["buildings"].append({"id": building_id, "name": name, "location": location, "floors": floors})
        for index, kind in enumerate(["Single", "Double", "Triple"], 1):
            tables["rooms"].append({"id": f"room-{number}-{index}", "room_number": f"20{index}",
                                    "building_id": building_id, "floor": 2, "type": kind,
                                    "capacity": index, "occupancy": 0, "is_occupied": False})
        for kind, capacity, text in [("Study Room", 20, "Quiet study area with desks and whiteboards"),
                                     ("Laundromat", 16, "Washing machines and dryers")]:
            tables["facilities"].append({"id": f"{building_id}-{kind.split()[0].lower()}", "type": kind,
                                         "name": f"{name} {kind}", "description": text,
                                         "location": "Ground Floor", "capacity": capacity,
                                         "image_url": None, "building_id": building_id,
                                         "associated_dorm": name})
    return tables


TABLES = sample_data()


def find(table, query):
    rows = TABLES[table]
    for key, value in query:
        if value.startswith("eq."):
            rows = [row for row in rows if str(row.get(key)) == value[3:]]
        elif value.startswith("in."):
            wanted = value[4:-1].replace('"', "").split(",")
            rows = [row for row in rows if str(row.get(key)) in wanted]
    return rows


def sign_in(body, create):
    email = body.get("email", "")
    match = [s for s in TABLES["students"] if s["email"] == email]
    if not match and create:
        match = [student(str(uuid.uuid4()), "New Student", email, None)]
        TABLES["students"].extend(match)
    if not match:
        return 400, {"error": "Invalid login credentials"}
    return 200, {"access_token": "demo", "refresh_token": "demo", "user": {"id": match[0]["id"], "email": email}}


def call_function(name, body):
    if name == "get_available_time_slots":
        taken = {r["time_slot"] for r in TABLES["reservations"]
                 if r["facility_id"] == body["p_facility_id"] and r["reservation_date"] == body["p_date"]
                 and r["status"] == "confirmed"}
        return 200, [{"time_slot": slot} for slot in SLOTS if slot not in taken]
    if name == "create_reservation":
        row = {key[2:]: value for key, value in body.items()}
        row.update(id=str(uuid.uuid4()), status="confirmed")
        TABLES["reservations"].append(row)
        return 200, row["id"]
    if name == "cancel_reservation":
        rows = find("reservations", [("id", "eq." + body["p_reservation_id"])])
        for row in rows:
            row["status"] = "Cancelled"
        return 200, bool(rows)
    return 404, {"error": "unknown function"}


class Handler(BaseHTTPRequestHandler):

    def body(self):
        raw = self.rfile.read(int(self.headers.get("Content-Length") or 0))
        return json.loads(raw) if raw else {}

    def reply(self, status, data=None):
        payload = b"" if status == 204 else json.dumps(data).encode()
        self.send_response(status)
        if status != 204:
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(payload)))
        self.end_headers()
        self.wfile.write(payload)

    def handle_call(self):
        url = urlsplit(self.path)
        parts = url.path.strip("/").split("/")
        query, name, body = parse_qsl(url.query), parts[-1], self.body()
        if parts[0] == "auth":
            return self.reply(*sign_in(body, create=name == "signup"))
        if "rpc" in parts:
            return self.reply(*call_function(name, body))
        if name not in TABLES:
            return self.reply(404, {"error": "unknown table"})
        if self.command == "GET":
            rows = find(name, query)
            if ("select", "count") in query:
                rows = [{"count": len(rows)}]
            if "pgrst.object" in self.headers.get("Accept", ""):
                return self.reply(200, rows[0]) if rows else self.reply(406, {"error": "no rows"})
            return self.reply(200, rows)
        if self.command == "PATCH":
            for row in find(name, query):
                row.update(body)
            return self.reply(204)
        if self.command == "DELETE":
            removed = find(name, query)
            TABLES[name] = [row for row in TABLES[name] if row not in removed]
            return self.reply(204)
        row = {"id": str(uuid.uuid4()), "submitted_at": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")}
        row.update(body)
        TABLES[name].append(row)
        return self.reply(201, [row])

    do_GET = do_POST = do_PATCH = do_DELETE = handle_call

    def log_message(self, *args):
        pass


if __name__ == "__main__":
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 54321
    print(f"Demo backend on http://localhost:{port} - log in as demo@example.com with any password")
    try:
        ThreadingHTTPServer(("127.0.0.1", port), Handler).serve_forever()
    except KeyboardInterrupt:
        pass
