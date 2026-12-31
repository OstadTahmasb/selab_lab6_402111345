"""Deploy on an empty runner, optionally restoring a known release first."""
import json
import os
import subprocess
import time
import urllib.request
from pathlib import Path

from probe import Monitor

API = 'http://127.0.0.1:' + os.getenv('HTTP_PORT', '8080') + '/api/'
IDENTITY = API + 'whoami'
COMPOSE = ['docker', 'compose', '-f', 'docker-compose.prod.yml']


def compose(settings, *args, capture=False, timeout=180):
    return subprocess.run([*COMPOSE, *args], env={**os.environ, **settings},
                          check=True, text=True, timeout=timeout,
                          stdout=subprocess.PIPE if capture else None).stdout


def request(path, data=None):
    body = json.dumps(data).encode() if data else None
    req = urllib.request.Request(API + path, body, {
        'X-Demo-User-Id': '1', 'Content-Type': 'application/json'})
    with urllib.request.urlopen(req, timeout=4) as response:
        payload = json.load(response)
        print(req.get_method(), path, response.status, payload)
        if response.status != 200:
            raise RuntimeError('Unexpected HTTP status')
        return payload


def wait_ready(settings, count):
    deadline = time.monotonic() + 100
    while time.monotonic() < deadline:
        ids = compose(settings, 'ps', '-aq', 'backend', capture=True, timeout=8).split()
        statuses = subprocess.check_output(
            ['docker', 'inspect', '-f', '{{.Name}} {{.State.Health.Status}}', *ids],
            text=True, timeout=8).splitlines() if ids else []
        print('Readiness:', statuses)
        if len(statuses) == count and all(s.endswith(' healthy') for s in statuses):
            return
        time.sleep(2)
    raise RuntimeError(f'Expected {count} healthy backends before deadline')


def install(settings, record=None):
    print('Starting', settings['VERSION'], 'database host', settings['DB_HOST'])
    if record is None:
        compose(settings, 'up', '-d', '--wait', 'db')
        # Let one replica initialize the schema and seed rows before scaling.
        compose(settings, 'up', '-d', '--no-deps', 'backend')
        wait_ready(settings, 1)
    else:
        compose(settings, 'stop', 'backend')
    compose(settings, 'up', '-d', '--no-deps', '--scale', 'backend=3', 'backend')
    wait_ready(settings, 3)
    compose(settings, 'up', '-d', '--no-deps', 'nginx')
    for attempt in range(10):
        try:
            identity = request('whoami')
            break
        except OSError:
            if attempt == 9:
                raise
            time.sleep(1)
    if identity.get('version') != settings['VERSION'] or not identity.get('instanceId'):
        raise RuntimeError('Wrong release at proxy')
    for _ in range(5):
        peer = request('whoami')
        if peer.get('version') != settings['VERSION'] or not peer.get('instanceId'):
            raise RuntimeError('Inconsistent release behind proxy')
    if record is None:
        record = {'code': 'LAB' + str(time.time_ns())[-15:], 'title': 'Deployment check'}
        record['id'] = request('courses', record)['id']
    actual = request('courses/' + str(record['id']))
    if any(actual.get(k) != v for k, v in record.items()):
        raise RuntimeError('Saved course changed')
    print('Healthy release:', settings['VERSION'])
    return record


def main():
    previous = os.getenv('PREVIOUS_VERSION')
    target = {'VERSION': os.environ['VERSION'], 'DB_HOST': os.getenv('TARGET_DB') or 'db'}
    if not previous:
        try:
            compose(target, 'pull')
            install(target)
        except Exception:
            print('Initial deployment failed. No healthy version to restore.')
            raise
        return

    healthy = {'VERSION': previous, 'DB_HOST': 'db'}
    compose(healthy, 'pull')
    record = install(healthy)
    Path('healthy.json').write_text(json.dumps(healthy))
    compose(target, 'pull', 'backend', 'nginx')
    monitor = Monitor(IDENTITY)
    monitor.start()
    try:
        install(target, record)
    except Exception as error:
        print('Deployment failed:', error, 'Starting rollback')
        try:
            install(json.loads(Path('healthy.json').read_text()), record)
        except Exception as rollback:
            print('Rollback FAILED:', rollback)
            raise
        print('Rollback succeeded. Deployment remains failed.')
        raise
    else:
        Path('healthy.json').write_text(json.dumps(target))
    finally:
        monitor.finish()


if __name__ == '__main__':
    main()
