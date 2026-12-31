"""Sample through Nginx every half second, including during replacement."""
import csv
import http.client
import threading
import time
import urllib.error
import urllib.request


class Monitor:
    def __init__(self, url):
        self.url = url
        self.rows = []
        self.done = threading.Event()
        self.worker = threading.Thread(target=self.sample)

    def sample(self):
        due = time.monotonic()
        while not self.done.wait(max(0, due - time.monotonic())):
            start = time.monotonic()
            stamp = time.time()
            try:
                with urllib.request.urlopen(self.url, timeout=0.4) as response:
                    response.read()
                    status = response.status
            except urllib.error.HTTPError as error:
                status = error.code
            except (OSError, http.client.HTTPException) as error:
                status = type(error).__name__
            self.rows.append((stamp, status, time.monotonic() - start))
            due += 0.5

    def start(self):
        self.worker.start()
        time.sleep(1)
        self.started = time.monotonic()

    def finish(self):
        elapsed = time.monotonic() - self.started
        time.sleep(1)
        self.done.set()
        self.worker.join()
        with open('downtime.csv', 'w', newline='') as output:
            writer = csv.writer(output)
            writer.writerow(('unix_seconds', 'status', 'duration_seconds'))
            writer.writerows(self.rows)
        failures = [t for t, status, _ in self.rows if status != 200]
        total = len(self.rows)
        print(f'2 Hz, timeout 0.4s, {total} samples, {len(failures)} failures '
              f'({100 * len(failures) / total:.2f}%), deployment {elapsed:.3f}s')
        if failures:
            recovered = next((t for t, s, _ in self.rows if s == 200 and t > failures[-1]), None)
            if recovered:
                print(f'Outage window {failures[0]} to {recovered}: {recovered-failures[0]:.3f}s')
            else:
                print('No subsequent successful sample')
        else:
            print('No failures observed at 0.5s resolution')
