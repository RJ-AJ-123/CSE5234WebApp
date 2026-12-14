"""Preview or apply the Tessera catalog using a temporary Lambda in inventory's VPC.

Requires AWS CLI login and PyMySQL installed in --packages-dir. Default is read-only.
Credentials stay in memory or a short-lived local config file; never logged or committed.
"""
import argparse
import json
import os
import shutil
import subprocess
import tempfile
import time
import urllib.request
import zipfile
from pathlib import Path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apply', action='store_true')
    parser.add_argument('--profile', default='cse5234')
    parser.add_argument('--region', default='us-east-2')
    parser.add_argument('--packages-dir', type=Path, required=True)
    parser.add_argument('--report', type=Path, required=True)
    args = parser.parse_args()
    base = ['aws', '--profile', args.profile, '--region', args.region, '--output', 'json', '--no-cli-pager']
    def aws(*command):
        result = subprocess.run([*base, *command], capture_output=True, text=True, encoding='utf-8')
        if result.returncode:
            raise RuntimeError(result.stderr.strip())
        return json.loads(result.stdout) if result.stdout.strip() else None

    account = aws('sts', 'get-caller-identity')['Account']
    expected = os.environ.get('AWS_ACCOUNT_ID')
    if not expected:
        raise RuntimeError('Set AWS_ACCOUNT_ID to the team account ID; nothing changed.')
    if account != expected:
        raise RuntimeError('Wrong AWS account; nothing changed.')
    source = aws('lambda', 'get-function-configuration', '--function-name', 'inventory-management')
    function_name = f'tessera-catalog-import-{int(time.time())}'
    created = False
    with tempfile.TemporaryDirectory(prefix='tessera-import-') as temp:
        directory = Path(temp)
        package = directory / 'package'
        package.mkdir()
        shutil.copytree(args.packages_dir / 'pymysql', package / 'pymysql')
        here = Path(__file__).resolve().parent
        shutil.copy2(here / 'catalog_import_handler.py', package / 'catalog_import_handler.py')
        shutil.copy2(here.parent / 'catalog' / 'tessera-products.json', package / 'tessera-products.json')
        urllib.request.urlretrieve('https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem',
                                   package / 'global-bundle.pem')
        archive = directory / 'package.zip'
        with zipfile.ZipFile(archive, 'w', zipfile.ZIP_DEFLATED) as output:
            for file in package.rglob('*'):
                if file.is_file() and '__pycache__' not in file.parts:
                    output.write(file, file.relative_to(package))
        config = {
            'FunctionName': function_name, 'Runtime': 'python3.13', 'Role': source['Role'],
            'Handler': 'catalog_import_handler.handler', 'Timeout': 60, 'MemorySize': 128,
            'Description': 'Temporary Tessera catalog import; removed after invocation',
            'VpcConfig': {k: source['VpcConfig'][k] for k in ('SubnetIds', 'SecurityGroupIds')},
            'Environment': {'Variables': {k: source['Environment']['Variables'][k]
                                          for k in ('DB_URL', 'DB_USERNAME', 'DB_PASSWORD')}},
        }
        config_path = directory / 'config.json'
        config_path.write_text(json.dumps(config), encoding='utf-8')
        try:
            aws('lambda', 'create-function', '--cli-input-json', f'file://{config_path}',
                '--zip-file', f'fileb://{archive}')
            created = True
            config_path.unlink()
            print(f'Temporary import function created: {function_name}', flush=True)
            aws('lambda', 'wait', 'function-active-v2', '--function-name', function_name)
            response = directory / 'response.json'
            metadata = aws('lambda', 'invoke', '--function-name', function_name,
                           '--cli-binary-format', 'raw-in-base64-out', '--payload',
                           json.dumps({'apply': args.apply}), str(response))
            result = json.loads(response.read_text(encoding='utf-8'))
            if metadata.get('FunctionError'):
                raise RuntimeError(json.dumps(result))
            args.report.parent.mkdir(parents=True, exist_ok=True)
            args.report.write_text(json.dumps(result, indent=2), encoding='utf-8')
            print(json.dumps(result, indent=2))
        finally:
            if created:
                aws('lambda', 'delete-function', '--function-name', function_name)
                print('Temporary import function deleted.', flush=True)
                try:
                    aws('logs', 'delete-log-group', '--log-group-name', f'/aws/lambda/{function_name}')
                except RuntimeError as error:
                    if 'ResourceNotFoundException' not in str(error):
                        print(f'Temporary log cleanup failed: {error}', flush=True)


if __name__ == '__main__':
    main()
