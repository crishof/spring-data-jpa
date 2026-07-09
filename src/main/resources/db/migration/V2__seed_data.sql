-- Datos iniciales: 6 departamentos, 24 empleados, 6 proyectos, 10 habilidades
-- La variedad de salarios, fechas y flags permite probar todos los filtros

INSERT INTO departments (name, description, location, annual_budget) VALUES
  ('Engineering',        'Desarrollo de software y arquitectura',     'Madrid',        500000.00),
  ('Product',            'Gestión de producto y roadmap',             'Barcelona',     300000.00),
  ('Marketing',          'Estrategia de marketing digital',           'Madrid',        200000.00),
  ('Human Resources',    'Gestión del talento y cultura',             'Remote',        150000.00),
  ('Finance',            'Control financiero y contabilidad',         'Valencia',      250000.00),
  ('Sales',              'Ventas y desarrollo de negocio',            'Sevilla',       280000.00);

INSERT INTO employees
  (first_name, last_name, email, salary, level, hire_date, active, remote, department_id)
VALUES
  -- Engineering (dept 1)
  ('Alice',   'Johnson',   'alice.johnson@company.com',   85000, 'SENIOR',    '2019-03-15', true,  true,  1),
  ('Bob',     'Smith',     'bob.smith@company.com',       72000, 'MID',       '2020-06-01', true,  false, 1),
  ('Carol',   'Williams',  'carol.williams@company.com',  95000, 'LEAD',      '2018-01-10', true,  true,  1),
  ('David',   'Brown',     'david.brown@company.com',     55000, 'JUNIOR',    '2022-09-01', true,  false, 1),
  ('Emma',    'Davis',     'emma.davis@company.com',      78000, 'MID',       '2021-02-14', true,  true,  1),
  -- Product (dept 2)
  ('Frank',   'Miller',    'frank.miller@company.com',    80000, 'SENIOR',    '2019-11-20', true,  false, 2),
  ('Grace',   'Wilson',    'grace.wilson@company.com',    68000, 'MID',       '2021-05-03', true,  true,  2),
  ('Henry',   'Moore',     'henry.moore@company.com',     90000, 'LEAD',      '2017-08-15', true,  false, 2),
  -- Marketing (dept 3)
  ('Iris',    'Taylor',    'iris.taylor@company.com',     58000, 'MID',       '2020-12-01', true,  true,  3),
  ('Jack',    'Anderson',  'jack.anderson@company.com',   45000, 'JUNIOR',    '2023-03-20', true,  false, 3),
  ('Kate',    'Thomas',    'kate.thomas@company.com',     70000, 'SENIOR',    '2019-07-08', true,  true,  3),
  -- Human Resources (dept 4)
  ('Liam',    'Jackson',   'liam.jackson@company.com',    62000, 'MID',       '2021-01-15', true,  false, 4),
  ('Mia',     'White',     'mia.white@company.com',       75000, 'SENIOR',    '2018-10-22', true,  true,  4),
  -- Finance (dept 5)
  ('Noah',    'Harris',    'noah.harris@company.com',     82000, 'SENIOR',    '2020-04-05', true,  false, 5),
  ('Olivia',  'Martin',    'olivia.martin@company.com',   67000, 'MID',       '2021-09-10', true,  false, 5),
  ('Paul',    'Garcia',    'paul.garcia@company.com',     48000, 'JUNIOR',    '2022-11-28', false, false, 5),
  -- Sales (dept 6)
  ('Quinn',   'Martinez',  'quinn.martinez@company.com',  71000, 'MID',       '2020-08-17', true,  false, 6),
  ('Rachel',  'Robinson',  'rachel.robinson@company.com', 88000, 'SENIOR',    '2018-05-30', true,  false, 6),
  ('Sam',     'Clark',     'sam.clark@company.com',       52000, 'JUNIOR',    '2023-01-09', true,  false, 6),
  ('Tina',    'Rodriguez', 'tina.rodriguez@company.com',  96000, 'LEAD',      '2016-03-14', true,  true,  6),
  -- Sin departamento asignado (para demo de LEFT JOIN y nulls)
  ('Uma',     'Lewis',     'uma.lewis@company.com',       60000, 'MID',       '2021-06-01', true,  true,  NULL),
  ('Victor',  'Lee',       'victor.lee@company.com',      43000, 'JUNIOR',    '2023-07-15', false, false, NULL),
  ('Wendy',   'Walker',    'wendy.walker@company.com',    77000, 'SENIOR',    '2019-04-22', true,  false, 1),
  ('Xavier',  'Hall',      'xavier.hall@company.com',     64000, 'MID',       '2020-10-30', true,  true,  2);

INSERT INTO skills (name, category) VALUES
  ('Java',           'LANGUAGE'),
  ('Python',         'LANGUAGE'),
  ('TypeScript',     'LANGUAGE'),
  ('Spring Boot',    'FRAMEWORK'),
  ('React',          'FRAMEWORK'),
  ('PostgreSQL',     'DATABASE'),
  ('Docker',         'TOOL'),
  ('Kubernetes',     'TOOL'),
  ('AWS',            'CLOUD'),
  ('Apache Kafka',   'FRAMEWORK');

INSERT INTO employee_skills (employee_id, skill_id, proficiency) VALUES
  (1, 1, 'EXPERT'), (1, 4, 'EXPERT'), (1, 6, 'ADVANCED'), (1, 7, 'INTERMEDIATE'),
  (2, 1, 'ADVANCED'), (2, 4, 'ADVANCED'), (2, 6, 'INTERMEDIATE'),
  (3, 1, 'EXPERT'), (3, 4, 'EXPERT'), (3, 9, 'ADVANCED'), (3, 10, 'ADVANCED'),
  (4, 1, 'BASIC'), (4, 4, 'BASIC'),
  (5, 1, 'ADVANCED'), (5, 2, 'INTERMEDIATE'), (5, 5, 'BASIC'),
  (6, 2, 'ADVANCED'), (6, 5, 'ADVANCED'), (6, 3, 'INTERMEDIATE'),
  (7, 3, 'ADVANCED'), (7, 5, 'EXPERT'),
  (8, 2, 'EXPERT'), (8, 5, 'ADVANCED'), (8, 9, 'ADVANCED');

INSERT INTO projects (name, description, status, start_date, end_date, budget) VALUES
  ('Platform Migration',   'Migración a microservicios',     'IN_PROGRESS', '2024-01-15', '2024-12-31', 150000.00),
  ('Mobile App v2',        'Nueva versión de la app móvil',  'PLANNING',    '2024-06-01', '2025-02-28',  80000.00),
  ('Data Platform',        'Plataforma de analytics',        'IN_PROGRESS', '2023-09-01', '2024-09-30', 200000.00),
  ('CRM Integration',      'Integración con Salesforce',     'COMPLETED',   '2023-01-01', '2023-12-31',  60000.00),
  ('Security Audit',       'Auditoría de seguridad anual',   'IN_PROGRESS', '2024-03-01', '2024-05-31',  30000.00),
  ('Employee Portal',      'Portal interno de RRHH',         'PLANNING',    '2024-07-01', '2024-12-31',  45000.00);

INSERT INTO employee_projects (employee_id, project_id, role) VALUES
  (1, 1, 'TECH_LEAD'), (2, 1, 'DEVELOPER'), (3, 1, 'ARCHITECT'), (5, 1, 'DEVELOPER'),
  (3, 3, 'TECH_LEAD'), (1, 3, 'DEVELOPER'), (5, 3, 'DEVELOPER'),
  (6, 2, 'PRODUCT_MANAGER'), (7, 2, 'ANALYST'), (8, 2, 'TECH_LEAD'),
  (1, 5, 'DEVELOPER'), (14, 5, 'ANALYST'),
  (12, 6, 'PROJECT_MANAGER'), (13, 6, 'ANALYST');
