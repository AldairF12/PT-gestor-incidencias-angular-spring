import os
import ast

def fix_file(path):
    if 'node_modules' in path or '.git' in path or '__pycache__' in path: return
    if not os.path.isfile(path): return
    try:
        with open(path, 'r', encoding='utf-8') as f:
            content = f.read()
    except Exception:
        return
        
    if content.startswith('"') and (content.endswith('"') or content.endswith('"\n')):
        try:
            fixed = ast.literal_eval(content.strip())
            with open(path, 'w', encoding='utf-8') as f:
                f.write(fixed)
            print('Fixed:', path)
        except Exception as e:
            pass

for root, dirs, files in os.walk(r'c:\Users\Hp\Documents\dev\Otros\PT Gestor de incidencias\frontend'):
    for f in files:
        fix_file(os.path.join(root, f))
