"""
Banco de pruebas de 4 modelos de datos para el motor de obligaciones.

Escenario: 3 sectores, 900 reglas con 2 versiones cada una y 50.000 empresas.
Consultas medidas:
  Q1  reglas vigentes de un sector en una fecha (lo que pide el motor para evaluar una empresa)
  Q2  empresas afectadas por un atributo sectorial (análisis de impacto de una regla nueva)
  Q3  añadir un atributo sectorial nuevo (coste de evolución del esquema)
  Q4  insertar una versión solapada (¿la BD protege la integridad?)
"""
import json
import random
import time

import psycopg

DSN = "dbname=dbmodels user=postgres password=postgres host=localhost"
SECTORS = ["SANIDAD", "HOSTELERIA", "TALLER"]
ATTRS = ["tiene_radiologia", "tiene_terraza", "gestiona_residuos", "tiene_empleados", "local_propio"]
N_COMPANIES = 50_000
RULES_PER_SECTOR = 300
random.seed(42)

SCHEMAS = {
    "M1_relacional_normalizado": """
        create table sector(id serial primary key, code text unique);
        create table rule(id serial primary key, code text unique, sector_id int references sector);
        create table rule_version(id serial primary key, rule_id int references rule,
            valid_from date not null, valid_to date, periodicity text);
        create table rule_condition(id serial primary key, rule_version_id int references rule_version,
            attribute text, operator text, value text);
        create table company(id serial primary key, sector_id int references sector, municipality text,
            tiene_radiologia bool, tiene_terraza bool, gestiona_residuos bool, tiene_empleados bool, local_propio bool);
        create index on rule(sector_id); create index on rule_version(rule_id, valid_from);
        create index on rule_condition(rule_version_id); create index on company(sector_id, tiene_radiologia);
    """,
    "M2_relacional_EAV": """
        create table sector(id serial primary key, code text unique);
        create table rule(id serial primary key, code text unique, sector_id int references sector);
        create table rule_version(id serial primary key, rule_id int references rule,
            valid_from date not null, valid_to date, periodicity text);
        create table rule_condition(id serial primary key, rule_version_id int references rule_version,
            attribute text, operator text, value text);
        create table company(id serial primary key, sector_id int references sector, municipality text);
        create table company_attribute(company_id int references company, key text, value text,
            primary key(company_id, key));
        create index on rule(sector_id); create index on rule_version(rule_id, valid_from);
        create index on rule_condition(rule_version_id); create index on company_attribute(key, value);
    """,
    "M3_hibrido_relacional_jsonb": """
        create table rule(id serial primary key, code text unique, sector_code text not null);
        create table rule_version(id serial primary key, rule_id int references rule not null,
            validity daterange not null, periodicity text not null,
            condition jsonb not null, schedule jsonb not null,
            exclude using gist (rule_id with =, validity with &&));
        create table company(id serial primary key, sector_code text not null, municipality text,
            attributes jsonb not null default '{}');
        create index on rule(sector_code); create index on rule_version using gist(validity);
        create index on company using gin(attributes jsonb_path_ops); create index on company(sector_code);
    """,
    "M4_documental_jsonb": """
        create table rule_doc(id serial primary key, doc jsonb not null);
        create table company_doc(id serial primary key, doc jsonb not null);
        create index on rule_doc using gin(doc jsonb_path_ops);
        create index on company_doc using gin(doc jsonb_path_ops);
    """,
}


def random_attrs():
    return {a: random.random() < 0.3 for a in ATTRS}


def load(model, cur):
    rules = [(f"{s}_{i}", s) for s in SECTORS for i in range(RULES_PER_SECTOR)]
    companies = [(random.choice(SECTORS), f"M{random.randint(1, 200)}", random_attrs()) for _ in range(N_COMPANIES)]
    cond = {"all": [{"attr": "tiene_empleados", "op": "eq", "value": True}]}
    sched = {"type": "QUARTERLY", "window": [1, 20]}

    if model.startswith(("M1", "M2")):
        cur.executemany("insert into sector(code) values (%s)", [(s,) for s in SECTORS])
        cur.execute("""insert into rule(code, sector_id) select r.code, s.id
                       from unnest(%s::text[], %s::text[]) r(code, sec) join sector s on s.code = r.sec""",
                    ([r[0] for r in rules], [r[1] for r in rules]))
        cur.execute("""insert into rule_version(rule_id, valid_from, valid_to, periodicity)
                       select id, date '2025-01-01', date '2026-12-31', 'QUARTERLY' from rule
                       union all select id, date '2027-01-01', null::date, 'QUARTERLY' from rule""")
        cur.execute("""insert into rule_condition(rule_version_id, attribute, operator, value)
                       select id, 'tiene_empleados', 'eq', 'true' from rule_version""")
        if model.startswith("M1"):
            with cur.copy("copy company(sector_id, municipality, tiene_radiologia, tiene_terraza, "
                          "gestiona_residuos, tiene_empleados, local_propio) from stdin") as cp:
                for s, m, a in companies:
                    cp.write_row((SECTORS.index(s) + 1, m, *[a[k] for k in ATTRS]))
        else:
            with cur.copy("copy company(sector_id, municipality) from stdin") as cp:
                for s, m, _ in companies:
                    cp.write_row((SECTORS.index(s) + 1, m))
            with cur.copy("copy company_attribute(company_id, key, value) from stdin") as cp:
                for i, (_, _, a) in enumerate(companies, start=1):
                    for k, v in a.items():
                        cp.write_row((i, k, str(v).lower()))
    elif model.startswith("M3"):
        cur.executemany("insert into rule(code, sector_code) values (%s, %s)", rules)
        cur.execute("""insert into rule_version(rule_id, validity, periodicity, condition, schedule)
                       select id, daterange('2025-01-01','2027-01-01'), 'QUARTERLY', %s::jsonb, %s::jsonb from rule
                       union all select id, daterange('2027-01-01', null), 'QUARTERLY', %s::jsonb, %s::jsonb from rule""",
                    (json.dumps(cond), json.dumps(sched)) * 2)
        with cur.copy("copy company(sector_code, municipality, attributes) from stdin") as cp:
            for s, m, a in companies:
                cp.write_row((s, m, json.dumps(a)))
    else:
        docs = [{"code": c, "sector": s, "versions": [
            {"from": "2025-01-01", "to": "2026-12-31", "condition": cond, "schedule": sched},
            {"from": "2027-01-01", "to": None, "condition": cond, "schedule": sched}]} for c, s in rules]
        cur.executemany("insert into rule_doc(doc) values (%s)", [(json.dumps(d),) for d in docs])
        with cur.copy("copy company_doc(doc) from stdin") as cp:
            for s, m, a in companies:
                cp.write_row((json.dumps({"sector": s, "municipality": m, "attributes": a}),))


QUERIES = {
    "M1": {
        "Q1": """select r.code, c.attribute, c.operator, c.value from rule r
                 join sector s on s.id = r.sector_id join rule_version v on v.rule_id = r.id
                 join rule_condition c on c.rule_version_id = v.id
                 where s.code = 'SANIDAD' and v.valid_from <= '2027-03-01'
                   and (v.valid_to is null or v.valid_to >= '2027-03-01')""",
        "Q2": "select count(*) from company where sector_id = 1 and tiene_radiologia",
        "Q3": "alter table company add column tiene_autoclave bool",
        "Q4": "insert into rule_version(rule_id, valid_from, valid_to, periodicity) values (1,'2026-06-01',null,'X')",
    },
    "M2": {
        "Q1": None,  # igual que M1
        "Q2": """select count(*) from company c join company_attribute a on a.company_id = c.id
                 where c.sector_id = 1 and a.key = 'tiene_radiologia' and a.value = 'true'""",
        "Q3": "-- sin DDL: basta insertar filas con key='tiene_autoclave'",
        "Q4": None,
    },
    "M3": {
        "Q1": """select r.code, v.condition, v.schedule from rule r join rule_version v on v.rule_id = r.id
                 where r.sector_code = 'SANIDAD' and v.validity @> date '2027-03-01'""",
        "Q2": """select count(*) from company where sector_code = 'SANIDAD'
                 and attributes @> '{"tiene_radiologia": true}'""",
        "Q3": "-- sin DDL: el atributo nuevo vive en attributes jsonb (validado en la app por el sector pack)",
        "Q4": "insert into rule_version(rule_id, validity, periodicity, condition, schedule) "
              "values (1, daterange('2026-06-01', null), 'X', '{}', '{}')",
    },
    "M4": {
        "Q1": """select doc->>'code', v from rule_doc, jsonb_array_elements(doc->'versions') v
                 where doc @> '{"sector":"SANIDAD"}' and (v->>'from')::date <= '2027-03-01'
                   and coalesce((v->>'to')::date, 'infinity') >= '2027-03-01'""",
        "Q2": """select count(*) from company_doc
                 where doc @> '{"sector":"SANIDAD","attributes":{"tiene_radiologia":true}}'""",
        "Q3": "-- sin DDL",
        "Q4": """update rule_doc set doc = jsonb_set(doc, '{versions}', doc->'versions' ||
                 '[{"from":"2026-06-01","to":null}]') where id = 1""",
    },
}


def timed(cur, sql, runs=20):
    """Ejecuta la consulta varias veces y devuelve la mediana en ms."""
    samples = []
    for _ in range(runs):
        t = time.perf_counter()
        cur.execute(sql)
        if cur.description:
            cur.fetchall()
        samples.append((time.perf_counter() - t) * 1000)
    return sorted(samples)[runs // 2]


def run(model):
    key = model[:2]
    q = {k: v or QUERIES["M1"][k] for k, v in QUERIES[key].items()}
    with psycopg.connect(DSN, autocommit=True) as conn, conn.cursor() as cur:
        cur.execute("drop schema if exists bench cascade; create schema bench; set search_path = bench, public")
        cur.execute(SCHEMAS[model])
        t = time.perf_counter()
        load(model, cur)
        load_s = time.perf_counter() - t
        cur.execute("analyze")
        cur.execute("select pg_size_pretty(sum(pg_total_relation_size(c.oid))) from pg_class c "
                    "join pg_namespace n on n.oid = c.relnamespace where n.nspname = 'bench' and c.relkind = 'r'")
        size = cur.fetchone()[0]
        q1, q2 = timed(cur, q["Q1"]), timed(cur, q["Q2"])
        ddl = "sí (ALTER TABLE)" if q["Q3"].startswith("alter") else "no"
        try:
            cur.execute(q["Q4"])
            overlap = "NO: aceptó una versión solapada"
        except psycopg.errors.ExclusionViolation:
            overlap = "SÍ: la BD rechaza el solape (EXCLUDE)"
        return {"modelo": model, "carga_s": round(load_s, 2), "tamaño": size, "Q1_ms": round(q1, 2),
                "Q2_ms": round(q2, 2), "Q3_ddl_por_atributo": ddl, "Q4_integridad_versiones": overlap}


if __name__ == "__main__":
    results = [run(m) for m in SCHEMAS]
    for r in results:
        print(json.dumps(r, ensure_ascii=False))
    json.dump(results, open("/home/claude/dbmodels/results.json", "w"), ensure_ascii=False, indent=2)
