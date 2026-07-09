-- Gestión de empleados: schema completo
-- Dominio elegido por su frecuencia en entrevistas técnicas Java

-- Departamentos
CREATE TABLE departments (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(300),
    location    VARCHAR(100),
    -- Presupuesto anual del departamento
    annual_budget DECIMAL(15,2),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Empleados
CREATE TABLE employees (
    id          BIGSERIAL PRIMARY KEY,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    salary      DECIMAL(12,2) NOT NULL,
    -- Nivel del empleado en la organización
    level       VARCHAR(20) NOT NULL DEFAULT 'JUNIOR',
    hire_date   DATE NOT NULL,
    -- Empleado activo o dado de baja
    active      BOOLEAN NOT NULL DEFAULT TRUE,
    remote      BOOLEAN NOT NULL DEFAULT FALSE,
    -- FK al departamento
    department_id BIGINT REFERENCES departments(id),
    -- Campo para AuditingEntityListener (@CreatedBy / @LastModifiedBy)
    created_by  VARCHAR(100),
    modified_by VARCHAR(100),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Proyectos
CREATE TABLE projects (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(200) NOT NULL UNIQUE,
    description TEXT,
    status      VARCHAR(30) NOT NULL DEFAULT 'PLANNING',
    start_date  DATE,
    end_date    DATE,
    budget      DECIMAL(15,2),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Asignaciones empleado ↔ proyecto (@ManyToMany con campo extra: role)
CREATE TABLE employee_projects (
    employee_id BIGINT NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    project_id  BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    -- Rol del empleado en el proyecto
    role        VARCHAR(100) DEFAULT 'DEVELOPER',
    assigned_at TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (employee_id, project_id)
);

-- Habilidades técnicas
CREATE TABLE skills (
    id       BIGSERIAL PRIMARY KEY,
    name     VARCHAR(100) NOT NULL UNIQUE,
    -- Categoría: LANGUAGE, FRAMEWORK, TOOL, DATABASE, CLOUD
    category VARCHAR(50) NOT NULL
);

-- Tabla de unión empleado ↔ habilidades (@ManyToMany simple)
CREATE TABLE employee_skills (
    employee_id BIGINT NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    skill_id    BIGINT NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    -- Nivel de dominio: BASIC, INTERMEDIATE, ADVANCED, EXPERT
    proficiency VARCHAR(20) NOT NULL DEFAULT 'INTERMEDIATE',
    PRIMARY KEY (employee_id, skill_id)
);

-- Índices para búsquedas frecuentes
CREATE INDEX idx_employee_department ON employees(department_id);
CREATE INDEX idx_employee_salary     ON employees(salary);
CREATE INDEX idx_employee_hire_date  ON employees(hire_date);
CREATE INDEX idx_employee_active     ON employees(active);
CREATE INDEX idx_employee_level      ON employees(level);
