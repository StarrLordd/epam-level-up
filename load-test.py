import time
import threading
from urllib.request import Request, urlopen
from urllib.error import HTTPError
from concurrent.futures import ThreadPoolExecutor
from collections import Counter

BASE_URL = "http://localhost:8080"

ROUNDS = 6
INTERVAL = 1

BURSTS = {
    "client-a": 20,
    "client-b": 4
}


def send_request(endpoint, client, gate):

    gate.wait()
    start = time.monotonic()

    request = Request(
        f"{BASE_URL}/api/{endpoint}",
        headers={"X-API-Key": client}
    )

    try:
        with urlopen(request, timeout=15) as response:
            status = response.status
            headers = response.headers

    except HTTPError as error:
        status = error.code
        headers = error.headers

    instance = headers.get("X-Instance-Id", "unknown")
    retry_after = headers.get("Retry-After")

    latency = time.monotonic() - start

    return client, status, instance, latency, retry_after


def run_test(endpoint):

    print(f"\nTesting: {endpoint}")

    futures = []
    start = time.monotonic()

    workers = sum(BURSTS.values()) * ROUNDS

    with ThreadPoolExecutor(max_workers=workers) as executor:

        for round_no in range(ROUNDS):

            target = start + round_no * INTERVAL
            time.sleep(max(0, target - time.monotonic()))

            gate = threading.Event()

            for client, count in BURSTS.items():
                for _ in range(count):
                    futures.append(
                        executor.submit(
                            send_request,
                            endpoint,
                            client,
                            gate
                        )
                    )

            gate.set()

        results = [future.result() for future in futures]

    duration = time.monotonic() - start

    for client in BURSTS:

        rows = [r for r in results if r[0] == client]

        statuses = Counter(r[1] for r in rows)
        instances = Counter(r[2] for r in rows)

        avg_latency = sum(r[3] for r in rows) / len(rows)

        print(f"\nClient: {client}")
        print(f"Total requests: {len(rows)}")
        print(f"Accepted: {statuses[200]}")
        print(f"Rejected: {statuses[429]}")
        print(f"Other statuses: {len(rows) - statuses[200] - statuses[429]}")
        print(f"Instances: {dict(instances)}")
        print(f"Average latency: {avg_latency:.3f}s")
        print(f"Accepted per second: {statuses[200] / duration:.2f}")

        assert statuses[200] + statuses[429] == len(rows)

        if endpoint == "token-bucket":

            assert all(
                r[4] is not None
                and int(r[4]) >= 1
                for r in rows if r[1] == 429
            )

    print(f"\nTest duration: {duration:.2f}s")

    return results


token_results = run_test("token-bucket")

time.sleep(3)

semaphore_results = run_test("semaphore")