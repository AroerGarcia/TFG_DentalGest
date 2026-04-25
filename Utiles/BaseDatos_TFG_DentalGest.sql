-- USUARIOS (1)
CREATE TABLE IF NOT EXISTS usuario (
    id SERIAL PRIMARY KEY,
    codigo_usuario VARCHAR(20) UNIQUE NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    dni VARCHAR(15) UNIQUE NOT NULL,
    fecha_nacimiento DATE,
    edad INTEGER,
    sexo VARCHAR (20), 
    direccion VARCHAR(200),
    telefono VARCHAR(20),
    email VARCHAR(100),
    especialidad VARCHAR(50) NOT NULL,
    rol VARCHAR(50) NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(250) NOT NULL,
    activo BOOLEAN DEFAULT TRUE
);


-- PACIENTES (1)
CREATE TABLE IF NOT EXISTS paciente (
    id SERIAL PRIMARY KEY,
    codigo_paciente VARCHAR(20) UNIQUE NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    dni VARCHAR(15) UNIQUE NOT NULL,
    fecha_nacimiento DATE,
    edad INTEGER,
    sexo VARCHAR (20), 
    alergias VARCHAR (200), 
    telefono VARCHAR(20),
    email VARCHAR(100),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- CITAS (Relación 1:M)
CREATE TABLE IF NOT EXISTS cita (
    id SERIAL PRIMARY KEY,
    paciente_id INTEGER NOT NULL,
    doctora_id INTEGER NOT NULL,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    estado VARCHAR(50) NOT NULL,
    observaciones TEXT,
    
    CONSTRAINT fk_c_paciente FOREIGN KEY (paciente_id) REFERENCES paciente(id) ON DELETE CASCADE,
    CONSTRAINT fk_c_doctora FOREIGN KEY (doctora_id) REFERENCES usuario(id) ON DELETE restrict,
    
    CONSTRAINT chk_hora_valida CHECK (hora_fin > hora_inicio)
    
);


-- TRATAMIENTO (Relación 1:N)
CREATE TABLE IF NOT EXISTS tratamiento (
  id SERIAL PRIMARY KEY,
  nombre  VARCHAR(120) NOT NULL,
  descripcion  TEXT,
  precio  NUMERIC(10,2) NOT NULL CHECK (precio >= 0)
);


-- HISTORIAL (Relación 1:1) 
CREATE TABLE IF NOT EXISTS historial (
	id SERIAL PRIMARY KEY,
	paciente_id INTEGER NOT NULL,
    cita_id INTEGER NOT NULL,
    tratamiento_id INTEGER NOT NULL,
    pieza_dental VARCHAR(100) NOT NULL,
    observaciones TEXT,

    CONSTRAINT fk_h_paciente FOREIGN KEY (paciente_id) REFERENCES paciente(id) ON DELETE CASCADE,
    CONSTRAINT fk_h_cita FOREIGN KEY (cita_id) REFERENCES cita(id) ON DELETE CASCADE,
    CONSTRAINT fk_h_tratamiento FOREIGN KEY (tratamiento_id) REFERENCES tratamiento(id) ON DELETE CASCADE
);


-- PRESUPUESTO (Relación 1:M)
CREATE TABLE IF NOT EXISTS presupuesto (
    id SERIAL PRIMARY KEY,
    paciente_id INTEGER NOT NULL,
    fecha DATE DEFAULT CURRENT_DATE,
    observaciones  TEXT,
    total NUMERIC(10,2) NOT NULL CHECK (total >= 0),

    CONSTRAINT fk_pr_paciente FOREIGN KEY (paciente_id) REFERENCES paciente(id) ON DELETE CASCADE
);

-- PRESUPUESTO_TRATAMIENTO (tabla intermedia N:M)
CREATE TABLE IF NOT EXISTS presupuesto_tratamiento (
    id SERIAL PRIMARY KEY,
    presupuesto_id INTEGER NOT NULL,
    tratamiento_id INTEGER NOT NULL,
    pieza_dental VARCHAR(100) NOT NULL,
    observaciones TEXT,
    precio_aplicado NUMERIC(10,2) NOT NULL CHECK (precio_aplicado >= 0),

    CONSTRAINT fk_pt_presupuesto FOREIGN KEY (presupuesto_id) REFERENCES presupuesto(id) ON DELETE CASCADE,
    CONSTRAINT fk_pt_tratamiento FOREIGN KEY (tratamiento_id) REFERENCES tratamiento(id) ON DELETE CASCADE
);


-- FACTURA (1)
CREATE TABLE IF NOT EXISTS factura (
    id SERIAL PRIMARY KEY,
    presupuesto_id INTEGER NOT NULL,
    fecha DATE DEFAULT CURRENT_DATE,
    observaciones  TEXT,
    total NUMERIC(10,2) NOT NULL CHECK (total >= 0),
    estado_pago VARCHAR(50) NOT NULL,
    metodo_pago VARCHAR(50) NOT NULL,
    fecha_pago TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_f_presupuesto FOREIGN KEY (presupuesto_id) REFERENCES presupuesto(id) ON DELETE CASCADE
);

















