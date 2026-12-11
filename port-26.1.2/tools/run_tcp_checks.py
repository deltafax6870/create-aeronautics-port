#!/usr/bin/env python3
"""Run the actual prepared NeoForge server/client commands on ephemeral loopback TCP."""
from pathlib import Path
import argparse, hashlib, json, os, re, signal, subprocess, time, uuid

parser = argparse.ArgumentParser()
parser.add_argument('--timeout', type=int, default=600)
parser.add_argument('--record-dir', type=Path)
args = parser.parse_args()
profile = Path(__file__).resolve().parents[1]
project = profile.parent
logdir = project / '.port-logs'
logdir.mkdir(exist_ok=True)
run_id = uuid.uuid4().hex
started = time.monotonic()
processes = []
logs = []

def fingerprint():
    paths = subprocess.check_output(['git','ls-files','--cached','--others','--exclude-standard','-z'],cwd=project).split(b'\0')
    digest = hashlib.sha256()
    for raw in sorted(set(paths)):
        if not raw: continue
        path = project / raw.decode()
        if path.is_file() and (path.suffix in {'.java','.gradle','.properties','.toml','.json','.cfg'} or 'resources' in path.parts):
            digest.update(raw+b'\0'+path.read_bytes()+b'\0')
    return digest.hexdigest()

source_hash = fingerprint()

def launch(side):
    definition = profile / '.local' / ('tcp-'+side+'-launch.json')
    descriptor = json.loads(definition.read_text())
    cwd = Path(descriptor['cwd']).resolve()
    expected = (profile / '.local' / ('full-'+side)).resolve()
    if cwd != expected: raise RuntimeError('Game command points outside its disposable directory')
    command = descriptor['command']
    if not Path(command[0]).name.startswith('java') or 'net.neoforged.devlaunch.Main' not in command:
        raise RuntimeError('Prepared command is not the expected native NeoForge launcher')
    marker = '-Dportedmod.fixtureRun=aeronautics-tcp-'+side+'-'+run_id
    command.insert(command.index('net.neoforged.devlaunch.Main'),marker)
    path = logdir / ('tcp-'+side+'-'+run_id+'.log')
    handle = path.open('wb')
    process = subprocess.Popen(command,cwd=cwd,stdout=handle,stderr=subprocess.STDOUT,start_new_session=True)
    processes.append((process,handle))
    logs.append(path)
    return process

server_root = profile / '.local/full-server'
client_root = profile / '.local/full-client'
settings = (server_root/'server.properties').read_text()
properties = dict(line.split('=',1) for line in settings.splitlines() if '=' in line and not line.lstrip().startswith('#'))
if properties.get('server-ip') != '127.0.0.1' or properties.get('server-port') != '0':
    raise SystemExit('Dedicated fixture must bind only ephemeral loopback')
for path in [server_root/'tcp-port.txt',server_root/'tcp-scene.properties',server_root/'tcp-server-checks.passed',client_root/'full-client-checks.passed']:
    path.unlink(missing_ok=True)
passed = False
reason = None
try:
    server = launch('server')
    deadline = started + args.timeout
    while not (server_root/'tcp-port.txt').is_file():
        if server.poll() is not None: raise RuntimeError('Dedicated server exited before its listener was ready')
        if time.monotonic()>deadline: raise TimeoutError('Dedicated startup timeout')
        time.sleep(1)
    print('Real dedicated loopback TCP listener ready; starting native client',flush=True)
    client = launch('client')
    while client.poll() is None:
        if server.poll() is not None and not (server_root/'tcp-server-checks.passed').is_file():
            raise RuntimeError('Dedicated server stopped before validating the production request')
        if any("Couldn't connect to server" in path.read_text(errors='replace') for path in logs[1:]):
            raise RuntimeError('Native TCP client could not connect to the fixture listener')
        if time.monotonic()>deadline: raise TimeoutError('Dedicated/client TCP validation timeout')
        time.sleep(1)
    if client.returncode != 0: raise RuntimeError('Native TCP client failed')
    server.wait(timeout=45)
    if server.returncode != 0: raise RuntimeError('Native TCP server failed')
    if not (server_root/'tcp-server-checks.passed').is_file() or not (client_root/'full-client-checks.passed').is_file():
        raise RuntimeError('Native TCP checks did not write both verified markers')
    passed = True
except BaseException as error:
    reason = type(error).__name__ + ": " + str(error)
finally:
    for process,handle in processes:
        if process.poll() is None:
            os.killpg(process.pid,signal.SIGTERM)
            try: process.wait(timeout=10)
            except subprocess.TimeoutExpired: os.killpg(process.pid,signal.SIGKILL);process.wait()
        handle.close()
record = dict(project='aeronautics',check='real_tcp',run_id=run_id,result='passed' if passed else 'failed',reason=reason,
              elapsed_seconds=round(time.monotonic()-started,3),source_input_sha256=source_hash,source_input_sha256_at_finish=fingerprint(),
              display_mode=os.environ.get('PORT_TEST_DISPLAY_MODE','desktop'),logs=[path.name for path in logs],
              log_sha256={path.name:hashlib.sha256(path.read_bytes()).hexdigest() for path in logs})
record['inputs_stable'] = record['source_input_sha256']==record['source_input_sha256_at_finish']
with (logdir/'tcp-run-history.jsonl').open('a') as handle:handle.write(json.dumps(record)+'\n')
if args.record_dir:
    args.record_dir.mkdir(parents=True,exist_ok=True)
    with (args.record_dir/'port-tcp-run-history.jsonl').open('a') as handle:handle.write(json.dumps(record)+'\n')
    for path in logs:
        text = re.sub(re.escape(str(Path.home())), '<home>', path.read_text(errors='replace'))
        (args.record_dir/('aeronautics-'+path.name)).write_text(text)
print(json.dumps(record),flush=True)
raise SystemExit(0 if passed else 1)
