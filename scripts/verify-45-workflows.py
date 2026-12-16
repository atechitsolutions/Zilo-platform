from pathlib import Path
import re, sys
root=Path(__file__).resolve().parents[1]
java=(root/'backend/src/main/java/in/bazaar/modules/ModuleWorkflowController.java').read_text()
ui=(root/'frontend/src/App.tsx').read_text()
keys=re.search(r'MODULES=Set\.of\((.*?)\n \);',java,re.S).group(1)
backend=set(re.findall(r'"([a-z][a-z0-9-]+)"',keys))
ui_block=re.search(r'const workspaceModules=\[(.*?)\n\] as const;',ui,re.S).group(1)
frontend=set(re.findall(r"\['([a-z][a-z0-9-]+)'",ui_block))
required_block=re.search(r'Map<String,List<String>> required=Map\.ofEntries\((.*?)\n  \);',java,re.S).group(1)
required=set(re.findall(r'Map\.entry\("([a-z][a-z0-9-]+)"',required_block))
errors=[]
if len(backend)!=45: errors.append(f'Backend registry has {len(backend)} modules, expected 45')
if len(frontend)!=45: errors.append(f'Frontend workspace has {len(frontend)} modules, expected 45')
if backend!=frontend:
    errors.append('Backend/frontend module mismatch: backend-only='+str(sorted(backend-frontend))+' frontend-only='+str(sorted(frontend-backend)))
if not required.issubset(backend): errors.append('Required-field rules refer to unknown module(s)')
for slug in backend:
    if ("\'"+slug+"\':[{") not in ui and ("\""+slug+"\":[") not in ui:
        errors.append(f'Missing UI field schema for {slug}')
if errors:
    print('\n'.join(errors)); sys.exit(1)
print('PASS: 45 module keys match across Java API and React workspace; every module has a UI field schema; required-field rules are valid.')
