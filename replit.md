# MediSlot — Hospital Appointment Management System

A full-stack hospital management platform with role-based access for Admins, Doctors, and Patients — covering appointment booking, prescriptions, and dashboards.

## Run & Operate

- `pnpm --filter @workspace/api-server run dev` — run the API server (port 8080)
- `pnpm --filter @workspace/medislot run dev` — run the React frontend (port 25509)
- `pnpm run typecheck` — full typecheck across all packages
- `pnpm --filter @workspace/api-spec run codegen` — regenerate API hooks and Zod schemas from the OpenAPI spec
- `pnpm --filter @workspace/db run push` — push DB schema changes (dev only)
- Required env: `DATABASE_URL`, `SESSION_SECRET`

## Seed Accounts

| Role    | Email                          | Password     |
|---------|-------------------------------|--------------|
| Admin   | admin@medislot.com            | Admin@123    |
| Doctor  | sarah.johnson@medislot.com    | Doctor@123   |
| Doctor  | michael.chen@medislot.com     | Doctor@123   |
| Doctor  | priya.patel@medislot.com      | Doctor@123   |
| Patient | john@example.com              | Patient@123  |

New doctors added by admin get default password: `Doctor@123`

## Stack

- pnpm workspaces, Node.js 24, TypeScript 5.9
- Frontend: React + Vite, Tailwind CSS, shadcn/ui, Wouter router, TanStack Query
- API: Express 5 + express-session (PG-backed sessions)
- DB: PostgreSQL + Drizzle ORM
- Auth: bcrypt password hashing, server-side sessions via connect-pg-simple
- Validation: Zod (`zod/v4`), `drizzle-zod`
- API codegen: Orval (from OpenAPI spec)
- Build: esbuild (CJS bundle)

## Where things live

- `lib/api-spec/openapi.yaml` — source of truth for all API contracts
- `lib/db/src/schema/` — Drizzle table definitions (users, doctors, patients, appointments, prescriptions)
- `artifacts/api-server/src/routes/` — Express route handlers (auth, doctors, patients, appointments, prescriptions, stats)
- `artifacts/medislot/src/pages/` — React pages organized by role (admin/, doctor/, patient/)
- `artifacts/medislot/src/components/layout/` — shared sidebar + page layout
- `lib/api-client-react/src/generated/` — auto-generated TanStack Query hooks (do not edit)
- `lib/api-zod/src/generated/` — auto-generated Zod schemas (do not edit)

## Architecture decisions

- Contract-first API: OpenAPI spec defines the contract; Orval generates both the React Query hooks and Zod validation schemas automatically.
- Role-based auth via server-side sessions (not JWT) — session data stored in PostgreSQL via connect-pg-simple.
- Auth returns the profile row ID (doctor/patient table ID), not the users table ID — this lets query filters like `doctorId=X` map directly to profile IDs.
- Sidebar layout shared across all authenticated roles; nav items switch dynamically based on `user.role`.
- The `orval.config.ts` zod output uses `mode: "single"` to avoid barrel file conflicts with `mode: "split"` generating phantom `api.schemas` references.

## Product

- **Admin**: Dashboard with KPI stats, manage doctors (CRUD with modal), view all patients and appointments
- **Doctor**: Dashboard with today's schedule, approve/reject/complete appointments, write prescriptions
- **Patient**: Self-register, book appointments from doctor directory, view history, view prescriptions, update profile

## Gotchas

- The `session` table must exist before the API starts. If deploying fresh, run the SQL in `scripts/src/seed.mjs` comments, or the `connect-pg-simple` `createTableIfMissing` option handles it on first request.
- After running `pnpm --filter @workspace/api-spec run codegen`, manually ensure `lib/api-zod/src/index.ts` only exports `./generated/api` (not `./generated/api.schemas` which doesn't exist in single mode).
- Run `pnpm approve-builds` after install if bcrypt native bindings warn as "ignored".
- Always run `pnpm --filter @workspace/db run push` after schema changes.

## Pointers

- See the `pnpm-workspace` skill for workspace structure, TypeScript setup, and package details
