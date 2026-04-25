--USUARIO
INSERT INTO usuario (codigo_usuario, nombre, dni, fecha_nacimiento, edad, sexo, direccion, telefono, email, especialidad, rol, username, password_hash, activo)
values
('A_12345678A', 'Administradora1', '12345678A', '1976-05-06', 50, 'MUJER', 'C/ Clinica, 1', '91 919 19 19', 'clinicadental@dentally.com', 'ADMINISTRACION', 'ADMINISTRADOR_A', 'A_12345678A', '$2a$10$baOBwCenjfcw78Y8q0b96eId6KzYKrPH/ipj4N8e5PVyli5vNWRGC', true),
('S_23456789B', 'Secretaria2', '23456789B', '1981-03-18', 45, 'MUJER', 'C/ Entrada2, 2', '91 222 22 22', 'entrada2.dental@dentally.com', 'SECRETARIADO', 'SECRETARIO_A', 'S_23456789B', '$2a$10$QTmOU/Y9fTrvzzwmiqtUs.i.GmDdTetxpjKF414YKfHHqw.mob5hC', true),
('D_34567890C', 'Doctora3', '34567890C', '1985-01-26', 41, 'MUJER', 'C/ Consulta3, 3', '91 333 33 33', 'consulta3.dental@dentally.com', 'DENTISTA_GENERAL', 'DOCTOR_A', 'D_34567890C', '$2a$10$yrl5g12NKOdBULCosXoLR.xMvgNSHI7C0orN0hfoX6JVlHYV47mBy', true),
('D_45678901D', 'Doctora4', '45678901D', '1990-11-12', 26, 'MUJER', 'C/ Consulta4, 4', '91 444 44 44', 'consulta4.dental@dentally.com', 'ENDODONCIA', 'DOCTOR_A', 'D_45678901D', '$2a$10$TCf/lQK9jek5hhXLmcNBken4Puqw9yU.tWl7BJ1MBQB/Xj7c8aCke', true),
('D_56789012E', 'Doctor5', '56789012E', '1994-09-16', 32, 'HOMBRE', 'C/ Consulta5, 5', '91 555 55 55', 'consulta5.dental@dentally.com', 'DENTISTA_GENERAL', 'DOCTOR_A', 'D_56789012E', '$2a$10$y2eZCXFZCzO1rzVhborhTeFp/pBrQ1mrqFrIIP25kjBWPzQCEzbR6', false),
('D_67890123F', 'Doctora6', '67890123F', '1991-08-22', 35, 'OTROS', 'C/ Consulta6, 6', '91 666 66 66', 'consulta6.dental@dentally.com', 'ODONTOPEDIATRIA', 'DOCTOR_A', 'D_67890123F', '$2a$10$3ZPon7EbdbxeXPYaiMmmPe7hmqJ6UajKPc.o.NFl3SdiY3RtMdhEW', true);



--PACIENTE
INSERT INTO paciente (codigo_paciente, nombre, dni, fecha_nacimiento, edad, sexo, alergias, telefono, email)
VALUES
('P_11111111A', 'Maria Martin', '11111111A', '1977-08-08', 49, 'MUJER', 'Huevo', '611 11 11 11', 'maria.martin@gmail.com'),
('P_22222222B', 'Jose Jimenez', '22222222B', '1996-05-01', 30, 'HOMBRE', 'NO', '622 22 22 22', 'jose.jimenez@gmail.com'),
('P_33333333C', 'Ana Amador', '33333333C', '2003-11-20', 23, 'MUJER', 'Cacahuetes', '633 33 33 33', 'ana.amador@gmail.com'),
('P_44444444D', 'Pedro Pescador', '44444444D', '1995-05-05', 31, 'HOMBRE', 'NO', '644 44 44 44', 'pedro.pescador@gmail.com'),
('P_55555555E', 'Rosa Rojas', '55555555E', '1976-01-06', 50, 'MUJER', 'NO', '655 55 55 55', 'rosa.rojas@gmail.com'),
('P_66666666F', 'David Dato', '66666666F', '1981-05-06', 45, 'OTROS', 'Marisco', '666 66 66 66', 'david.datos@gmail.com');


--CITA
INSERT INTO cita (paciente_id, doctora_id, fecha, hora_inicio, hora_fin, estado, observaciones)
VALUES
(1, 3, '2024-05-06', '10:00', '10:30', 'COMPLETADA', 'La paciente quiere hacerse una limpieza dental'),
(2, 3, '2025-06-06', '10:00', '10:30', 'COMPLETADA', 'El paciente dice que se le ha roto un trozito de un diente'),
(3, 4, '2025-07-08', '10:00', '10:30', 'COMPLETADA', 'La paciente dice que le duele una muela'),
(4, 4, '2026-02-09', '10:00', '10:30', 'CANCELADA', 'El paciente dice que le duele una muela. EL paciente llamó para cancelar la cita'),
(5, 6, '2026-07-08', '10:00', '10:30', 'PROGRAMADA', 'Primera cita de esta paciente'),
(6, 4, '2026-07-09', '10:00', '10:30', 'PROGRAMADA', 'El paciente dice que le duele una muela');



--TRATAMIENTO
INSERT INTO tratamiento (nombre, descripcion, precio)
VALUES
('Sin tratamiento -Revisión-', 'No se aplicó tratamiento', 0.00),
('Empaste -Obturación-', 'Tratamiento para reparar una caries dental rellenando el hueco con material restaurador.', 70.00),
('Endodoncia', 'Tratamiento que elimina la infección del nervio del diente y sella el conducto radicular.', 175.00),
('Extracción dental', 'Procedimiento para retirar un diente dañado, infectado o que no puede ser reparado.', 55.00),
('Limpieza dental profesional', 'Eliminación de placa y sarro acumulado para mantener la salud bucodental.', 45.00),
('Carillas dentales', 'Láminas finas colocadas sobre el diente para mejorar la estética de la sonrisa..', 355.00),
('Corona dental', 'Prótesis que recubre un diente dañado para restaurar su forma y función.', 635.00),
('Puente dental', 'Prótesis fija que reemplaza uno o varios dientes ausentes apoyándose en dientes vecinos.', 840.00),
('Implante dental', 'Tornillo de titanio colocado en el hueso que sustituye la raíz de un diente perdido.', 960.00),
('Ortodoncia -brackets / alineadores-', 'Tratamiento que corrige la posición de los dientes y la mordida.', 3350.00),
('Blanqueamiento dental', 'Tratamiento estético para aclarar el color de los dientes y mejorar su apariencia.', 280.00);


--HISTORIAL
INSERT INTO historial (paciente_id, cita_id, tratamiento_id, pieza_dental, observaciones)
VALUES
(1, 1, 5, 'P_00_Otros', 'Limpieza'),
(2, 2, 2, 'P_33_Canino_inferior_izquierdo', 'Empaste. Se recomienda empaste en otra pieza dental'),
(3, 3, 3, 'P_26_Primer_molar_superior_izquierdo', 'Endodoncia. No se recomienda extración. Aún se puede salvar la pieza'),
(4, 4, 1, 'P_45_Segundo_premolar_inferior_derecho', 'Extracion. Se recomienta tomar calmantes. El paciente no asistió'),
(6, 6, 4, 'P_16_Primer_molar_superior_derecho', 'Extracion. Pieza insalvable.');



--PRESUPUESTO
INSERT INTO presupuesto (paciente_id, fecha, observaciones, total)
VALUES
(1, '2024-05-03', 'Limpieza', 45.00),
(2, '2025-06-03', 'Empaste. Se recomienda empaste en otra pieza dental', 70.00),
(3, '2025-07-01', 'Endodoncia. No se recomienda extración. Se puede salvar el diente aún', 175.00),
(4, '2026-02-04', 'Extración. Se recomienta tomar calmantes', 55.00),
(5, '2026-07-01', 'Presupuesto dado en recepcion. Tiene que examinarle la doctora antes del tratamiento', 70.00),
(6, '2026-07-02', 'Extracion. Pieza insalvable.', 55.00);



--PRESUPUESTO_TRATAMIENTO
INSERT INTO presupuesto_tratamiento (presupuesto_id, tratamiento_id, pieza_dental, observaciones, precio_aplicado)
VALUES
(1, 5, 'P_00_Otros', 'Limpieza', 45.00),
(2, 2, 'P_33_Canino_inferior_izquierdo', 'Empaste. Se recomienda empaste en otra pieza dental', 70.00),
(3, 3, 'P_26_Primer_molar_superior_izquierdo', 'Endodoncia. No se recomienda extración. Se puede salvar el diente aún', 175.00),
(4, 4, 'P_45_Segundo_premolar_inferior_derecho', 'Extración. Se recomienta tomar calmantes', 55.00),
(5, 2, 'P_00_Otros',  '', 70.00),
(6, 4, 'P_16_Primer_molar_superior_derecho', 'Extracion. Pieza insalvable.', 55.00);



--FACTURA
INSERT INTO factura (presupuesto_id, fecha, observaciones, total, estado_pago, metodo_pago, fecha_pago)
VALUES
(1, '2024-05-06', '', 45.00, 'PAGADA', 'TRANSFERENCIA', '2024-05-09'),
(2, '2025-06-06', '', 70.00, 'PAGADA', 'TARJETA', '2025-06-06'),
(3, '2025-07-08', '', 175.00, 'PAGADA', 'EFECTIVO', '2025-07-08');












																																																							