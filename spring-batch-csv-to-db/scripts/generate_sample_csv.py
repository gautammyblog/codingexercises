#!/usr/bin/env python3
"""Generate a synthetic customers CSV for load-testing the batch job.

Usage:
    python3 scripts/generate_sample_csv.py [row_count] [output_path]

Examples:
    python3 scripts/generate_sample_csv.py 1000000 /tmp/customers-1m.csv
"""
import csv
import random
import sys
from datetime import date, timedelta

FIRST_NAMES = ["Ava", "Liam", "Olivia", "Noah", "Emma", "Oliver", "Sophia",
               "Elijah", "Charlotte", "William", "Amelia", "James", "Mia",
               "Benjamin", "Isabella", "Lucas", "Harper", "Henry", "Evelyn", "Alex"]
LAST_NAMES = ["Johnson", "Smith", "Brown", "Davis", "Wilson", "Miller", "Moore",
              "Taylor", "Anderson", "Thomas", "Jackson", "White", "Harris",
              "Martin", "Thompson", "Garcia", "Martinez", "Robinson", "Clark", "Lewis"]
COMPANIES = ["Acme Corp", "Globex Inc", "Initech", "Umbrella Co", "Stark Industries",
             "Wayne Enterprises", "Hooli", "Soylent Corp", "Cyberdyne Systems"]
JOB_TITLES = ["Software Engineer", "Data Analyst", "Product Manager", "DevOps Engineer",
              "QA Engineer", "Engineering Manager", "Business Analyst",
              "Backend Developer", "UX Designer", "Site Reliability Engineer"]
CITIES = [("Springfield", "IL", "62701"), ("Columbus", "OH", "43004"),
          ("Austin", "TX", "73301"), ("Seattle", "WA", "98101"),
          ("Denver", "CO", "80202"), ("Boston", "MA", "02108"),
          ("Miami", "FL", "33101"), ("Phoenix", "AZ", "85001"),
          ("Portland", "OR", "97201"), ("Atlanta", "GA", "30301")]

HEADER = ["customer_id", "first_name", "last_name", "email", "gender",
          "date_of_birth", "phone_number", "address_line", "city", "state",
          "zip_code", "country", "company", "job_title", "salary"]


def random_date(start_year=1960, end_year=2005):
    start = date(start_year, 1, 1)
    end = date(end_year, 12, 31)
    delta_days = (end - start).days
    return start + timedelta(days=random.randint(0, delta_days))


def generate_row(i, rng):
    first = rng.choice(FIRST_NAMES)
    last = rng.choice(LAST_NAMES)
    city, state, zip_code = rng.choice(CITIES)
    return [
        f"CUST-{i:07d}",
        first,
        last,
        f"{first.lower()}.{last.lower()}{i}@example.com",
        rng.choice(["Male", "Female"]),
        random_date().isoformat(),
        f"555-{rng.randint(100, 999)}-{rng.randint(1000, 9999)}",
        f"{rng.randint(1, 999)} {rng.choice(['Maple', 'Oak', 'Birch', 'Cedar', 'Pine'])} St",
        city,
        state,
        zip_code,
        "USA",
        rng.choice(COMPANIES),
        rng.choice(JOB_TITLES),
        f"{rng.randint(45000, 180000)}.{rng.randint(0, 99):02d}",
    ]


def main():
    row_count = int(sys.argv[1]) if len(sys.argv) > 1 else 1000
    output_path = sys.argv[2] if len(sys.argv) > 2 else "customers-generated.csv"
    rng = random.Random(42)

    with open(output_path, "w", newline="") as f:
        writer = csv.writer(f)
        writer.writerow(HEADER)
        for i in range(1, row_count + 1):
            writer.writerow(generate_row(i, rng))

    print(f"Wrote {row_count} rows to {output_path}")


if __name__ == "__main__":
    main()
