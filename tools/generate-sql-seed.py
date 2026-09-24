#!/usr/bin/env python3
"""Write db/seed/R__seed_vegacon_2027.sql from data/vegacon-2027.json.

The JSON file is the source of truth for the VegaCon 2027 sample data. Run this after
changing it, from the project folder:

    python3 tools/generate-sql-seed.py

SqlSeedTests fails if the two ever load different data.
"""
import json
from pathlib import Path

RESOURCES = Path(__file__).resolve().parent.parent / "src" / "main" / "resources"
SOURCE = RESOURCES / "data" / "vegacon-2027.json"
TARGET = RESOURCES / "db" / "seed" / "R__seed_vegacon_2027.sql"

HEADER = """-- VegaCon 2027 sample data, as SQL: the same data as data/vegacon-2027.json.
-- Regenerate it with tools/generate-sql-seed.py after changing the JSON. SqlSeedTests checks they match.
-- The event is fictional, and so are most of its people and companies.
--
-- Nothing loads this yet. To seed with Flyway instead of the JSON file, add db/seed to
-- spring.flyway.locations and turn off SampleDataLoader.
--
-- This is a repeatable migration (R__). Flyway runs it after the versioned schema migrations,
-- and runs it again whenever this file changes, so it clears the demo tables first.

truncate table co_speaker, session, schedule_break, submission, speaker, conference restart identity cascade;
"""


def main():
    data = json.loads(SOURCE.read_text())
    titles = [t["title"] for t in data["talks"]]
    if len(titles) != len(set(titles)):
        raise SystemExit("Talk titles must be unique: the SQL joins on them")
    zone = data["conference"]["timeZone"]

    def q(value):
        return "null" if value is None else "'" + str(value).replace("'", "''") + "'"

    def local(date_time):
        return q(date_time.replace("T", " ") + " " + zone)

    def at(day, time):
        return q(f"{day} {time} {zone}")

    c = data["conference"]
    parts = [HEADER, f"""insert into conference (name, city, venue, time_zone, starts_on, ends_on, cfp_opens_at, cfp_closes_at)
values ({q(c['name'])}, {q(c['city'])}, {q(c['venue'])}, {q(zone)},
        {q(c['startsOn'])}, {q(c['endsOn'])},
        {local(c['cfpOpensAt'])}, {local(c['cfpClosesAt'])});
"""]

    rows = [f"({q(s['name'])}, {q(s['email'])}, {q(s.get('jobTitle'))}, {q(s.get('company'))}, {q(s.get('bio'))}, "
            f"{q(s['githubUsername'])}, {q(s.get('avatarUrl'))})" for s in data["speakers"]]
    parts.append("insert into speaker (name, email, job_title, company, bio, github_username, avatar_url)\nvalues "
                 + ",\n       ".join(rows) + ";\n")

    rows = [f"    ({q(t['speaker'])}, {q(t['title'])}, {q(t['description'])}, {q(t['level'])}, {q(t['format'])}, "
            f"{q(t['track'])}, {q(t['status'])}, {local(t['submittedAt'])})" for t in data["talks"]]
    parts.append("""insert into submission (conference_id, speaker_id, title, description, level, format, track, status, submitted_at)
select c.id, s.id, v.title, v.description, v.level, v.format, v.track, v.status, v.submitted_at::timestamptz
from (values
""" + ",\n".join(rows) + """
) as v(speaker, title, description, level, format, track, status, submitted_at)
join speaker s on s.github_username = v.speaker
cross join conference c;
""")

    co_speakers = [(t["title"], u) for t in data["talks"] for u in (t.get("coSpeakers") or []) if u != t["speaker"]]
    if co_speakers:
        rows = [f"    ({q(title)}, {q(user)})" for title, user in co_speakers]
        parts.append("""-- Talks with more than one speaker
insert into co_speaker (submission_id, speaker_id)
select sub.id, s.id
from (values
""" + ",\n".join(rows) + """
) as v(title, speaker)
join submission sub on sub.title = v.title
join speaker s on s.github_username = v.speaker;
""")

    scheduled = sorted((t for t in data["talks"] if t.get("session")),
                       key=lambda t: (t["session"]["day"], t["session"]["starts"], t["session"]["room"]))
    rows = [f"    ({q(t['title'])}, {q(t['session']['room'])}, {at(t['session']['day'], t['session']['starts'])}, "
            f"{at(t['session']['day'], t['session']['ends'])})" for t in scheduled]
    parts.append("""insert into session (conference_id, submission_id, room, starts_at, ends_at)
select c.id, sub.id, v.room, v.starts_at::timestamptz, v.ends_at::timestamptz
from (values
""" + ",\n".join(rows) + """
) as v(title, room, starts_at, ends_at)
join submission sub on sub.title = v.title
cross join conference c;
""")

    rows = [f"    ({q(b['label'])}, {at(b['day'], b['starts'])}, {at(b['day'], b['ends'])})" for b in data["breaks"]]
    parts.append("""insert into schedule_break (conference_id, label, starts_at, ends_at)
select c.id, v.label, v.starts_at::timestamptz, v.ends_at::timestamptz
from (values
""" + ",\n".join(rows) + """
) as v(label, starts_at, ends_at)
cross join conference c;
""")

    TARGET.write_text("\n".join(parts))
    print(f"Wrote {TARGET.relative_to(RESOURCES.parent.parent.parent)}: {len(data['speakers'])} speakers, "
          f"{len(data['talks'])} talks, {len(scheduled)} sessions, {len(data['breaks'])} breaks")


if __name__ == "__main__":
    main()
