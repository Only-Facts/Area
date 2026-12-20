#!/usr/bin/env python3
import os
import re
from pathlib import Path
from secrets import token_urlsafe

root = Path(__file__).resolve().parents[2]
target = root / '.env'
content = (root / '.env.example').read_text(encoding='utf-8').replace('\r\n', '\n')
for key, size in (('DATABASE_PASSWORD', 32), ('JWT_SECRET', 48), ('CONNECTION_SECRET_KEY', 48)):
  content, count = re.subn(rf'^{key}=[ \t]*$', f'{key}={token_urlsafe(size)}', content, flags=re.MULTILINE)
  if count != 1:
    raise SystemExit(f'.env.example must contain exactly one empty {key}= line.')
try:
  descriptor = os.open(target, os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600)
except FileExistsError:
  raise SystemExit('.env already exists; refusing to overwrite or rotate credentials.')
with os.fdopen(descriptor, 'w', encoding='utf-8') as stream:
  stream.write(content)
print('Created .env with random local secrets. Do not commit this file.')
