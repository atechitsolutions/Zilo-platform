# Additional 25 modules — delivery changelog

Implemented in this increment:

- Added 25 module keys to the Spring Boot allow-list.
- Added 25 matching React workspace cards and module-specific input schemas.
- Added required-field validation for all 25 new modules.
- Added server-side numeric checks for amounts, inventory quantity, promotion metrics and listing quality scores.
- Added administrator-only creation/editing for sensitive operational configuration and investigation records.
- Reused the existing owner-scoped `module_records` persistence, listing, edit and allow-listed state-transition API.
- Added `verify-45-workflows.py` to ensure exactly 45 backend keys match 45 frontend forms.
- Preserved the original 20 workflow forms and adjusted their verifier to check backward compatibility.

## Verification performed in this environment

- Original 20 workflow consistency check: PASS.
- New 45-workflow backend/frontend/schema consistency check: PASS.
- AI service Python syntax compilation: PASS.
- ZIP archive integrity: PASS.
- Java Maven tests: NOT RUN (Maven is not installed in this environment).
- React production build: NOT RUN (frontend dependencies are not installed; a global TypeScript check cannot resolve React/Vite packages).
- Full database-backed integration/E2E tests: NOT RUN.

This is an expanded workflow-management implementation, not proof that all 45 end-user product capabilities from the original marketplace specification are fully production complete. Provider-backed and specialised subsystems remain listed in `docs/45-MODULE-IMPLEMENTATION.md` and `docs/DELIVERY-STATUS.md`.
