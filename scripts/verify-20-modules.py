#!/usr/bin/env python3
"""Static consistency checks for the 20 workflow module registry and UI."""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
backend = (root / 'backend/src/main/java/in/bazaar/modules/ModuleWorkflowController.java').read_text()
frontend = (root / 'frontend/src/App.tsx').read_text()
expected = {
'saved-searches','price-alerts','reviews','verification-requests','business-accounts',
'business-employees','rental-bookings','exchange-requests','video-inspections','promotion-orders',
'subscriptions','contact-events','support-tickets','comparison-lists','notification-devices',
'notification-preferences','moderation-appeals','listing-media','inspection-notes','seller-leads'
}
backend_set = set(re.findall(r'"([a-z]+(?:-[a-z]+)*)"', backend.split('private static final Set<String> ADMIN_ROLES')[0]))
frontend_set = set(re.findall(r"\['([a-z]+(?:-[a-z]+)*)'", frontend.split('const moduleFields')[0]))
assert expected.issubset(backend_set), f'Backend registry missing original workflows: {expected-backend_set}'
assert expected.issubset(frontend_set), f'Frontend registry missing original workflows: {expected-frontend_set}'
for slug in expected:
    assert f'Map.entry("{slug}"' in backend, f'Missing server validation for {slug}'
    assert f"'{slug}':" in frontend, f'Missing UI form for {slug}'
print(f'PASS: original {len(expected)} workflows remain present across backend registry, validation rules and frontend forms.')
