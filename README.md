# FixIt Campus

FixIt Campus is a system to report and manage maintenance issues on a school campus. Users report a fault from their phone (with a photo), technicians manage it from a web application, administrators control supplier invoices, and a Python service generates analytics charts.

Intermodular Project · 2nd year DAM (Multiplatform Application Development).

## Authors

- Julio César Góngora Vega
- Santiago Fernández Palomino

## Architecture

```
Android app (Kotlin) ──┐
                       ├──► Backend REST API (Java) ──► Database (SQL)
Web app (React) ───────┘            │
                                    ├──► Analytics service (Python) ──► PNG charts
Billing system (Odoo) ──────────────┘    (queries resolved incidents through the API)
```

| Component | Technology | Folder |
|---|---|---|
| Backend REST API | Java | `backend/` |
| Analytics service | Python | `analytics/` |
| Web application | React | `web/` |
| Mobile application | Kotlin (Android) | `android-app/` |
| Billing system | Odoo Community | `facturacion/` |
| Database scripts | SQL | `database/` |
| Initial data | CSV / JSON | `data/` |
| Design | Penpot, SVG, PDF | `design/` |
| Documentation | PDF / Markdown | `docs/` |

## User roles

| Role | Tool | What they can do |
|---|---|---|
| USER | Android app | Report a fault with a photo and follow the status of their own reports |
| TECHNICIAN | Web app | Manage incidents: assign, comment, change priority and status |
| ADMIN | Web app + Odoo | Everything above, plus supplier invoices and analytics |

## Test users

> Fictitious accounts for the demo. They will be created by the database load script.

| Role | Email | Password |
|---|---|---|
| USER | user@campus.edu | (to be defined) |
| TECHNICIAN | tech@campus.edu | (to be defined) |
| ADMIN | admin@campus.edu | (to be defined) |

## Installation and execution

> Work in progress. Each component will include its own instructions as it is developed.

1. Clone the repository:
   ```
   git clone https://github.com/<user>/fixit-campus.git
   ```
2. Copy `.env.example` to `.env` and fill in your own values. The real `.env` file is never uploaded.
3. Database: run the scripts in `database/`.
4. Backend: see `backend/README.md`.
5. Analytics service: see `analytics/README.md`.
6. Web app: see `web/README.md`.
7. Android app: see `android-app/README.md`.
8. Billing system: see `facturacion/README.md`.

## Deliverables (first milestone)

| Module | File |
|---|---|
| Interface Design | `design/FixIt_Campus_Guia_de_estilo.pdf`, `design/mockups/`, `design/wireframes/` |
| Sustainability | `docs/sostenibilidad/Informe_de_Sostenibilidad_FixIt_Campus.pdf` |
| Digitalisation | `docs/digitalizacion/Informe_de_Digitalizacion_FixIt_Campus.pdf` |
| Business Management Systems | `facturacion/Facturacion_proveedores_FixIt_Campus.pdf`, `data/proveedores.csv` |

## Security

- Only fictitious data and test accounts are used.
- Passwords, tokens and keys are never stored in the repository (see `.env.example` and `.gitignore`).
