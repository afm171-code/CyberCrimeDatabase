# Cyber Crime Database

A Java program that tracks hackers and their incidents using a **resizing hash table with linked-list chaining**, built with a Swing GUI for browsing the data. Originally a Data Structures course assignment (Rutgers CS112); I extended it with a weighted risk-scoring system and basic analytics on top of the original lookup features.

## How it works

Each `Hacker` maps to a list of `Incident` records (operating system, web server, date, IP/URL hashes, location). Hackers are stored in a hash table keyed by name, with chaining for collisions and automatic resizing as the table fills up.

## What I built (original assignment)

These methods are my own implementation, written against a fixed data model (`Hacker`, `Incident`, and `MaxPQ` were provided and could not be edited):

- **`addHacker`** — inserts a hacker into the hash table, handling collisions via chaining.
- **`resize`** — grows the table and rehashes every entry once the load factor crosses a threshold.
- **`find`** — looks up a hacker by name.
- **`delete`** — removes a hacker from the table.
- **`combineHackers`** — merges two hacker records (e.g. known aliases) into one.
- **`getNMostWanted`** — uses a **max-heap priority queue (`MaxPQ`)** to return the N hackers with the most incidents, ranked by `Hacker.compareTo()` (incident count, then name).
- **`getHackersByOS`** — filters hackers down to those who've used a given operating system.

## Extension: risk scoring & analytics

Ranking hackers by raw incident count (the original assignment's approach) treats a hacker with 10 incidents on the same OS/server/country as equally dangerous as one with 10 incidents spread across many systems and locations — but the second is a much harder target to predict or defend against. I added a weighted risk score that accounts for that:

- **`getRiskScore(Hacker)`** — a weighted score combining:
  - incident count (weight 2.0)
  - OS diversity — how many distinct operating systems they've used (weight 3.0)
  - server diversity — how many distinct web servers (weight 2.0)
  - country diversity — how many distinct countries they've operated from (weight 4.0, weighted highest since cross-border activity is the hardest to track)
  - a recency bonus (up to 10.0) for hackers whose most recent incident is close to the most recent incident in the entire database
- **`getTopRiskHackers(int n)`** — same `MaxPQ` pattern as the original `getNMostWanted`, but ranked with a custom `Comparator` on `getRiskScore` instead of the default `compareTo()`.
- **`getCountryHotspots()`** — counts incidents per country across the whole database, sorted descending — which locations are seeing the most activity.
- **`getIncidentTrendByYear()`** — counts incidents per year, sorted chronologically — whether activity is trending up or down over time.

All four extension methods are wired into the Swing GUI (`Driver.java`, the course-provided interface) as two new buttons: "View Top Risk Hackers" and "View Analytics (Hotspots & Trends)," styled to match the existing GUI's black background / green monospaced text.

## Project structure

```
CyberCrimeDatabase/
├── src/cyber/
│   ├── CyberCrimeDatabase.java   (my implementation + extension)
│   ├── Driver.java               (provided Swing GUI, extended with 2 new buttons)
│   ├── Hacker.java               (provided)
│   ├── Incident.java             (provided)
│   ├── MaxPQ.java                (provided)
│   ├── StdIn.java / StdOut.java  (provided I/O helpers)
├── test/CyberCrimeDatabaseTest.java
├── input/   (sample hacker incident files)
└── lib/   (course-provided dependency jars)
```

## Running it

Compile with the course library on the classpath, then run the GUI:

```
javac -cp lib/cs112.jar -d bin src/cyber/*.java
java -cp bin:lib/cs112.jar cyber.Driver
```

The GUI lets you load an input file, merge hacker records, and browse the most-wanted list, OS breakdown, top-risk ranking, and country/year analytics.

## Input file format

Each hacker record is 7 lines: name, IP hash, location, operating system, web server, incident date (YYYY-MM-DD), URL hash — repeated per incident.

## A note on academic integrity

This was originally a Rutgers CS112 assignment. `Hacker.java`, `Incident.java`, `MaxPQ.java`, and the original Swing GUI in `Driver.java` are course-provided and authored by the course staff. The core hash table logic in `CyberCrimeDatabase.java` — insertion, resizing, lookup, deletion, the most-wanted ranking — is my own work submitted for the course; the risk-scoring and analytics extension goes beyond what the assignment asked for and was added afterward for this portfolio.
